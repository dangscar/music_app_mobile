package com.nlhd.domain.usecase

import androidx.paging.PagingData
import com.nlhd.domain.models.discover.DiscoverSection
import com.nlhd.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHomeDiscoverUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    operator fun invoke(): Flow<PagingData<DiscoverSection>> {
        return repository.getHomeDiscover()
    }
}
