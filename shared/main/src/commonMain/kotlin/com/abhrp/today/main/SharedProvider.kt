package com.abhrp.today.main

import com.abhrp.today.domain.usecase.get_news.GetNewsUseCase
import com.abhrp.today.main.di.mainDI
import org.kodein.di.instance

object SharedProvider {
  val getNewsUseCase: GetNewsUseCase by mainDI.instance()
}