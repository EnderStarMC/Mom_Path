package com.example.mompath

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mompath.adapter.Testyadaptor
import com.example.mompath.model.ExItem
import com.example.mompath.utils.Paths
import com.example.mompath.utils.pathlis
import androidx.core.net.toUri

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
        println(pathlis.lis())
        pathlist2.adapter=Testyadaptor(requireContext(),pathlis.lis().map{ ExItem(it,::player)}.toMutableList())
        pathlist2.layoutManager= LinearLayoutManager(requireContext())
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaplayer.release()
    }

    fun player(uri: Uri,items: MutableList<ExItem>,position: Int){
        mediaplayer.reset()
        mediaplayer.setDataSource(requireContext(),uri)
        mediaplayer.prepareAsync()
        mediaplayer.setOnPreparedListener { it.start() }
        (activity as MainActivity).playing=true
        (activity as MainActivity).ispauseed=false
        (activity as MainActivity).invalidateMenu()
        mediaplayer.setOnCompletionListener {
            (activity as MainActivity).playing=false
            (activity as MainActivity).invalidateMenu()
            if (position+1<items.size) {
                items[position+1].func(items[position+1].path.uri, items, position+1)
            }
        }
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