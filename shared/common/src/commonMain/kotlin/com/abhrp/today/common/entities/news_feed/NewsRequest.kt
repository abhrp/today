package com.abhrp.today.common.entities.news_feed

import com.abhrp.today.common.entities.Request

data class NewsRequest(
  val pageNo: Int,
  val pageSize: Int = 20,
  val fromDate: String,
  val toDate: String,
) : Request {
  override fun toQueryMap(): Map<String, String> =
    mapOf(
      "pageNo" to pageNo.toString(),
      "pageSize" to pageSize.toString(),
      "fromDate" to fromDate,
      "toDate" to toDate,
    )
}
