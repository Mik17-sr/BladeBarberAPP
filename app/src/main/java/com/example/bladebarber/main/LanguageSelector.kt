package com.example.bladebarber.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import com.example.bladebarber.core.locale.AppLanguage

@Composable
fun LanguageSelector() {
    val context = LocalContext.current
    val selectedLanguageTag = AppLanguage.currentLanguageTag(context)
    var expanded by remember { mutableStateOf(false) }

    com.example.bladebarber.features.shared.presentation.views.BladeTopBarAction(
        icon = Icons.Default.Language,
        contentDescription = stringResource(R.string.language_selector),
        onClick = { expanded = true }
    )
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        LanguageOption(
            label = stringResource(R.string.language_system_default),
            selected = AppLanguage.currentLanguageTag(context) == null,
            onSelect = {
                expanded = false
                AppLanguage.setLanguage(context, null)
            }
        )
        LanguageOption(
            label = stringResource(R.string.language_spanish),
            selected = selectedLanguageTag == "es",
            onSelect = {
                expanded = false
                AppLanguage.setLanguage(context, "es")
            }
        )
        LanguageOption(
            label = stringResource(R.string.language_english),
            selected = selectedLanguageTag == "en",
            onSelect = {
                expanded = false
                AppLanguage.setLanguage(context, "en")
            }
        )
        LanguageOption(
            label = stringResource(R.string.language_italian),
            selected = selectedLanguageTag == "it",
            onSelect = {
                expanded = false
                AppLanguage.setLanguage(context, "it")
            }
        )
        LanguageOption(
            label = stringResource(R.string.language_german),
            selected = selectedLanguageTag == "de",
            onSelect = {
                expanded = false
                AppLanguage.setLanguage(context, "de")
            }
        )
    }
}

@Composable
private fun LanguageOption(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(label) },
        onClick = onSelect,
        leadingIcon = if (selected) {
            { Icon(Icons.Default.Check, contentDescription = null, tint = com.example.bladebarber.core.theme.BladeGold) }
        } else {
            null
        }
    )
}
