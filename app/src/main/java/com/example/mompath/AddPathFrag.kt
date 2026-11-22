package com.example.mompath

import android.Manifest
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import com.example.mompath.utils.pathlis
import java.io.File
import java.nio.ByteBuffer
import kotlin.toString

class AddPathFrag : Fragment() {
    private var param1: Array<String>? = null
    lateinit var addpathbutton: Button
    private var givenauidoper=false
    private var givenvideoper=false
    private var givenmediaper=false
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private var perlaunchhigh=registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){
        permissions->
        var audioper=permissions[Manifest.permission.READ_MEDIA_AUDIO]?:false
        var videoper=permissions[Manifest.permission.READ_MEDIA_VIDEO]?:false

        if (audioper&&videoper){
            givenauidoper=true
            givenvideoper=true
        }
    }
    private var outfile:File?=null
    private var filepickaudio=registerForActivityResult(ActivityResultContracts.GetContent()){
        uri ->
        if (uri!=null){
            context?.contentResolver?.openInputStream(uri)?.use{
                inputstream->
                var dat=context?.contentResolver?.getType(uri)
                outfile= File(context?.filesDir,"path"+(pathlis.lis().size+1).toString()+dat?.removePrefix("audio/"))
                outfile?.outputStream()?.use{
                    outputstream->
                    inputstream.copyTo(outputstream)
                    outfile?.let{
                        pathlis.addpath(it.name,it.path)
                        Toast.makeText(context,"here",Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
    private var filepickvideo=registerForActivityResult(ActivityResultContracts.GetContent()){
            uri ->
        if (uri!=null){
            context?.contentResolver?.openInputStream(uri)?.use{
                    _->
                outfile= File(context?.filesDir,"path"+(pathlis.lis().size+1).toString()+".m4a")
                outfile?.outputStream()?.use{
                        outputstream->
                    outfile?.let{
                        pathlis.addpath(it.name,it.path)
                    }
                    val extract= MediaExtractor()
                    var mux: MediaMuxer
                    context?.let{
                        extract.setDataSource(it,uri,null)
                        var audioTrackIndex=-1
                        var formant: MediaFormat?=null
                        for (i in 0 until extract.trackCount){
                            val trackformant=extract.getTrackFormat(i)
                            if (trackformant.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true){
                                audioTrackIndex=i
                                formant=trackformant
                                break
                            }
                        }
                        if (audioTrackIndex==-1 || formant==null){
                            return@let
                        }
                        extract.selectTrack(audioTrackIndex)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
                            mux= MediaMuxer(outputstream.fd, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                        }else{
                            mux= MediaMuxer(java.io.File(context?.cacheDir, outfile!!.name).absolutePath,
                                MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                        }
                        val writeindex=mux.addTrack(formant)
                        mux.start()
                        val maxbuff=if(formant.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) formant.getInteger(
                            MediaFormat.KEY_MAX_INPUT_SIZE) else 512*1024
                        val buff= ByteBuffer.allocate(maxbuff)
                        val buffinfo= MediaCodec.BufferInfo()
                        while (true){
                            buffinfo.offset=0
                            buffinfo.size=extract.readSampleData(buff,0)
                            if (buffinfo.size<0){
                                break
                            }
                            buffinfo.presentationTimeUs=extract.sampleTime
                            buffinfo.flags= MediaCodec.BUFFER_FLAG_KEY_FRAME
                            mux.writeSampleData(writeindex,buff,buffinfo)
                            extract.advance()
                        }
                        mux.stop()
                        mux.release()
                        extract.release()
                    }

                }
            }
        }
    }
    private var perlaunchlow=registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){
        permissions->
        var mediaper=permissions[Manifest.permission.READ_EXTERNAL_STORAGE]?:false
        if (mediaper){
            givenmediaper=true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getStringArray(getString(R.string.addpathfragparam1))
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        var view=inflater.inflate(R.layout.fragment_add_path, container, false)
        if(view!=null){
            Toast.makeText(context,view.toString()+"first",Toast.LENGTH_SHORT).show()
        }
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        addpathbutton=view.findViewById(R.id.addpathbutton)
        addpathbutton.setOnClickListener {
            Toast.makeText(context,givenauidoper.toString()+givenvideoper.toString(),Toast.LENGTH_SHORT).show()
            if (givenvideoper && givenauidoper) {
                context?.let { it1 -> AlertDialog.Builder(it1)
                    .setTitle("Video or Audio")
                    .setMessage("Is the path you want to get a video or audio?")
                    .setPositiveButton("Video"){
                            dialog, _ -> filepickvideo.launch("video/*")
                        dialog.dismiss()
                    }
                    .setNegativeButton("Audio"){
                            dialog, _ -> filepickaudio.launch("audio/*")
                        dialog.dismiss()
                    }
                    .setNeutralButton("Cancel"){ dialog,_ -> dialog.dismiss()}.show()
                }
            }
            else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    //Toast.makeText(context,"high",Toast.LENGTH_SHORT).show()
                    perlaunchhigh.launch(
                        arrayOf(
                            Manifest.permission.READ_MEDIA_AUDIO,
                            Manifest.permission.READ_MEDIA_VIDEO
                        )
                    )
                }
            }
            if (givenmediaper){
                context?.let { it1 -> AlertDialog.Builder(it1)
                    .setTitle("Video or Audio")
                    .setMessage("Is the path you want to get a video or audio?")
                    .setPositiveButton("Video"){
                            dialog, _ -> filepickvideo.launch("video/*")
                        dialog.dismiss()
                    }
                    .setNeutralButton("Audio"){
                            dialog, _ -> filepickaudio.launch("audio/*")
                        dialog.dismiss()
                    }
                    .setNegativeButton("Cancel"){ dialog,_ -> dialog.dismiss()}.show()
                }
            }
            else {
                perlaunchlow.launch(
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    )
                )
            }
        }
    }

    companion object {

        @JvmStatic
        fun newInstance(param1: Array<String>) =
            AddPathFrag().apply {
                arguments = Bundle().apply {
                    putStringArray(getString(R.string.addpathfragparam1), param1)
                }
            }
    }
}