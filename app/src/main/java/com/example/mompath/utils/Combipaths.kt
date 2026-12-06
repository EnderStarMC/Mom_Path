package com.example.mompath.utils
data class Combipaths(val combis: MutableList<Paths>, val name: String)

object combilis{
    private val combis= mutableListOf<Combipaths>()
    fun lis()= combis.toList()
    fun clear()= combis.clear()

    fun addcombi(combi: MutableList<Paths>, name: String){
        combis.add(Combipaths(combi,name))
    }
}
