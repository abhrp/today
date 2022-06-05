package com.abhrp.today.main

import com.abhrp.today.main.di.mainDI
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import org.kodein.di.instance

object SharedProvider {
  val getNewsInteractor: GetNewsInteractor by mainDI.instance()
}