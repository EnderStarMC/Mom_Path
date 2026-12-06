package com.example.mompath.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import com.example.mompath.R
import androidx.recyclerview.widget.RecyclerView
import com.example.mompath.model.ExItem
import com.example.mompath.utils.Combipaths
import com.example.mompath.utils.Paths

class Testyadaptor(context: Context, val items: MutableList<ExItem<*>>): RecyclerView.Adapter<Testyadaptor.viewholder>(){
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): viewholder {
        val view: View = LayoutInflater.from(parent.context).inflate(R.layout.recyviewitem,parent,false)
        return viewholder(view)
    }

    override fun onBindViewHolder(holder: viewholder, position: Int) {
        val clas=items[position].path
        when (clas){
            is Paths -> {
                holder.stuff1.text=clas.name
                holder.stuff2.setOnClickListener {
                    items[position].func(listOf(clas.uri,items,position))
                }
            }
            is Combipaths -> {
                holder.stuff1.text=clas.name
                holder.stuff2.setOnClickListener {
                    //Toast.makeText(holder.stuff2.context,clas.combis.toString(),Toast.LENGTH_SHORT).show()
                    items[position].func(listOf(clas.combis))
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    class viewholder(view: View): RecyclerView.ViewHolder(view){
        val stuff1: TextView=view.findViewById(R.id.stuff1)
        val stuff2: CardView=view.findViewById(R.id.cardview1)
    }
}