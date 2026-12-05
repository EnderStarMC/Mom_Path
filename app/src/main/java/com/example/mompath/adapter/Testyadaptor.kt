package com.example.mompath.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import com.example.mompath.R
import androidx.recyclerview.widget.RecyclerView
import com.example.mompath.model.ExItem

class Testyadaptor(context: Context, val items: MutableList<ExItem>): RecyclerView.Adapter<Testyadaptor.viewholder>(){
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): viewholder {
        val view: View = LayoutInflater.from(parent.context).inflate(R.layout.recyviewitem,parent,false)
        return viewholder(view)
    }

    override fun onBindViewHolder(holder: viewholder, position: Int) {
        holder.stuff1.text=items[position].path.name
        holder.stuff2.setOnClickListener{
            items[position].func(items[position].path.uri,items,position)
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