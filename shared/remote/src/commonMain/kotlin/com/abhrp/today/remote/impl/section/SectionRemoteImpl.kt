package com.abhrp.today.remote.impl.section

import com.abhrp.today.data.store.section.SectionRemote
import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.result.map
import com.abhrp.today.remote.config.NetworkConstants
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.dto.SectionsDto
import com.abhrp.today.remote.dto.toDomain

class SectionRemoteImpl(private val networkInteractor: NetworkInteractor) : SectionRemote {
  override suspend fun getSections(): Outcome<List<Section>> =
    networkInteractor.executeGET<SectionsDto>(NetworkConstants.SECTIONS_API).map { it.toDomain() }
}
