package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HistoryEntity
import com.example.data.NoteEntity
import com.example.domain.CalculatorEngine
import com.example.domain.DiscountCalculator
import com.example.domain.EmiCalculator
import com.example.domain.UnitCategory
import com.example.domain.UnitConverter
import com.example.domain.UnitItem
import com.example.ui.CalculatorUiState
import com.example.ui.DiscountState
import com.example.ui.DrawerTab
import com.example.ui.EmiState
import com.example.ui.LocalizedStrings
import com.example.ui.UnitConverterState
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentGreenDeep
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.KeySurface
import com.example.ui.theme.KeySurfaceElevated
import com.example.ui.theme.MutedGray
import com.example.ui.theme.PillSurface
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OverlayDrawerHost(
    state: CalculatorUiState,
    strings: LocalizedStrings,
    onClose: () -> Unit,
    onInjectResult: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSelectUnitCategory: (UnitCategory) -> Unit,
    onUpdateUnitFrom: (String) -> Unit,
    onUpdateUnitTo: (String) -> Unit,
    onSelectFromUnit: (UnitItem) -> Unit,
    onSelectToUnit: (UnitItem) -> Unit,
    onSwapUnits: () -> Unit,
    onUpdateEmiPrincipal: (String) -> Unit,
    onUpdateEmiRate: (String) -> Unit,
    onUpdateEmiTenure: (String) -> Unit,
    onSetEmiTenureUnit: (Boolean) -> Unit,
    onUpdateDiscountOriginal: (String) -> Unit,
    onUpdateDiscountPercent: (String) -> Unit,
    onAddNote: (String) -> Unit,
    onToggleNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onClearNotes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = state.activeDrawer ?: return

    BackHandler(enabled = true) {
        onClose()
    }

    val title = when (active) {
        DrawerTab.HISTORY -> strings.historyTitle
        DrawerTab.UNITS -> strings.unitsTitle
        DrawerTab.EMI -> strings.emiTitle
        DrawerTab.DISCOUNT -> strings.discountTitle
        DrawerTab.NOTES -> strings.notesTitle
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .border(1.dp, BorderSubtle, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = SurfaceDark,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 280.dp, max = 460.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Drag Indicator
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(BorderSubtle)
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Drawer Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("drawer_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = TextSecondary
                    )
                }
            }

            HorizontalDivider(color = BorderSubtle.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))

            when (active) {
                DrawerTab.HISTORY -> HistoryDrawerContent(
                    history = state.history,
                    strings = strings,
                    onSelectEntry = { onInjectResult(it.resultRaw) },
                    onClearHistory = onClearHistory
                )
                DrawerTab.UNITS -> UnitsDrawerContent(
                    unitState = state.unitState,
                    isHindi = state.isHindi,
                    strings = strings,
                    onSelectCategory = onSelectUnitCategory,
                    onUpdateFrom = onUpdateUnitFrom,
                    onUpdateTo = onUpdateUnitTo,
                    onSelectFromUnit = onSelectFromUnit,
                    onSelectToUnit = onSelectToUnit,
                    onSwapUnits = onSwapUnits,
                    onUseResult = { onInjectResult(state.unitState.toInput) }
                )
                DrawerTab.EMI -> EmiDrawerContent(
                    emiState = state.emiState,
                    strings = strings,
                    onUpdatePrincipal = onUpdateEmiPrincipal,
                    onUpdateRate = onUpdateEmiRate,
                    onUpdateTenure = onUpdateEmiTenure,
                    onSetTenureUnit = onSetEmiTenureUnit,
                    onUseEmi = { emi -> onInjectResult(emi.toString()) }
                )
                DrawerTab.DISCOUNT -> DiscountDrawerContent(
                    discountState = state.discountState,
                    strings = strings,
                    onUpdateOriginal = onUpdateDiscountOriginal,
                    onUpdatePercent = onUpdateDiscountPercent,
                    onUseFinalPrice = { finalPrice ->
                        val raw = CalculatorEngine.formatRawNumber(finalPrice).replace('−', '-')
                        onInjectResult(raw)
                    }
                )
                DrawerTab.NOTES -> NotesDrawerContent(
                    notes = state.notes,
                    strings = strings,
                    onAddNote = onAddNote,
                    onToggleNote = onToggleNote,
                    onDeleteNote = onDeleteNote,
                    onClearNotes = onClearNotes
                )
            }
        }
    }
}

