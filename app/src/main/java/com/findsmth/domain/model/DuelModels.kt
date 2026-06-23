package com.findsmth.domain.model

data class DuelOpponent(
    val displayName: String,
    val handle: String,
    val deck: List<CollectibleCard>
)

data class DuelRoundResult(
    val roundIndex: Int,
    val playerCard: CollectibleCard,
    val opponentCard: CollectibleCard,
    val playerPower: Int,
    val opponentPower: Int,
    val playerWonRound: Boolean,
    val playerBasePower: Int = 0,
    val opponentBasePower: Int = 0,
    val playerSkillBonus: Int = 0,
    val opponentSkillBonus: Int = 0,
    val skillMatchups: List<SkillMatchup> = emptyList(),
    val skillVerdict: String = ""
)

data class SkillMatchup(
    val playerSkill: CardSkill,
    val opponentSkill: CardSkill,
    val delta: Int
)

data class SkillDuelVerdict(
    val matchups: List<SkillMatchup>,
    val totalDelta: Int,
    val summary: String
)

data class DuelMatchResult(
    val opponent: DuelOpponent,
    val playerDeck: List<CollectibleCard>,
    val rounds: List<DuelRoundResult>,
    val playerWins: Int,
    val opponentWins: Int
) {
    val playerWonMatch: Boolean get() = playerWins > opponentWins
    val isDraw: Boolean get() = playerWins == opponentWins
}

enum class DuelPhase {
    LOBBY,
    SELECTING,
    BATTLING,
    FINISHED
}
