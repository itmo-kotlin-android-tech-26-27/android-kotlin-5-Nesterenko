package ru.performanceugc.lr3.data

import javax.inject.Inject
import kotlinx.coroutines.flow.map
import ru.performanceugc.lr3.data.room.BriefDatabase
import ru.performanceugc.lr3.data.room.PortfolioWorkEntity
import ru.performanceugc.lr3.domain.isWebLink

class PortfolioRepository @Inject constructor(database: BriefDatabase) {
    private val portfolio = database.portfolioDao()

    fun observeWorks(creatorId: String) =
        portfolio.observeWorks(creatorId).map { works -> works.map(PortfolioWorkEntity::toWork) }

    suspend fun publish(creatorId: String, title: String, description: String, url: String) {
        require(title.isNotBlank() && isWebLink(url))
        portfolio.insert(PortfolioWorkEntity(
            creatorId = creatorId,
            title = title.trim(),
            description = description.trim(),
            videoUrl = url.trim(),
        ))
    }
}
