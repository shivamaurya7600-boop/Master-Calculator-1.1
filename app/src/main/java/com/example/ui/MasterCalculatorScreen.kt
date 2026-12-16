package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.CalculatorEngine
import com.example.ui.components.CalculatorDisplay
import com.example.ui.components.CalculatorKeypadArea
import com.example.ui.components.MiddleToolbar
import com.example.ui.components.OverlayDrawerHost
import com.example.ui.theme.AmoledBlack

@Composable
fun MasterCalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.isHindi) { AppStrings.forLang(state.isHindi) }
    val clipboardManager = LocalClipboardManager.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false

                if (keyEvent.key == Key.Escape) {
                    if (state.activeDrawer != null) {
                        viewModel.closeDrawer()
                    } else {
                        viewModel.onClear()
                    }
                    return@onPreviewKeyEvent true
                }

                // Disable calculator key interception while typing inside a drawer input field
                if (state.activeDrawer != null) {
                    return@onPreviewKeyEvent false
                }

                when (keyEvent.key) {
                    Key.Enter, Key.NumPadEnter -> {
                        viewModel.onEquals()
                        true
                    }
                    Key.Backspace -> {
                        viewModel.onBackspace()
                        true
                    }
                    Key.Delete -> {
                        viewModel.onClear()
                        true
                    }
                    else -> {
                        val unicode = keyEvent.nativeKeyEvent.unicodeChar
                        if (unicode != 0) {
                            when (val ch = unicode.toChar()) {
                                in '0'..'9' -> {
                                    viewModel.onDigit(ch)
                                    true
                                }
                                '.' -> {
                                    viewModel.onDecimal()
                                    true
                                }
                                '+', '-', '*', '/', '^' -> {
                                    viewModel.onOperator(ch)
                                    true
                                }
                                '%' -> {
                                    viewModel.onPercent()
                                    true
                                }
                                '(', ')' -> {
                                    viewModel.onSciToken(ch.toString())
                                    true
                                }
                                '=' -> {
                                    viewModel.onEquals()
                                    true
                                }
                                else -> false
                            }
                        } else {
                            false
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Ergonomic portrait container (adaptive width cap for tablets/foldables)
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 500.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                CalculatorDisplay(
                    expression = state.expression,
                    livePreview = state.livePreview,
                    isSciMode = state.isSciMode,
                    isRadMode = state.isRadMode,
                    isInvMode = state.isInvMode,
                    isHindi = state.isHindi,
                    errorType = state.errorType,
                    showCopiedToast = state.showCopiedToast,
                    strings = strings,
                    onToggleRad = viewModel::toggleRadMode,
                    onToggleInv = viewModel::toggleInvMode,
                    onToggleLanguage = viewModel::toggleLanguage,
                    onCopyExpression = {
                        if (state.expression.isNotEmpty()) {
                            val raw = CalculatorEngine.stripCommas(state.expression)
                            clipboardManager.setText(AnnotatedString(raw))
                            viewModel.onCopiedToClipboard()
                        }
                    },
                    onCopyPreview = {
                        state.livePreview?.let { preview ->
                            val raw = CalculatorEngine.stripCommas(preview)
                            clipboardManager.setText(AnnotatedString(raw))
                            viewModel.onCopiedToClipboard()
                        }
                    },
                    modifier = Modifier.weight(if (state.isSciMode) 0.27f else 0.34f)
                )

                MiddleToolbar(
                    isSciMode = state.isSciMode,
                    activeDrawer = state.activeDrawer,
                    hasExpression = state.expression.isNotEmpty(),
                    strings = strings,
                    onToggleSci = viewModel::toggleSciMode,
                    onSelectDrawer = viewModel::toggleDrawer,
                    onBackspace = viewModel::onBackspace
                )

                CalculatorKeypadArea(
                    isSciMode = state.isSciMode,
                    isRadMode = state.isRadMode,
                    isInvMode = state.isInvMode,
                    onDigit = viewModel::onDigit,
                    onDecimal = viewModel::onDecimal,
                    onOperator = viewModel::onOperator,
                    onParenthesis = viewModel::onParenthesis,
                    onPercent = viewModel::onPercent,
                    onToggleSign = viewModel::onToggleSign,
                    onClear = viewModel::onClear,
                    onEquals = viewModel::onEquals,
                    onToggleRad = viewModel::toggleRadMode,
                    onSciToken = viewModel::onSciToken,
                    onSquare = viewModel::onSquare,
                    onFactorial = viewModel::onFactorial,
                    modifier = Modifier.weight(if (state.isSciMode) 0.73f else 0.66f)
                )
            }

            // Scrim behind active drawer
            AnimatedVisibility(
                visible = state.activeDrawer != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.62f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = viewModel::closeDrawer
                        )
                )
            }

            // Slide-up Overlay Drawer
            AnimatedVisibility(
                visible = state.activeDrawer != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                OverlayDrawerHost(
                    state = state,
                    strings = strings,
                    onClose = viewModel::closeDrawer,
                    onInjectResult = viewModel::injectResultIntoCalculator,
                    onClearHistory = viewModel::clearHistory,
                    onSelectUnitCategory = viewModel::selectUnitCategory,
                    onUpdateUnitFrom = viewModel::updateUnitFromInput,
                    onUpdateUnitTo = viewModel::updateUnitToInput,
                    onSelectFromUnit = viewModel::selectFromUnit,
                    onSelectToUnit = viewModel::selectToUnit,
                    onSwapUnits = viewModel::swapUnits,
                    onUpdateEmiPrincipal = viewModel::updateEmiPrincipal,
                    onUpdateEmiRate = viewModel::updateEmiRate,
                    onUpdateEmiTenure = viewModel::updateEmiTenure,
                    onSetEmiTenureUnit = viewModel::setEmiTenureUnit,
                    onUpdateDiscountOriginal = viewModel::updateDiscountOriginal,
                    onUpdateDiscountPercent = viewModel::updateDiscountPercent,
                    onAddNote = viewModel::addNote,
                    onToggleNote = viewModel::toggleNote,
                    onDeleteNote = viewModel::deleteNote,
                    onClearNotes = viewModel::clearAllNotes
                )
            }
        }
    }
}
