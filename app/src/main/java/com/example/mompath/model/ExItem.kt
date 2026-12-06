package com.example.mompath.model

data class ExItem<T>(val path:T, val func: (List<Any>) -> Unit)