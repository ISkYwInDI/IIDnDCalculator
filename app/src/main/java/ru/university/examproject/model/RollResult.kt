package ru.university.examproject.model

import java.util.UUID

data class SingleDiceRoll(
    val diceType: DiceType,
    val value: Int,
    val isAdvantageOrDisadvantage: Boolean = false,
    val discardedValue: Int? = null
)

data class DiceGroupResult(
    val diceType: DiceType,
    val rolls: List<SingleDiceRoll>
) {
    val total: Int
        get() = rolls.sumOf { it.value }
}

data class RollHistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val groupResults: List<DiceGroupResult>,
    val modifier: Int,
    val rollMode: RollMode,
    val totalSum: Int,
    val isNat20: Boolean = false,
    val isNat1: Boolean = false
)
