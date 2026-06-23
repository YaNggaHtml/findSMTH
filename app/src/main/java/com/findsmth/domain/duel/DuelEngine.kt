package com.findsmth.domain.duel

import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.DuelMatchResult
import com.findsmth.domain.model.DuelOpponent
import com.findsmth.domain.model.DuelRoundResult

object DuelEngine {

    fun basePower(card: CollectibleCard): Int =
        card.attack + card.defense + (card.cp / 10) + card.rarity.ordinal * 12

    fun skillBonus(card: CollectibleCard): Int =
        card.skills.sumOf { it.value.coerceIn(0, 100) }

    fun cardPower(card: CollectibleCard): Int =
        basePower(card) + skillBonus(card)

    fun resolveMatch(
        playerDeck: List<CollectibleCard>,
        opponent: DuelOpponent,
        locale: String = "ru"
    ): DuelMatchResult {
        require(playerDeck.size == 3) { "Player deck must have 3 cards" }
        require(opponent.deck.size == 3) { "Opponent deck must have 3 cards" }

        val rounds = playerDeck.mapIndexed { index, playerCard ->
            val opponentCard = opponent.deck[index]
            resolveRound(index + 1, playerCard, opponentCard, locale)
        }

        val playerWins = rounds.count { it.playerWonRound }
        val opponentWins = rounds.count { !it.playerWonRound && it.playerPower != it.opponentPower }

        return DuelMatchResult(
            opponent = opponent,
            playerDeck = playerDeck,
            rounds = rounds,
            playerWins = playerWins,
            opponentWins = opponentWins
        )
    }

    private fun resolveRound(
        roundIndex: Int,
        playerCard: CollectibleCard,
        opponentCard: CollectibleCard,
        locale: String
    ): DuelRoundResult {
        val player = DuelSkillAdjudicator.normalizeForDuel(playerCard, locale)
        val opponent = DuelSkillAdjudicator.normalizeForDuel(opponentCard, locale)

        val verdict = DuelSkillAdjudicator.adjudicate(player, opponent, locale)
        val playerBase = basePower(player)
        val opponentBase = basePower(opponent)
        val playerPassive = DuelSkillAdjudicator.passiveSkillPower(player.skills)
        val opponentPassive = DuelSkillAdjudicator.passiveSkillPower(opponent.skills)
        val matchupShift = verdict.totalDelta / 2

        val playerSkillBonus = playerPassive + matchupShift
        val opponentSkillBonus = opponentPassive - matchupShift
        val playerPower = playerBase + playerSkillBonus
        val opponentPower = opponentBase + opponentSkillBonus

        return DuelRoundResult(
            roundIndex = roundIndex,
            playerCard = player,
            opponentCard = opponent,
            playerPower = playerPower,
            opponentPower = opponentPower,
            playerWonRound = playerPower > opponentPower,
            playerBasePower = playerBase,
            opponentBasePower = opponentBase,
            playerSkillBonus = playerSkillBonus,
            opponentSkillBonus = opponentSkillBonus,
            skillMatchups = verdict.matchups,
            skillVerdict = verdict.summary
        )
    }
}
