package com.abhrp.today.android

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.abhrp.today.domain.usecase.get_news.GetNewsUseCaseImpl
import com.abhrp.today.main.SharedProvider
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val getNewsUseCase = SharedProvider.getNewsUseCase
    private val mainScope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        getAllNews()
    }

    private fun getAllNews() {
        mainScope.launch {
            kotlin.runCatching {
                getNewsUseCase.getNews()
            }.onSuccess {
                Log.d(MainActivity::class.qualifiedName, "$it")
            }.onFailure {
                Log.e(MainActivity::class.qualifiedName, "$it")
            }
        }
    }
}
