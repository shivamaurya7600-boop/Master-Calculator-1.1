package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CalcErrorType
import com.example.domain.CalculatorEngine
import com.example.ui.LocalizedStrings
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.FunctionMint
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MutedGray
import com.example.ui.theme.PillSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

fun buildHighlightedExpression(expression: String): AnnotatedString {
    if (expression.isEmpty()) return AnnotatedString("")
    return buildAnnotatedString {
        var i = 0
        while (i < expression.length) {
            val ch = expression[i]
            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
                        i++
                    }
                    val numToken = expression.substring(start, i)
                    val formatted = CalculatorEngine.formatDisplayNumber(numToken)
                    pushStyle(SpanStyle(color = TextPrimary))
                    append(formatted)
                    pop()
                }
                ch in setOf('+', '−', '-', '×', '*', '÷', '/', '%', '^') -> {
                    pushStyle(SpanStyle(color = AccentGreen, fontWeight = FontWeight.Medium))
                    append(ch)
                    pop()
                    i++
                }
                ch == 'π' || ch == 'e' || ch == '!' -> {
                    pushStyle(SpanStyle(color = FunctionMint, fontWeight = FontWeight.Medium))
                    append(ch)
                    pop()
                    i++
                }
                ch == '(' || ch == ')' -> {
                    pushStyle(SpanStyle(color = TextSecondary))
                    append(ch)
                    pop()
                    i++
                }
                else -> {
                    val rem = expression.substring(i)
                    val matchedFunc = listOf(
                        "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
                        "sin(", "cos(", "tan(",
                        "log(", "abs(", "ln(", "√("
                    ).firstOrNull { rem.startsWith(it) }
                    if (matchedFunc != null) {
                        val fnName = matchedFunc.dropLast(1)
                        pushStyle(SpanStyle(color = FunctionMint, fontWeight = FontWeight.Medium))
                        append(fnName)
                        pop()
                        pushStyle(SpanStyle(color = TextSecondary))
                        append('(')
                        pop()
                        i += matchedFunc.length
                    } else {
                        pushStyle(SpanStyle(color = TextPrimary))
                        append(ch)
                        pop()
                        i++
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorDisplay(
    expression: String,
    livePreview: String?,
    isSciMode: Boolean,
    isRadMode: Boolean,
    isInvMode: Boolean,
    isHindi: Boolean,
    errorType: CalcErrorType?,
    showCopiedToast: Boolean,
    strings: LocalizedStrings,
    onToggleRad: () -> Unit,
    onToggleInv: () -> Unit,
    onToggleLanguage: () -> Unit,
    onCopyExpression: () -> Unit,
    onCopyPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    var cursorVisible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(550L)
            cursorVisible = !cursorVisible
        }
    }

    val exprLength = expression.length
    val expressionFontSize = if (isSciMode) {
        when {
            exprLength <= 14 -> 30.sp
            exprLength <= 22 -> 24.sp
            else -> 20.sp
        }
    } else {
        when {
            exprLength <= 11 -> 42.sp
            exprLength <= 18 -> 32.sp
            else -> 26.sp
        }
    }

    val previewFontSize = if (isSciMode) 20.sp else 24.sp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSciMode) {
                    HeaderStatusBadge(
                        text = strings.invLabel,
                        isActive = isInvMode,
                        onClick = onToggleInv,
                        testTag = "badge_inv"
                    )
                }

                HeaderStatusBadge(
                    text = if (isRadMode) strings.radLabel else strings.degLabel,
                    isActive = isRadMode,
                    onClick = onToggleRad,
                    testTag = "badge_angle_mode"
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = PillSurface,
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, BorderSubtle, RoundedCornerShape(50))
                        .clickable(onClick = onToggleLanguage)
                        .testTag("toggle_language")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Language",
                            tint = AccentGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isHindi) "हिं" else "EN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Inline Toast / Error Pill Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            this@Column.AnimatedVisibility(
                visible = errorType != null,
                enter = fadeIn() + slideInVertically { -it / 2 },
                exit = fadeOut() + slideOutVertically { -it / 2 }
            ) {
                val msg = when (errorType) {
                    CalcErrorType.DIVIDE_BY_ZERO -> strings.errDivideByZero
                    CalcErrorType.DOMAIN_ERROR -> strings.errDomain
                    CalcErrorType.OVERFLOW -> strings.errOverflow
                    CalcErrorType.SYNTAX_ERROR, null -> strings.errSyntax
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF2B1111))
                        .border(1.dp, ErrorRed.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("error_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = msg,
                        color = ErrorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            this@Column.AnimatedVisibility(
                visible = showCopiedToast && errorType == null,
                enter = fadeIn() + slideInVertically { -it / 2 },
                exit = fadeOut() + slideOutVertically { -it / 2 }
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF132615))
                        .border(1.dp, AccentGreen.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("copied_toast"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = AccentGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = strings.copiedToast,
                        color = Color(0xFFC8E6C9),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Main Expression + Live Preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (isSciMode) 6.dp else 14.dp),
            horizontalAlignment = Alignment.End
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        enabled = expression.isNotEmpty(),
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCopyExpression
                    )
                    .testTag("display_expression"),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .horizontalScroll(scrollState),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (expression.isEmpty()) {
                        Text(
                            text = "0",
                            fontFamily = InterFontFamily,
                            fontSize = expressionFontSize,
                            fontWeight = FontWeight.Light,
                            color = MutedGray.copy(alpha = 0.45f),
                            maxLines = 1
                        )
                    } else {
                        Text(
                            text = buildHighlightedExpression(expression),
                            fontFamily = InterFontFamily,
                            fontSize = expressionFontSize,
                            fontWeight = FontWeight.Normal,
                            maxLines = 1,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = expressionFontSize,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(3.dp))
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(if (isSciMode) 28.dp else 38.dp)
                            .clip(CircleShape)
                            .background(if (cursorVisible) AccentGreen else Color.Transparent)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isSciMode) 4.dp else 8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (isSciMode) 26.dp else 34.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (livePreview != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onCopyPreview)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("display_preview"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy result",
                            tint = MutedGray.copy(alpha = 0.6f),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = livePreview,
                            fontFamily = InterFontFamily,
                            fontSize = previewFontSize,
                            fontWeight = FontWeight.Normal,
                            color = MutedGray,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = previewFontSize,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderStatusBadge(
    text: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isActive) AccentGreen.copy(alpha = 0.16f) else PillSurface,
        modifier = Modifier
            .heightIn(min = 32.dp)
            .clip(RoundedCornerShape(50))
            .border(
                width = 1.dp,
                color = if (isActive) AccentGreen.copy(alpha = 0.65f) else BorderSubtle,
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) AccentGreen else TextSecondary,
                letterSpacing = 0.6.sp
            )
        }
    }
}
