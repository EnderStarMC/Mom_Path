package com.example.mompath.model

import android.view.View
import com.example.mompath.utils.Paths
import android.net.Uri

data class ExItem<T>(val path:T, val func: (List<Any>) -> Unit)