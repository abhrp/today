package com.abhrp.today.domain.repository

import com.abhrp.today.domain.model.LocalNews
import com.abhrp.today.domain.model.Place
import com.abhrp.today.domain.result.Outcome

interface LocalNewsRepository {
  suspend fun getLocalNews(place: Place, pageNo: Int, pageSize: Int): Outcome<LocalNews>
}
