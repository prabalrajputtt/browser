package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DefaultShortcuts
import com.example.model.QuickShortcut
import com.example.model.SearchEngine
import com.example.model.SuggestionResult
import com.example.ui.components.GeminiVectorIcon
import com.example.ui.components.GoogleLensVectorIcon
import com.example.ui.components.ShortcutBrandIcon
import com.example.ui.theme.LocalBlankSlateGlass

@Composable
fun HomeScreen(
    selectedEngine: SearchEngine,
    searchQuery: String,
    suggestions: SuggestionResult,
    isEngineMenuOpen: Boolean,
    customShortcuts: List<QuickShortcut>,
    onSearchQueryChange: (String) -> Unit,
    onToggleEngineMenu: () -> Unit,
    onSelectEngine: (SearchEngine) -> Unit,
    onExecuteQuery: (String) -> Unit,
    onOpenUrl: (url: String, title: String) -> Unit,
    onDismissOverlays: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalBlankSlateGlass.current
    val focusManager = LocalFocusManager.current
    var isSearchFocused by remember { mutableStateOf(false) }

    val allShortcuts = remember(customShortcuts) {
        DefaultShortcuts.items + customShortcuts
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    focusManager.clearFocus()
                    onDismissOverlays()
                }
            )
            .imePadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Engine Wordmark in EB Garamond
            AnimatedContent(
                targetState = selectedEngine.displayName,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "engine_wordmark_transition"
            ) { engineName ->
                Text(
                    text = engineName,
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("engine_wordmark")
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Frosted Pill Search Box
            val pillBorderColor = if (isSearchFocused) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
            } else {
                glass.glassPillBorder
            }

            Surface(
                shape = CircleShape,
                color = glass.glassPillFill,
                border = BorderStroke(1.dp, pillBorderColor),
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quick-Switch Engine Button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClick = onToggleEngineMenu
                            )
                            .testTag("engine_switch_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(glass.glassControlFill)
                                .border(1.dp, glass.glassControlBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = selectedEngine.shortBadge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Search / URL Input
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(
                                    R.string.search_placeholder_format,
                                    selectedEngine.displayName
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search,
                                keyboardType = KeyboardType.Uri
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    onExecuteQuery(searchQuery)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isSearchFocused = it.isFocused }
                                .testTag("search_input")
                        )
                    }

                    // Google Lens Quick Launch
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClick = {
                                    onOpenUrl(
                                        DefaultShortcuts.LENS_URL,
                                        "Google Lens"
                                    )
                                }
                            )
                            .testTag("search_lens_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(glass.glassControlFill.copy(alpha = 0.7f))
                                .border(1.dp, glass.glassControlBorder.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            GoogleLensVectorIcon(size = 18.dp)
                        }
                    }

                    // Gemini Quick Launch
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClick = {
                                    onOpenUrl(
                                        DefaultShortcuts.GEMINI_URL,
                                        "Gemini"
                                    )
                                }
                            )
                            .testTag("search_gemini_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(glass.glassControlFill.copy(alpha = 0.7f))
                                .border(1.dp, glass.glassControlBorder.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            GeminiVectorIcon(size = 18.dp)
                        }
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    // Burnt-Orange Submit Arrow Button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClick = {
                                    focusManager.clearFocus()
                                    onExecuteQuery(searchQuery)
                                }
                            )
                            .testTag("search_submit_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(
                                    1.dp,
                                    glass.glassHighlight,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = stringResource(R.string.cd_submit_search),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Quick-Switch Engine Menu Dropdown
            AnimatedVisibility(
                visible = isEngineMenuOpen,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = glass.glassDropdownFill,
                        border = BorderStroke(1.dp, glass.glassPillBorder),
                        shadowElevation = 14.dp,
                        modifier = Modifier
                            .width(236.dp)
                            .testTag("engine_menu")
                    ) {
                        Column(modifier = Modifier.padding(6.dp)) {
                            SearchEngine.entries.forEach { engine ->
                                val isSelected = engine == selectedEngine
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) {
                                                glass.glassControlFill
                                            } else {
                                                MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                                            }
                                        )
                                        .clickable { onSelectEngine(engine) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                        .testTag("engine_option_${engine.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(glass.glassControlFill)
                                                .border(1.dp, glass.glassControlBorder, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = engine.shortBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = engine.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Search Suggestions Dropdown
            AnimatedVisibility(
                visible = !isEngineMenuOpen && suggestions.items.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = glass.glassDropdownFill,
                    border = BorderStroke(1.dp, glass.glassPillBorder),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("search_suggestions")
                ) {
                    Column {
                        suggestions.items.forEachIndexed { index, suggestion ->
                            if (index > 0) {
                                HorizontalDivider(
                                    color = glass.glassPillBorder.copy(alpha = 0.5f),
                                    thickness = 1.dp
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        focusManager.clearFocus()
                                        onSearchQueryChange(suggestion)
                                        onExecuteQuery(suggestion)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("suggestion_item_$index"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (suggestions.isDirectUrl) {
                                        Icons.Rounded.Public
                                    } else {
                                        Icons.Rounded.Search
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 4-Column Chrome-style Quick Link Shortcuts Grid
            val rows = allShortcuts.chunked(4)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { shortcut ->
                            ShortcutTile(
                                shortcut = shortcut,
                                onClick = { onOpenUrl(shortcut.url, shortcut.title) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(4 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ShortcutTile(
    shortcut: QuickShortcut,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalBlankSlateGlass.current

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("shortcut_${shortcut.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = glass.glassPillFill,
            border = BorderStroke(1.dp, glass.glassPillBorder),
            shadowElevation = 6.dp,
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                ShortcutBrandIcon(
                    iconType = shortcut.iconType,
                    fallbackTint = MaterialTheme.colorScheme.primary,
                    size = 24.dp
                )
            }
        }
        Text(
            text = shortcut.title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
