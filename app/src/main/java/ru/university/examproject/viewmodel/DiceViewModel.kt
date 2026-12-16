package ru.university.examproject.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ru.university.examproject.model.DiceGroupResult
import ru.university.examproject.model.DiceType
import ru.university.examproject.model.RollHistoryItem
import ru.university.examproject.model.RollMode
import ru.university.examproject.model.SingleDiceRoll
import kotlin.random.Random

data class DiceUiState(
    val diceCounts: Map<DiceType, Int> = DiceType.entries.associateWith { 0 },
    val modifier: Int = 0,
    val rollMode: RollMode = RollMode.NORMAL,
    val lastRoll: RollHistoryItem? = null,
    val history: List<RollHistoryItem> = emptyList()
)

class DiceViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DiceUiState())
    val uiState: StateFlow<DiceUiState> = _uiState.asStateFlow()

    fun addDice(diceType: DiceType) {
        _uiState.update { currentState ->
            val currentCount = currentState.diceCounts[diceType] ?: 0
            val newCounts = currentState.diceCounts.toMutableMap()
            newCounts[diceType] = currentCount + 1
            currentState.copy(diceCounts = newCounts)
        }
    }

    fun removeDice(diceType: DiceType) {
        _uiState.update { currentState ->
            val currentCount = currentState.diceCounts[diceType] ?: 0
            if (currentCount > 0) {
                val newCounts = currentState.diceCounts.toMutableMap()
                newCounts[diceType] = currentCount - 1
                currentState.copy(diceCounts = newCounts)
            } else {
                currentState
            }
        }
    }

    fun setModifier(modifier: Int) {
        _uiState.update { currentState ->
            currentState.copy(modifier = modifier)
        }
    }

    fun incrementModifier() {
        _uiState.update { currentState ->
            currentState.copy(modifier = currentState.modifier + 1)
        }
    }

    fun decrementModifier() {
        _uiState.update { currentState ->
            currentState.copy(modifier = currentState.modifier - 1)
        }
    }

    fun setRollMode(rollMode: RollMode) {
        _uiState.update { currentState ->
            currentState.copy(rollMode = rollMode)
        }
    }

    fun rollDice() {
        val currentState = _uiState.value
        val selectedDice = currentState.diceCounts.filterValues { it > 0 }

        if (selectedDice.isEmpty()) return

        val groupResults = mutableListOf<DiceGroupResult>()
        var isNat20 = false
        var isNat1 = false

        selectedDice.forEach { (diceType, count) ->
            val rolls = mutableListOf<SingleDiceRoll>()
            for (i in 0 until count) {
                if (diceType == DiceType.D20 && currentState.rollMode != RollMode.NORMAL) {
                    val roll1 = Random.nextInt(1, 21)
                    val roll2 = Random.nextInt(1, 21)
                    val chosen = if (currentState.rollMode == RollMode.ADVANTAGE) {
                        maxOf(roll1, roll2)
                    } else {
                        minOf(roll1, roll2)
                    }
                    val discarded = if (chosen == roll1) roll2 else roll1
                    if (chosen == 20) isNat20 = true
                    if (chosen == 1) isNat1 = true
                    rolls.add(
                        SingleDiceRoll(
                            diceType = diceType,
                            value = chosen,
                            isAdvantageOrDisadvantage = true,
                            discardedValue = discarded
                        )
                    )
                } else {
                    val rollVal = Random.nextInt(1, diceType.maxVal + 1)
                    if (diceType == DiceType.D20) {
                        if (rollVal == 20) isNat20 = true
                        if (rollVal == 1) isNat1 = true
                    }
                    rolls.add(SingleDiceRoll(diceType = diceType, value = rollVal))
                }
            }
            groupResults.add(DiceGroupResult(diceType = diceType, rolls = rolls))
        }

        val totalDiceSum = groupResults.sumOf { it.total }
        val finalTotal = totalDiceSum + currentState.modifier

        val newRoll = RollHistoryItem(
            groupResults = groupResults,
            modifier = currentState.modifier,
            rollMode = currentState.rollMode,
            totalSum = finalTotal,
            isNat20 = isNat20,
            isNat1 = isNat1
        )

        _uiState.update { state ->
            state.copy(
                lastRoll = newRoll,
                history = listOf(newRoll) + state.history
            )
        }
    }

    fun resetPool() {
        _uiState.update { currentState ->
            currentState.copy(
                diceCounts = DiceType.entries.associateWith { 0 },
                modifier = 0,
                rollMode = RollMode.NORMAL
            )
        }
    }

    fun clearHistory() {
        _uiState.update { currentState ->
            currentState.copy(history = emptyList(), lastRoll = null)
        }
    }
}
