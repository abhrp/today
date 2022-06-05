package com.abhrp.today.android

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.abhrp.today.main.SharedProvider
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val getNewsInteractor = SharedProvider.getNewsInteractor
    private val mainScope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        getAllNews()
    }

    private fun getAllNews() {
        mainScope.launch {
            kotlin.runCatching {
                getNewsInteractor.getNews()
            }.onSuccess {
                Log.d(MainActivity::class.qualifiedName, "$it")
            }.onFailure {
                Log.e(MainActivity::class.qualifiedName, "$it")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mainScope.cancel()
    }
}