@Composable
private fun HistoryDrawerContent(
    history: List<HistoryEntity>,
    strings: LocalizedStrings,
    onSelectEntry: (HistoryEntity) -> Unit,
    onClearHistory: () -> Unit
) {
    if (history.isEmpty()) {
        DrawerEmptyState(
            icon = Icons.Rounded.History,
            title = strings.emptyHistoryTitle,
            subtitle = strings.emptyHistoryHint
        )
        return
    }

    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.tapToLoadHint,
                fontSize = 12.sp,
                color = MutedGray
            )
            TextButton(
                onClick = onClearHistory,
                modifier = Modifier.testTag("btn_clear_history")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.clearHistory, color = ErrorRed, fontSize = 12.sp)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(history, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(KeySurface)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                        .clickable { onSelectEntry(item) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("history_item_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.expression,
                            fontSize = 14.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = timeFormat.format(Date(item.timestamp)),
                            fontSize = 11.sp,
                            color = MutedGray
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "= ${item.resultFormatted}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitsDrawerContent(
    unitState: UnitConverterState,
    isHindi: Boolean,
    strings: LocalizedStrings,
    onSelectCategory: (UnitCategory) -> Unit,
    onUpdateFrom: (String) -> Unit,
    onUpdateTo: (String) -> Unit,
    onSelectFromUnit: (UnitItem) -> Unit,
    onSelectToUnit: (UnitItem) -> Unit,
    onSwapUnits: () -> Unit,
    onUseResult: () -> Unit
) {
    val units = remember(unitState.category) { UnitConverter.unitsFor(unitState.category) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Category Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitCategory.entries.forEach { cat ->
                val selected = cat == unitState.category
                Box(
                    modifier = Modifier
                        .heightIn(min = 36.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) AccentGreen.copy(alpha = 0.18f) else PillSurface)
                        .border(
                            1.dp,
                            if (selected) AccentGreen else BorderSubtle,
                            RoundedCornerShape(50)
                        )
                        .clickable { onSelectCategory(cat) }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isHindi) cat.labelHi else cat.labelEn,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) AccentGreen else TextSecondary
                    )
                }
            }
        }

        // From Row
        UnitInputRow(
            label = strings.fromLabel,
            value = unitState.fromInput,
            selectedUnit = unitState.fromUnit,
            units = units,
            isHindi = isHindi,
            onValueChange = onUpdateFrom,
            onSelectUnit = onSelectFromUnit,
            testTag = "unit_from_input"
        )

        // Swap Button
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = KeySurfaceElevated,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(1.dp, BorderSubtle, CircleShape)
                    .clickable(onClick = onSwapUnits)
                    .testTag("unit_swap_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = strings.swapUnits,
                        tint = AccentGreen
                    )
                }
            }
        }

        // To Row
        UnitInputRow(
            label = strings.toLabel,
            value = unitState.toInput,
            selectedUnit = unitState.toUnit,
            units = units,
            isHindi = isHindi,
            onValueChange = onUpdateTo,
            onSelectUnit = onSelectToUnit,
            testTag = "unit_to_input"
        )

        DrawerPrimaryButton(
            text = strings.useResultInCalc,
            enabled = unitState.toInput.toDoubleOrNull() != null,
            onClick = onUseResult,
            testTag = "unit_use_result"
        )
    }
}

