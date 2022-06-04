package com.abhrp.today.android

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.abhrp.today.Greeting
import android.widget.TextView
import com.abhrp.today.di.Injector
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

fun greet(): String {
    return Greeting().greeting()
}

class MainActivity : AppCompatActivity() {

    private val newsRepository = Injector().newsRepository
    private val mainScope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tv: TextView = findViewById(R.id.text_view)
        tv.text = greet()
        getAllNews()
    }

    private fun getAllNews() {
        mainScope.launch {
            kotlin.runCatching {
                newsRepository.getNews()
            }.onSuccess {
                Log.d(MainActivity::class.qualifiedName, "$it")
            }.onFailure {
                Log.e(MainActivity::class.qualifiedName, "$it")
            }
        }
    }
}
