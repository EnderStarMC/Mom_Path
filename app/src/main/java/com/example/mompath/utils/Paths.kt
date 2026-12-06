package com.example.mompath.utils

import android.net.Uri
import androidx.core.net.toUri

data class Paths(val name: String, val uri: Uri)

object pathlis{
    private val paths= mutableListOf<Paths>()
    fun lis()= paths.toList()
    fun clear()= paths.clear()

    fun addpath(name: String, uri: String){
        paths.add(Paths(name, uri.toUri()))
    }
}