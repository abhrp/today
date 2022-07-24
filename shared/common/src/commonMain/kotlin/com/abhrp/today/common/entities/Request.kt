package com.abhrp.today.common.entities

interface Request {
  fun toQueryMap(): Map<String, String>
}