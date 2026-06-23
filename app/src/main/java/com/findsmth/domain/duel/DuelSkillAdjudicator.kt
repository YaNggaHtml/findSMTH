package com.findsmth.domain.duel

import com.findsmth.domain.model.CardSkill
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.SkillMatchup
import com.findsmth.domain.model.SkillDuelVerdict
import com.findsmth.domain.skill.ObjectSkillCatalog

/**
 * Compares card skills head-to-head and produces a duel verdict (local "AI referee").
 */
object DuelSkillAdjudicator {

    fun normalizeForDuel(card: CollectibleCard, locale: String): CollectibleCard {
        val skills = ObjectSkillCatalog.normalize(card.skills, card.name, card.type, locale)
        return if (skills == card.skills) card else card.copy(skills = skills)
    }

    fun adjudicate(
        playerCard: CollectibleCard,
        opponentCard: CollectibleCard,
        locale: String
    ): SkillDuelVerdict {
        val player = normalizeForDuel(playerCard, locale)
        val opponent = normalizeForDuel(opponentCard, locale)

        val playerSkills = player.skills.take(2).ifEmpty {
            ObjectSkillCatalog.skillsFor(player.name, player.type, locale)
        }
        val opponentSkills = opponent.skills.take(2).ifEmpty {
            ObjectSkillCatalog.skillsFor(opponent.name, opponent.type, locale)
        }

        val pairCount = maxOf(playerSkills.size, opponentSkills.size, 1)
        val matchups = (0 until pairCount).map { index ->
            val ps = playerSkills.getOrElse(index) { CardSkill("—", 35) }
            val os = opponentSkills.getOrElse(index) { CardSkill("—", 35) }
            SkillMatchup(
                playerSkill = ps,
                opponentSkill = os,
                delta = ps.value - os.value
            )
        }

        val totalDelta = matchups.sumOf { it.delta }
        val summary = buildSummary(matchups, locale, totalDelta)
        return SkillDuelVerdict(matchups = matchups, totalDelta = totalDelta, summary = summary)
    }

    fun passiveSkillPower(skills: List<CardSkill>): Int =
        skills.sumOf { it.value.coerceIn(0, 100) } / 4

    private fun buildSummary(
        matchups: List<SkillMatchup>,
        locale: String,
        totalDelta: Int
    ): String {
        val isEn = locale == "en"
        val lines = matchups.map { matchup ->
            val sign = when {
                matchup.delta > 0 -> if (isEn) "advantage" else "преимущество"
                matchup.delta < 0 -> if (isEn) "behind" else "отстаёт"
                else -> if (isEn) "even" else "паритет"
            }
            if (isEn) {
                "${matchup.playerSkill.name} ${matchup.playerSkill.value} vs " +
                    "${matchup.opponentSkill.name} ${matchup.opponentSkill.value} — $sign"
            } else {
                "${matchup.playerSkill.name} ${matchup.playerSkill.value} против " +
                    "${matchup.opponentSkill.name} ${matchup.opponentSkill.value} — $sign"
            }
        }
        val header = if (isEn) {
            when {
                totalDelta > 0 -> "Skills favor you"
                totalDelta < 0 -> "Skills favor opponent"
                else -> "Skills are even"
            }
        } else {
            when {
                totalDelta > 0 -> "Навыки на твоей стороне"
                totalDelta < 0 -> "Навыки у соперника"
                else -> "Навыки в равновесии"
            }
        }
        return (listOf(header) + lines).joinToString("\n")
    }
}
