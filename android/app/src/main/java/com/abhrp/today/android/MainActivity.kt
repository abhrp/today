package com.abhrp.today.android

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.abhrp.today.remote.di.Injector
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val newsRepository = Injector().newsRepository
    private val mainScope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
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
