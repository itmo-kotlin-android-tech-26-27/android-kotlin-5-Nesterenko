package ru.performanceugc.lr3.data

import androidx.room.withTransaction
import javax.inject.Inject
import kotlinx.coroutines.flow.map
import ru.performanceugc.lr3.data.room.BriefDatabase
import ru.performanceugc.lr3.data.room.OrderMessageEntity
import ru.performanceugc.lr3.domain.isWebLink
import ru.performanceugc.lr3.domain.model.OrderMessageKind
import ru.performanceugc.lr3.domain.model.OrderStatus

class OrderRepository @Inject constructor(private val database: BriefDatabase) {
    private val orders = database.orderDao()

    fun observeThread(id: String, actingCreatorId: String?) = orders.observeThread(id).map { row ->
        row?.takeIf { actingCreatorId == null || it.brief.selectedCreatorId == actingCreatorId }?.toThread()
    }

    suspend fun post(id: String, actingCreatorId: String?, kind: OrderMessageKind, text: String): Boolean =
        database.withTransaction {
            val brief = database.briefDao().findById(id)?.toBrief() ?: return@withTransaction false
            val assignedCreator = brief.selectedCreatorId ?: return@withTransaction false
            val fromCreator = actingCreatorId != null
            if (fromCreator && actingCreatorId != assignedCreator) return@withTransaction false

            val body = text.trim()
            val nextStatus = when (kind) {
                OrderMessageKind.TEXT -> {
                    if (body.isEmpty()) return@withTransaction false
                    brief.orderStatus
                }
                OrderMessageKind.SUBMISSION -> {
                    val canSubmit = brief.orderStatus == OrderStatus.IN_PROGRESS ||
                        brief.orderStatus == OrderStatus.CHANGES_REQUESTED
                    if (!fromCreator || !canSubmit || !isWebLink(body)) return@withTransaction false
                    OrderStatus.IN_REVIEW
                }
                OrderMessageKind.APPROVAL -> {
                    if (fromCreator || brief.orderStatus != OrderStatus.IN_REVIEW) return@withTransaction false
                    OrderStatus.APPROVED
                }
                OrderMessageKind.REVISION -> {
                    if (fromCreator || brief.orderStatus != OrderStatus.IN_REVIEW || body.isEmpty()) {
                        return@withTransaction false
                    }
                    OrderStatus.CHANGES_REQUESTED
                }
            }

            val now = System.currentTimeMillis()
            orders.insertMessage(OrderMessageEntity(
                briefId = id,
                fromCreator = fromCreator,
                kind = kind.name,
                text = body,
                sentAt = now,
            ))
            if (nextStatus != brief.orderStatus) orders.updateStatus(id, nextStatus.name, now)
            true
        }
}
