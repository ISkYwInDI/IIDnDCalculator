package ru.university.examproject.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.university.examproject.model.DiceType
import ru.university.examproject.model.RollHistoryItem
import ru.university.examproject.model.RollMode
import ru.university.examproject.viewmodel.DiceUiState
import ru.university.examproject.viewmodel.DiceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiceCalculatorScreen(
    viewModel: DiceViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "D&D Калькулятор кубиков",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (uiState.history.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearHistory() }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Очистить историю",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // 1. Result Card
            item {
                ResultCard(uiState = uiState)
            }

            // 2. Dice Selection Grid
            item {
                Text(
                    text = "Выберите кубики",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            item {
                DiceSelectionGrid(
                    diceCounts = uiState.diceCounts,
                    onAdd = { viewModel.addDice(it) },
                    onRemove = { viewModel.removeDice(it) }
                )
            }

            // 3. Roll Settings (Mode & Modifier)
            item {
                RollSettingsSection(
                    rollMode = uiState.rollMode,
                    modifierValue = uiState.modifier,
                    onModeSelected = { viewModel.setRollMode(it) },
                    onIncrementModifier = { viewModel.incrementModifier() },
                    onDecrementModifier = { viewModel.decrementModifier() }
                )
            }

            // 4. Action Buttons (Roll & Reset)
            item {
                ActionButtons(
                    isRollEnabled = uiState.diceCounts.values.any { it > 0 },
                    onRoll = { viewModel.rollDice() },
                    onReset = { viewModel.resetPool() }
                )
            }

            // 5. History Header & Items
            if (uiState.history.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "История бросков",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Всего: ${uiState.history.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(uiState.history, key = { it.id }) { historyItem ->
                    HistoryCardItem(item = historyItem)
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun ResultCard(uiState: DiceUiState) {
    val lastRoll = uiState.lastRoll

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when {
                lastRoll?.isNat20 == true -> Color(0xFF1B5E20)
                lastRoll?.isNat1 == true -> Color(0xFFB71C1C)
                else -> MaterialTheme.colorScheme.primaryContainer
            }
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val isCritical = lastRoll?.isNat20 == true || lastRoll?.isNat1 == true

            if (isCritical) {
                Text(
                    text = if (lastRoll?.isNat20 == true) "★ КРИТИЧЕСКИЙ УСПЕХ! (Nat 20) ★" else "⚠ КРИТИЧЕСКИЙ ПРОМАХ! (Nat 1) ⚠",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Text(
                text = lastRoll?.totalSum?.toString() ?: "--",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isCritical) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = if (lastRoll != null) "Итоговый результат" else "Нажмите «Бросить кубики»",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isCritical) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )

            if (lastRoll != null) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = if (isCritical) Color.White.copy(alpha = 0.3f) else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                )

                // Detailed breakdown text
                Text(
                    text = buildBreakdownString(lastRoll),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    color = if (isCritical) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                // Show current selected formula preview
                val selectedFormula = buildSelectedFormula(uiState)
                if (selectedFormula.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Формула: $selectedFormula",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiceSelectionGrid(
    diceCounts: Map<DiceType, Int>,
    onAdd: (DiceType) -> Unit,
    onRemove: (DiceType) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 3
    ) {
        DiceType.entries.forEach { diceType ->
            val count = diceCounts[diceType] ?: 0
            DiceCard(
                diceType = diceType,
                count = count,
                onAdd = { onAdd(diceType) },
                onRemove = { onRemove(diceType) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun DiceCard(
    diceType: DiceType,
    count: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSelected = count > 0

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onAdd() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        shape = RoundedCornerShape(16.dp),
        border = if (isSelected) {
            borderBorderStroke(MaterialTheme.colorScheme.primary)
        } else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dice Icon Badge / Shape
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = diceType.label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Counter controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onRemove,
                    enabled = count > 0,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Уменьшить ${diceType.label}",
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                )

                IconButton(
                    onClick = onAdd,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Увеличить ${diceType.label}",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun borderBorderStroke(color: Color) = BorderStroke(2.dp, color)

@Composable
fun RollSettingsSection(
    rollMode: RollMode,
    modifierValue: Int,
    onModeSelected: (RollMode) -> Unit,
    onIncrementModifier: () -> Unit,
    onDecrementModifier: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Настройки d20 и модификаторы",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            // Roll Mode Chips (Normal, Advantage, Disadvantage)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RollMode.entries.forEach { mode ->
                    FilterChip(
                        selected = rollMode == mode,
                        onClick = { onModeSelected(mode) },
                        label = {
                            Text(
                                text = mode.title,
                                fontSize = 12.sp,
                                fontWeight = if (rollMode == mode) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = when (mode) {
                                RollMode.ADVANTAGE -> Color(0xFF2E7D32)
                                RollMode.DISADVANTAGE -> Color(0xFFC62828)
                                RollMode.NORMAL -> MaterialTheme.colorScheme.primary
                            },
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider()

            // Modifier Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Модификатор броска",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Добавляется к итоговой сумме",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDecrementModifier,
                        modifier = Modifier.size(36.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Минус 1"
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.width(56.dp)
                    ) {
                        Text(
                            text = if (modifierValue >= 0) "+$modifierValue" else "$modifierValue",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = onIncrementModifier,
                        modifier = Modifier.size(36.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Плюс 1"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActionButtons(
    isRollEnabled: Boolean,
    onRoll: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onReset,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Сбросить")
        }

        Button(
            onClick = onRoll,
            enabled = isRollEnabled,
            modifier = Modifier.weight(2f),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "БРОСИТЬ КУБИКИ",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun HistoryCardItem(item: RollHistoryItem) {
    val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val timeString = formatter.format(Date(item.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (item.rollMode != RollMode.NORMAL) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (item.rollMode == RollMode.ADVANTAGE) Color(0xFF2E7D32) else Color(0xFFC62828)
                        ) {
                            Text(
                                text = item.rollMode.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = buildBreakdownString(item),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                shape = CircleShape,
                color = when {
                    item.isNat20 -> Color(0xFF1B5E20)
                    item.isNat1 -> Color(0xFFB71C1C)
                    else -> MaterialTheme.colorScheme.secondaryContainer
                },
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = item.totalSum.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (item.isNat20 || item.isNat1) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

private fun buildSelectedFormula(uiState: DiceUiState): String {
    val parts = mutableListOf<String>()
    uiState.diceCounts.forEach { (dice, count) ->
        if (count > 0) {
            parts.add("${count}${dice.label}")
        }
    }
    if (parts.isEmpty()) return ""
    var formula = parts.joinToString(" + ")
    if (uiState.modifier != 0) {
        formula += if (uiState.modifier > 0) " + ${uiState.modifier}" else " - ${abs(uiState.modifier)}"
    }
    return formula
}

private fun buildBreakdownString(item: RollHistoryItem): String {
    val parts = mutableListOf<String>()

    item.groupResults.forEach { group ->
        val diceStr = group.rolls.joinToString(", ") { roll ->
            if (roll.isAdvantageOrDisadvantage && roll.discardedValue != null) {
                "${roll.value} (${roll.discardedValue})"
            } else {
                roll.value.toString()
            }
        }
        parts.add("${group.rolls.size}${group.diceType.label} [$diceStr]")
    }

    var result = parts.joinToString(" + ")
    if (item.modifier != 0) {
        result += if (item.modifier > 0) " + ${item.modifier}" else " - ${abs(item.modifier)}"
    }

    return result
}