@Composable
private fun UnitInputRow(
    label: String,
    value: String,
    selectedUnit: UnitItem,
    units: List<UnitItem>,
    isHindi: Boolean,
    onValueChange: (String) -> Unit,
    onSelectUnit: (UnitItem) -> Unit,
    testTag: String
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, fontSize = 12.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
            ),
            colors = darkOutlinedTextFieldColors(),
            modifier = Modifier
                .weight(1f)
                .testTag(testTag)
        )

        Box {
            Row(
                modifier = Modifier
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KeySurfaceElevated)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = selectedUnit.symbol,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentGreen
                )
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = null,
                    tint = TextSecondary
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(KeySurfaceElevated)
            ) {
                units.forEach { item ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${item.symbol} (${if (isHindi) item.nameHi else item.nameEn})",
                                color = if (item.id == selectedUnit.id) AccentGreen else TextPrimary,
                                fontSize = 14.sp
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelectUnit(item)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmiDrawerContent(
    emiState: EmiState,
    strings: LocalizedStrings,
    onUpdatePrincipal: (String) -> Unit,
    onUpdateRate: (String) -> Unit,
    onUpdateTenure: (String) -> Unit,
    onSetTenureUnit: (Boolean) -> Unit,
    onUseEmi: (Long) -> Unit
) {
    val principal = emiState.principalInput.toDoubleOrNull() ?: 0.0
    val rate = emiState.rateInput.toDoubleOrNull() ?: 0.0
    val tenure = emiState.tenureInput.toDoubleOrNull() ?: 0.0
    val result = remember(principal, rate, tenure, emiState.isYears) {
        EmiCalculator.calculate(principal, rate, tenure, emiState.isYears)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = emiState.principalInput,
                onValueChange = onUpdatePrincipal,
                label = { Text(strings.principalLabel, fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = darkOutlinedTextFieldColors(),
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("emi_principal_input")
            )
            OutlinedTextField(
                value = emiState.rateInput,
                onValueChange = onUpdateRate,
                label = { Text(strings.rateLabel, fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = darkOutlinedTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("emi_rate_input")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = emiState.tenureInput,
                onValueChange = onUpdateTenure,
                label = { Text(strings.tenureLabel, fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = darkOutlinedTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("emi_tenure_input")
            )

            Row(
                modifier = Modifier
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KeySurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TenureToggleChip(
                    label = strings.yearsLabel,
                    selected = emiState.isYears,
                    onClick = { onSetTenureUnit(true) }
                )
                TenureToggleChip(
                    label = strings.monthsLabel,
                    selected = !emiState.isYears,
                    onClick = { onSetTenureUnit(false) }
                )
            }
        }

        if (result != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(KeySurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.monthlyEmiLabel, fontSize = 13.sp, color = TextSecondary)
                    Text(
                        text = CalculatorEngine.formatDisplayNumber(result.roundedMonthlyEmi.toString()),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGreen
                    )
                }

                // Principal vs Interest Ratio Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(KeySurfaceElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(result.principalFraction.coerceIn(0.05f, 1f))
                            .height(8.dp)
                            .background(AccentGreen)
                    )
                    if (result.principalFraction < 0.99f) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .background(Color(0xFFFFB74D))
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(strings.totalInterestLabel, fontSize = 11.sp, color = Color(0xFFFFB74D))
                        Text(
                            text = CalculatorEngine.formatDisplayNumber(
                                CalculatorEngine.formatRawNumber(result.totalInterest)
                            ),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(strings.totalPayableLabel, fontSize = 11.sp, color = MutedGray)
                        Text(
                            text = CalculatorEngine.formatDisplayNumber(
                                CalculatorEngine.formatRawNumber(result.totalPayable)
                            ),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        DrawerPrimaryButton(
            text = strings.useEmiInCalc,
            enabled = result != null,
            onClick = { result?.let { onUseEmi(it.roundedMonthlyEmi) } },
            testTag = "emi_use_result"
        )
    }
}

@Composable
private fun TenureToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) AccentGreen.copy(alpha = 0.2f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) AccentGreen else TextSecondary
        )
    }
}

@Composable
private fun DiscountDrawerContent(
    discountState: DiscountState,
    strings: LocalizedStrings,
    onUpdateOriginal: (String) -> Unit,
    onUpdatePercent: (String) -> Unit,
    onUseFinalPrice: (Double) -> Unit
) {
    val orig = discountState.originalInput.toDoubleOrNull()
    val pct = discountState.discountPercentInput.toDoubleOrNull()
    val result = remember(orig, pct) {
        if (orig != null && pct != null) DiscountCalculator.calculate(orig, pct) else null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = discountState.originalInput,
                onValueChange = onUpdateOriginal,
                label = { Text(strings.originalAmountLabel, fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = darkOutlinedTextFieldColors(),
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("discount_original_input")
            )
            OutlinedTextField(
                value = discountState.discountPercentInput,
                onValueChange = onUpdatePercent,
                label = { Text(strings.discountPercentLabel, fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = darkOutlinedTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("discount_percent_input")
            )
        }

        // Quick % presets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("5", "10", "15", "20", "25", "50").forEach { preset ->
                val active = discountState.discountPercentInput == preset
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (active) AccentGreen.copy(alpha = 0.18f) else PillSurface)
                        .border(1.dp, if (active) AccentGreen else BorderSubtle, RoundedCornerShape(50))
                        .clickable { onUpdatePercent(preset) }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$preset%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (active) AccentGreen else TextSecondary
                    )
                }
            }
        }

        if (result != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(KeySurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(strings.finalPriceLabel, fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CalculatorEngine.formatDisplayNumber(
                            CalculatorEngine.formatRawNumber(result.finalPrice)
                        ),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGreen
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(strings.youSaveLabel, fontSize = 12.sp, color = MutedGray)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CalculatorEngine.formatDisplayNumber(
                            CalculatorEngine.formatRawNumber(result.savedAmount)
                        ),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF81C784)
                    )
                }
            }
        }

        DrawerPrimaryButton(
            text = strings.useFinalPriceInCalc,
            enabled = result != null,
            onClick = { result?.let { onUseFinalPrice(it.finalPrice) } },
            testTag = "discount_use_result"
        )
    }
}

