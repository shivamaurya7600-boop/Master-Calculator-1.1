package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.ui.DrawerTab
import com.example.ui.LocalizedStrings
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentGreenDeep
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.FunctionMint
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.KeySurface
import com.example.ui.theme.KeySurfaceElevated
import com.example.ui.theme.PillSurface
import com.example.ui.theme.SciKeySurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MiddleToolbar(
    isSciMode: Boolean,
    activeDrawer: DrawerTab?,
    hasExpression: Boolean,
    strings: LocalizedStrings,
    onToggleSci: () -> Unit,
    onSelectDrawer: (DrawerTab) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToolbarPill(
                    label = strings.sciLabel,
                    icon = Icons.Rounded.Functions,
                    isActive = isSciMode,
                    onClick = onToggleSci,
                    testTag = "key_sci"
                )
                ToolbarPill(
                    label = strings.tabHistory,
                    icon = Icons.Rounded.History,
                    isActive = activeDrawer == DrawerTab.HISTORY,
                    onClick = { onSelectDrawer(DrawerTab.HISTORY) },
                    testTag = "tab_history"
                )
                ToolbarPill(
                    label = strings.tabUnits,
                    icon = Icons.Rounded.SwapHoriz,
                    isActive = activeDrawer == DrawerTab.UNITS,
                    onClick = { onSelectDrawer(DrawerTab.UNITS) },
                    testTag = "tab_units"
                )
                ToolbarPill(
                    label = strings.tabEmi,
                    icon = Icons.Rounded.AccountBalance,
                    isActive = activeDrawer == DrawerTab.EMI,
                    onClick = { onSelectDrawer(DrawerTab.EMI) },
                    testTag = "tab_emi"
                )
                ToolbarPill(
                    label = strings.tabDiscount,
                    icon = Icons.Rounded.LocalOffer,
                    isActive = activeDrawer == DrawerTab.DISCOUNT,
                    onClick = { onSelectDrawer(DrawerTab.DISCOUNT) },
                    testTag = "tab_discount"
                )
                ToolbarPill(
                    label = strings.tabNotes,
                    icon = Icons.Rounded.EditNote,
                    isActive = activeDrawer == DrawerTab.NOTES,
                    onClick = { onSelectDrawer(DrawerTab.NOTES) },
                    testTag = "tab_notes"
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBackspace()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("key_backspace")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Backspace",
                    tint = if (hasExpression) AccentGreen else AccentGreen.copy(alpha = 0.45f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        HorizontalDivider(
            color = BorderSubtle.copy(alpha = 0.7f),
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun ToolbarPill(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val bg = if (isActive) AccentGreen.copy(alpha = 0.16f) else PillSurface
    val borderColor = if (isActive) AccentGreen else BorderSubtle
    val contentColor = if (isActive) AccentGreen else TextSecondary

    Row(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isActive) TextPrimary else contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun CalculatorKeypadArea(
    isSciMode: Boolean,
    isRadMode: Boolean,
    isInvMode: Boolean,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onParenthesis: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onToggleRad: () -> Unit,
    onSciToken: (String) -> Unit,
    onSquare: () -> Unit,
    onFactorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        val totalHeight = maxHeight
        val totalWidth = maxWidth
        val sciSpacing = 6.dp
        val mainSpacing = if (isSciMode) 8.dp else 10.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom
        ) {
            AnimatedVisibility(
                visible = isSciMode,
                enter = expandVertically(spring()) + fadeIn(),
                exit = shrinkVertically(spring()) + fadeOut()
            ) {
                val sciHeight = (totalHeight * 0.34f).coerceIn(126.dp, 195.dp)
                ScientificGrid(
                    isRadMode = isRadMode,
                    isInvMode = isInvMode,
                    onToggleRad = onToggleRad,
                    onSciToken = onSciToken,
                    onOperator = onOperator,
                    onSquare = onSquare,
                    onFactorial = onFactorial,
                    spacing = sciSpacing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(sciHeight)
                        .padding(bottom = 8.dp)
                )
            }

            val remainingHeight = if (isSciMode) {
                totalHeight - (totalHeight * 0.34f).coerceIn(126.dp, 195.dp) - 8.dp
            } else {
                totalHeight
            }

            StandardKeypadGrid(
                isSciMode = isSciMode,
                availableWidth = totalWidth,
                availableHeight = remainingHeight,
                spacing = mainSpacing,
                onDigit = onDigit,
                onDecimal = onDecimal,
                onOperator = onOperator,
                onParenthesis = onParenthesis,
                onPercent = onPercent,
                onToggleSign = onToggleSign,
                onClear = onClear,
                onEquals = onEquals
            )
        }
    }
}

@Composable
private fun ScientificGrid(
    isRadMode: Boolean,
    isInvMode: Boolean,
    onToggleRad: () -> Unit,
    onSciToken: (String) -> Unit,
    onOperator: (Char) -> Unit,
    onSquare: () -> Unit,
    onFactorial: () -> Unit,
    spacing: Dp,
    modifier: Modifier = Modifier
) {
    val sinLabel = if (isInvMode) "sin⁻¹" else "sin"
    val sinToken = if (isInvMode) "sin⁻¹(" else "sin("
    val cosLabel = if (isInvMode) "cos⁻¹" else "cos"
    val cosToken = if (isInvMode) "cos⁻¹(" else "cos("
    val tanLabel = if (isInvMode) "tan⁻¹" else "tan"
    val tanToken = if (isInvMode) "tan⁻¹(" else "tan("

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        // Row 1: Rad/Deg, sin, cos, tan, ln
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            SciButton(
                label = if (isRadMode) "Rad" else "Deg",
                accent = true,
                onClick = onToggleRad,
                testTag = "sci_rad_deg",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = sinLabel,
                onClick = { onSciToken(sinToken) },
                testTag = "sci_sin",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = cosLabel,
                onClick = { onSciToken(cosToken) },
                testTag = "sci_cos",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = tanLabel,
                onClick = { onSciToken(tanToken) },
                testTag = "sci_tan",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = "ln",
                onClick = { onSciToken("ln(") },
                testTag = "sci_ln",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: log, e^x, e, √, π
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            SciButton(
                label = "log",
                onClick = { onSciToken("log(") },
                testTag = "sci_log",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = "eˣ",
                onClick = { onSciToken("e^(") },
                testTag = "sci_exp",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = "e",
                onClick = { onSciToken("e") },
                testTag = "sci_e",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = "√",
                onClick = { onSciToken("√(") },
                testTag = "sci_sqrt",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = "π",
                onClick = { onSciToken("π") },
                testTag = "sci_pi",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: 1/x, x², xʸ, |x|, x!
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            SciButton(
                label = "1/x",
                onClick = { onSciToken("1÷(") },
                testTag = "sci_inv_x",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = "x²",
                onClick = onSquare,
                testTag = "sci_sq",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = "xʸ",
                onClick = { onOperator('^') },
                testTag = "sci_pow",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = "|x|",
                onClick = { onSciToken("abs(") },
                testTag = "sci_abs",
                modifier = Modifier.weight(1f)
            )
            SciButton(
                label = "x!",
                onClick = onFactorial,
                testTag = "sci_fact",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StandardKeypadGrid(
    isSciMode: Boolean,
    availableWidth: Dp,
    availableHeight: Dp,
    spacing: Dp,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onParenthesis: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit
) {
    val maxKeyWidth = (availableWidth - spacing * 3) / 4
    val maxKeyHeight = (availableHeight - spacing * 4) / 5
    val circleSize = min(maxKeyWidth, maxKeyHeight).coerceAtLeast(48.dp)
    val sciRowHeight = maxKeyHeight.coerceAtLeast(48.dp)
    val keyW = if (isSciMode) maxKeyWidth else circleSize
    val keyH = if (isSciMode) sciRowHeight else circleSize
    val fontSize = if (isSciMode) 22.sp else 27.sp

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing, Alignment.Bottom),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Row 1: C, ( ), %, ÷
        KeypadRow(spacing = spacing, rowHeight = keyH) {
            CalcKey(
                label = "C",
                textColor = ErrorRed,
                fontSize = fontSize,
                isCircle = !isSciMode,
                keyWidth = keyW,
                keyHeight = keyH,
                onClick = onClear,
                testTag = "key_clear"
            )
            CalcKey(
                label = "( )",
                textColor = AccentGreen,
                fontSize = if (isSciMode) 19.sp else 23.sp,
                isCircle = !isSciMode,
                keyWidth = keyW,
                keyHeight = keyH,
                onClick = onParenthesis,
                testTag = "key_paren"
            )
            CalcKey(
                label = "%",
                textColor = AccentGreen,
                fontSize = fontSize,
                isCircle = !isSciMode,
                keyWidth = keyW,
                keyHeight = keyH,
                onClick = onPercent,
                testTag = "key_percent"
            )
            CalcKey(
                label = "÷",
                textColor = AccentGreen,
                backgroundColor = KeySurfaceElevated,
                fontSize = if (isSciMode) 26.sp else 32.sp,
                isCircle = !isSciMode,
                keyWidth = keyW,
                keyHeight = keyH,
                onClick = { onOperator('÷') },
                testTag = "key_div"
            )
        }

        // Row 2: 7, 8, 9, ×
        KeypadRow(spacing = spacing, rowHeight = keyH) {
            CalcKey("7", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = { onDigit('7') }, testTag = "key_7")
            CalcKey("8", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = { onDigit('8') }, testTag = "key_8")
            CalcKey("9", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = { onDigit('9') }, testTag = "key_9")
            CalcKey(
                label = "×",
                textColor = AccentGreen,
                backgroundColor = KeySurfaceElevated,
                fontSize = if (isSciMode) 26.sp else 32.sp,
                isCircle = !isSciMode,
                keyWidth = keyW,
                keyHeight = keyH,
                onClick = { onOperator('×') },
                testTag = "key_mul"
            )
        }

        // Row 3: 4, 5, 6, −
        KeypadRow(spacing = spacing, rowHeight = keyH) {
            CalcKey("4", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = { onDigit('4') }, testTag = "key_4")
            CalcKey("5", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = { onDigit('5') }, testTag = "key_5")
            CalcKey("6", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = { onDigit('6') }, testTag = "key_6")
            CalcKey(
                label = "−",
                textColor = AccentGreen,
                backgroundColor = KeySurfaceElevated,
                fontSize = if (isSciMode) 26.sp else 32.sp,
                isCircle = !isSciMode,
                keyWidth = keyW,
                keyHeight = keyH,
                onClick = { onOperator('−') },
                testTag = "key_minus"
            )
        }

        // Row 4: 1, 2, 3, +
        KeypadRow(spacing = spacing, rowHeight = keyH) {
            CalcKey("1", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = { onDigit('1') }, testTag = "key_1")
            CalcKey("2", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = { onDigit('2') }, testTag = "key_2")
            CalcKey("3", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = { onDigit('3') }, testTag = "key_3")
            CalcKey(
                label = "+",
                textColor = AccentGreen,
                backgroundColor = KeySurfaceElevated,
                fontSize = if (isSciMode) 26.sp else 32.sp,
                isCircle = !isSciMode,
                keyWidth = keyW,
                keyHeight = keyH,
                onClick = { onOperator('+') },
                testTag = "key_plus"
            )
        }

        // Row 5: +/−, 0, ., =
        KeypadRow(spacing = spacing, rowHeight = keyH) {
            CalcKey(
                label = "+/−",
                textColor = TextPrimary,
                fontSize = if (isSciMode) 18.sp else 21.sp,
                isCircle = !isSciMode,
                keyWidth = keyW,
                keyHeight = keyH,
                onClick = onToggleSign,
                testTag = "key_sign"
            )
            CalcKey("0", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = { onDigit('0') }, testTag = "key_0")
            CalcKey(".", TextPrimary, fontSize = fontSize, isCircle = !isSciMode, keyWidth = keyW, keyHeight = keyH, onClick = onDecimal, testTag = "key_dot")
            EqualsKey(
                fontSize = if (isSciMode) 26.sp else 32.sp,
                isCircle = !isSciMode,
                keyWidth = keyW,
                keyHeight = keyH,
                onClick = onEquals
            )
        }
    }
}

@Composable
private fun KeypadRow(
    spacing: Dp,
    rowHeight: Dp,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight.coerceAtLeast(48.dp)),
        horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}

@Composable
private fun CalcKey(
    label: String,
    textColor: Color,
    backgroundColor: Color = KeySurface,
    fontSize: TextUnit,
    isCircle: Boolean,
    keyWidth: Dp,
    keyHeight: Dp,
    onClick: () -> Unit,
    testTag: String
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "keyScale"
    )
    val shape = if (isCircle) CircleShape else RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .size(width = keyWidth, height = keyHeight)
            .scale(scale)
            .clip(shape)
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.2f)),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = fontSize,
            fontWeight = FontWeight.Normal,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun EqualsKey(
    fontSize: TextUnit,
    isCircle: Boolean,
    keyWidth: Dp,
    keyHeight: Dp,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "equalsScale"
    )
    val shape = if (isCircle) CircleShape else RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .size(width = keyWidth, height = keyHeight)
            .scale(scale)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(AccentGreen, AccentGreenDeep)
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.25f)),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .testTag("key_equals"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "=",
            fontFamily = InterFontFamily,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun SciButton(
    label: String,
    accent: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "sciScale"
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(if (accent) AccentGreen.copy(alpha = 0.16f) else SciKeySurface)
            .border(
                width = 1.dp,
                color = if (accent) AccentGreen.copy(alpha = 0.55f) else BorderSubtle,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.15f)),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 14.sp,
            fontWeight = if (accent) FontWeight.SemiBold else FontWeight.Medium,
            color = if (accent) AccentGreen else FunctionMint,
            maxLines = 1
        )
    }
}
