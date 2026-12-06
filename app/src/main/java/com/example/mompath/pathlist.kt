package com.example.mompath

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mompath.adapter.Testyadaptor
import com.example.mompath.model.ExItem
import com.example.mompath.utils.Paths
import com.example.mompath.utils.pathlis
import androidx.core.net.toUri
import com.example.mompath.utils.Combipaths
import com.example.mompath.utils.combilis

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [pathlist.newInstance] factory method to
 * create an instance of this fragment.
 */
class pathlist : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    lateinit var pathlist2: RecyclerView

    lateinit var mediaplayer: MediaPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_pathlist, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        pathlist2=view.findViewById(R.id.scroller)
        mediaplayer=MediaPlayer()
        Toast.makeText(context,combilis.lis().map{ExItem(it,::playercombi)}.toString(),Toast.LENGTH_SHORT).show()
        pathlist2.adapter=Testyadaptor(requireContext(),
            (combilis.lis().map{ExItem(it,::playercombi)}+pathlis.lis().map{ ExItem(it,::playerpath)}).toMutableList()
        )
        pathlist2.layoutManager= LinearLayoutManager(requireContext())
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaplayer.release()
    }

    fun playerpath(Lis:List<Any>){
        val position =Lis[2] as Int
        val uri=Lis[0] as Uri
        val items=(Lis.getOrNull(1) as MutableList<ExItem<Paths>>)
        var cpos=position+1
        mediaplayer.reset()
        mediaplayer.setDataSource(requireContext(),uri)
        mediaplayer.prepareAsync()
        (activity as MainActivity).playing=true
        (activity as MainActivity).invalidateMenu()
        (activity as MainActivity).ispauseed=false
        mediaplayer.setOnCompletionListener {
            if (cpos<items.size){
                mediaplayer.reset()
                mediaplayer.setDataSource(requireContext(),items[cpos].path.uri)
                mediaplayer.prepareAsync()
                cpos++
                (activity as MainActivity).playing=true
                (activity as MainActivity).invalidateMenu()
                (activity as MainActivity).ispauseed=false
            }else{
                (activity as MainActivity).playing=false
                (activity as MainActivity).ispauseed=false
                (activity as MainActivity).invalidateMenu()
            }
        }
        mediaplayer.setOnPreparedListener { it.start() }
    }
    fun playercombi(Lis:List<Any>){
        val combi=Lis[0] as MutableList<Paths>
        playerpath(listOf(combi[0].uri,combi.map{ExItem(it,::playerpath)}.toMutableList(),0))
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment pathlist.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            pathlist().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}