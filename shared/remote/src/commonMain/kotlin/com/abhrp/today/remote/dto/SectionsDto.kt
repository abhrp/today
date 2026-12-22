package com.abhrp.today.remote.dto

import com.abhrp.today.domain.model.Section
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SectionsDto(@SerialName("items") val items: List<SectionDto>)

@Serializable
internal data class SectionDto(
  @SerialName("id") val id: String,
  @SerialName("title") val title: String,
)

internal fun SectionsDto.toDomain(): List<Section> = items.map { Section(id = it.id, title = it.title) }
