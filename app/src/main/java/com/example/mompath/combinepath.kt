package com.example.mompath

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.annotation.GravityInt
import com.example.mompath.utils.Paths
import com.example.mompath.utils.combilis
import com.example.mompath.utils.pathlis

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [combinepath.newInstance] factory method to
 * create an instance of this fragment.
 */
class combinepath : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    lateinit var combipathbutton: ImageButton
    var combied=mutableListOf<Paths>()
    var listofpathschecks=mutableListOf<CheckBox>()
    lateinit var viewlist: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
        val lis=pathlis.lis()
        val param= LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT).apply{
            gravity=android.view.Gravity.CENTER_HORIZONTAL
        }
        for (i in lis.indices){
            var checky= CheckBox(context)
            checky.text=lis[i].name
            checky.layoutParams=param
            checky.setOnCheckedChangeListener { _, pressed ->
                if (pressed){
                    combied.add(lis[i])
                } else {
                    combied.remove(lis[i])
                }
            }
            listofpathschecks.add(checky)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_combinepath, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        combipathbutton=view.findViewById(R.id.button2)
        viewlist=view.findViewById(R.id.combilist)
        for (i in listofpathschecks.indices){
            viewlist.addView(listofpathschecks[i])
        }
        combipathbutton.setOnClickListener {
            combilis.addcombi(combied,"combination"+(combilis.lis().size+1).toString())
            combied=mutableListOf()
            //Toast.makeText(context,combilis.lis().toString(),Toast.LENGTH_SHORT).show()
            for (i in listofpathschecks.indices){
                listofpathschecks[i].isChecked=false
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
         * @return A new instance of fragment combinepath.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            combinepath().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}