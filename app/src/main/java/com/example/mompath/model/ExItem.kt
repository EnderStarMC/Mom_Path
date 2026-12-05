package com.example.mompath.model

import android.view.View
import com.example.mompath.utils.Paths
import android.net.Uri

data class ExItem(val path: Paths, val func: (Uri,MutableList<ExItem>,Int) -> Unit)