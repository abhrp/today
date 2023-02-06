package com.abhrp.today.android.core.entities

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FeedNavigationItem(
  val itemId: String,
) : Parcelable
