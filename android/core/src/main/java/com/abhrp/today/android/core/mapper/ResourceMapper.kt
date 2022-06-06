package com.abhrp.today.android.core.mapper

interface ResourceMapper<in R, out T> {
  suspend fun map(resource: R): T
}