@Composable
private fun NotesDrawerContent(
    notes: List<NoteEntity>,
    strings: LocalizedStrings,
    onAddNote: (String) -> Unit,
    onToggleNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onClearNotes: () -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 120) draft = it },
                placeholder = { Text(strings.notePlaceholder, fontSize = 13.sp, color = MutedGray) },
                singleLine = true,
                supportingText = {
                    Text("${draft.length}/120", fontSize = 11.sp, color = MutedGray)
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (draft.isNotBlank()) {
                            onAddNote(draft)
                            draft = ""
                        }
                    }
                ),
                colors = darkOutlinedTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("notes_input")
            )

            Box(
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (draft.isNotBlank()) Brush.linearGradient(listOf(AccentGreen, AccentGreenDeep))
                        else Brush.linearGradient(listOf(KeySurfaceElevated, KeySurfaceElevated))
                    )
                    .clickable(enabled = draft.isNotBlank()) {
                        onAddNote(draft)
                        draft = ""
                    }
                    .testTag("notes_add_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = strings.addNoteLabel,
                    tint = if (draft.isNotBlank()) Color.White else MutedGray
                )
            }
        }

        if (notes.isEmpty()) {
            DrawerEmptyState(
                icon = Icons.Rounded.EditNote,
                title = strings.emptyNotesTitle,
                subtitle = strings.emptyNotesHint
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onClearNotes,
                    modifier = Modifier.testTag("btn_clear_notes")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.clearAllNotes, color = ErrorRed, fontSize = 12.sp)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notes, key = { it.id }) { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(KeySurface)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                            .clickable { onToggleNote(note) }
                            .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                            .testTag("note_item_${note.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (note.isCompleted) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (note.isCompleted) AccentGreen else MutedGray,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = note.text,
                            fontSize = 14.sp,
                            color = if (note.isCompleted) MutedGray else TextPrimary,
                            textDecoration = if (note.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onDeleteNote(note) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete note",
                                tint = ErrorRed.copy(alpha = 0.85f),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MutedGray.copy(alpha = 0.55f),
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = MutedGray
        )
    }
}

@Composable
private fun DrawerPrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AccentGreen,
            contentColor = Color.White,
            disabledContainerColor = KeySurfaceElevated,
            disabledContentColor = MutedGray
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun darkOutlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = AccentGreen,
    unfocusedBorderColor = BorderSubtle,
    focusedLabelColor = AccentGreen,
    unfocusedLabelColor = TextSecondary,
    cursorColor = AccentGreen,
    focusedContainerColor = KeySurface,
    unfocusedContainerColor = KeySurface
)
