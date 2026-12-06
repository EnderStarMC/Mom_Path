package com.example.mompath

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentContainerView
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mompath.adapter.Testyadaptor
import com.example.mompath.model.ExItem
import com.example.mompath.utils.Combipaths
import com.example.mompath.utils.Paths
import com.example.mompath.utils.combilis
import com.example.mompath.utils.pathlis
import java.io.File

class MainActivity : AppCompatActivity() {
    lateinit var fragview: FragmentContainerView
    var playing=false
    var ispauseed=false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mainactivity)
        val datafile= File(filesDir,"pathlist.txt")
        if (datafile.exists()){
            val data=datafile.readLines()
            pathlis.clear()
            for (i in data.indices){
                val lis=data[i].split(",")
                pathlis.addpath(lis[0],lis[1])
            }
        }else{
            datafile.createNewFile()
            pathlis.clear()
        }
        val datafile2= File(filesDir,"combilist.txt")
        if (datafile2.exists()){
            val data=datafile2.readLines()
            combilis.clear()
            var pathslis=mutableListOf<Paths>()
            for (i in data.indices){
                val lis=data[i].split(";")
                val vals=lis[1].removeSurrounding("[","]").split(",").map{it.trim().toInt()}
                for (j in vals.indices){
                    pathslis.add(pathlis.lis()[vals[j]])
                }
                combilis.addcombi(pathslis,lis[0])
                pathslis=mutableListOf()
            }
        }else{
            datafile2.createNewFile()
            combilis.clear()
        }
        val bar=findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar1)
        setSupportActionBar(bar)
        fragview=findViewById(R.id.fragmentContainerView)
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainerView,pathlist()).commit()
        onBackPressedDispatcher.addCallback(this,object: OnBackPressedCallback(true){
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount>0){
                    supportFragmentManager.popBackStack(supportFragmentManager.getBackStackEntryAt(0).id,
                        FragmentManager.POP_BACK_STACK_INCLUSIVE)
                }else{
                    finish()
                }
            }
        })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        if (!playing){
            menuInflater.inflate(R.menu.features1,menu)
        }else{
            if (ispauseed){
            menuInflater.inflate(R.menu.features3,menu)
                }else{
                menuInflater.inflate(R.menu.features2,menu)
            }
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.addpath -> {
                Toast.makeText(this,"addpath clicked",Toast.LENGTH_SHORT).show()
                supportFragmentManager.beginTransaction().replace(R.id.fragmentContainerView,AddPathFrag()).addToBackStack(null).commit()
                return true
            }
            R.id.combinepath -> {
                Toast.makeText(this,"combinepath clicked",Toast.LENGTH_SHORT).show()
                supportFragmentManager.beginTransaction().replace(R.id.fragmentContainerView,combinepath()).addToBackStack(null).commit()
                return true
            }
            R.id.pause -> {
                //Toast.makeText(this,"pause clicked",Toast.LENGTH_SHORT).show()
                ispauseed=true
                invalidateMenu()
                fragview.getFragment<pathlist>().mediaplayer.pause()
                return true
            }
            R.id.play -> {
                //Toast.makeText(this,"play clicked",Toast.LENGTH_SHORT).show()
                ispauseed=false
                invalidateMenu()
                fragview.getFragment<pathlist>().mediaplayer.start()
                return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
    }

    override fun onStop() {
        super.onStop()
        File(filesDir,"pathlist.txt").outputStream().use{datafile->
            val lis=pathlis.lis()
            for (i in lis.indices){
                datafile.write("${lis[i].name},${lis[i].uri}\n".toByteArray())
            }
        }
        File(filesDir,"combilist.txt").outputStream().use{datafile->
            val lis=combilis.lis()
            val pathslis=pathlis.lis()
            for (i in lis.indices){
                datafile.write("${lis[i].name};${lis[i].combis.map{pathslis.indexOf(it)}}\n".toByteArray())
            }
        }
    }
}