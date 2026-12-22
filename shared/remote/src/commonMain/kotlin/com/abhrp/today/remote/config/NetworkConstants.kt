package com.abhrp.today.remote.config

import com.abhrp.today.remote.BuildKonfig

object NetworkConstants {
  val API_KEY = BuildKonfig.API_KEY
  val BASE_URL = BuildKonfig.BASE_URL
  val BASE_PATH = BuildKonfig.BASE_PATH
  val IS_DEBUG = BuildKonfig.DEBUG
  const val GET_NEWS_API = "news"
  const val GET_ARTICLE_API = "article/"
  const val GET_RELATED_API = "related/"
  const val SECTIONS_API = "sections"
  const val TOP_STORIES_API = "top-stories"
  const val LOCAL_NEWS_API = "news/location"
  const val CITY_PARAM = "city"
  const val COUNTRY_PARAM = "country"
  const val SEARCH_API = "search"
  const val SEARCH_TEXT_PARAM = "q"
  const val API_KEY_PARAM = "api_key"
  const val DEVICE_IDENTIFIER = "device-identifier"
  const val USER_AGENT = "TodayClient"
}