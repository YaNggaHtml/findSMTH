package com.findsmth.data.repository

import com.findsmth.data.local.QuestDao
import com.findsmth.data.local.QuestProgressEntity
import com.findsmth.domain.model.Quest
import com.findsmth.domain.model.QuestCompletion
import com.findsmth.domain.model.QuestStatus
import com.findsmth.domain.quest.QuestCatalog
import com.findsmth.domain.quest.QuestDefinition
import com.findsmth.util.LocalCardGenerator
import com.findsmth.util.ObjectLabel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class QuestRepository(
    private val questDao: QuestDao
) {
    private val initMutex = Mutex()
    private var initialized = false

    private val _recentCompletion = MutableStateFlow<QuestCompletion?>(null)
    val recentCompletion: StateFlow<QuestCompletion?> = _recentCompletion.asStateFlow()

    fun observeQuests(locale: String): Flow<List<Quest>> = questDao.observeAll().map { rows ->
        QuestCatalog.defaults
            .sortedBy { it.sortOrder }
            .map { def ->
                mapQuest(def, rows.firstOrNull { it.questId == def.id }, locale)
            }
    }

    suspend fun ensureInitialized() {
        initMutex.withLock {
            if (initialized) return
            QuestCatalog.defaults.forEach { def ->
                if (questDao.getById(def.id) == null) {
                    questDao.upsert(
                        QuestProgressEntity(
                            questId = def.id,
                            status = QuestStatus.ACTIVE.name
                        )
                    )
                }
            }
            initialized = true
        }
    }

    suspend fun onCardSaved(
        labels: List<ObjectLabel>,
        cardId: Long,
        cardName: String,
        locale: String
    ): QuestCompletion? {
        ensureInitialized()
        val objectKey = resolveObjectKey(labels, cardName, locale) ?: return null
        val definition = QuestCatalog.byTargetKey(objectKey) ?: return null
        val progress = questDao.getById(definition.id) ?: return null
        if (progress.status == QuestStatus.COMPLETED.name) return null

        val now = System.currentTimeMillis()
        questDao.upsert(
            progress.copy(
                status = QuestStatus.COMPLETED.name,
                completedAt = now,
                completedCardId = cardId
            )
        )
        val title = LocalCardGenerator.displayName(definition.targetKey, locale)
        val completion = QuestCompletion(questId = definition.id, title = title)
        _recentCompletion.value = completion
        return completion
    }

    fun consumeRecentCompletion(): QuestCompletion? {
        val value = _recentCompletion.value
        _recentCompletion.value = null
        return value
    }

    private fun resolveObjectKey(
        labels: List<ObjectLabel>,
        cardName: String,
        locale: String
    ): String? {
        labels.sortedByDescending { it.confidence }.forEach { label ->
            LocalCardGenerator.canonicalKey(label.text, locale)?.let { return it }
        }
        return LocalCardGenerator.canonicalKey(cardName, locale)
    }

    fun mapQuest(def: QuestDefinition, row: QuestProgressEntity?, locale: String): Quest {
        val status = when (row?.status) {
            QuestStatus.COMPLETED.name -> QuestStatus.COMPLETED
            else -> QuestStatus.ACTIVE
        }
        return Quest(
            id = def.id,
            targetKey = def.targetKey,
            title = LocalCardGenerator.displayName(def.targetKey, locale),
            hint = if (locale == "en") def.hintEn else def.hintRu,
            status = status,
            completedAt = row?.completedAt,
            completedCardId = row?.completedCardId,
            sortOrder = def.sortOrder
        )
    }
}
