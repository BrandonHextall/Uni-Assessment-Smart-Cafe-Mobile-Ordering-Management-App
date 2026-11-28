package com.example.scoa.view

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.height
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.example.scoa.model.network.AddressSearchResult
import com.example.scoa.model.network.GeoapifyAddressApi
import kotlinx.coroutines.delay

// MUST match API key enttry in AndroidManifest.xml
private const val GEOAPIFY_KEY = "com.example.scoa.GEOAPIFY_API_KEY"

// Calling screen owns address text. Reports changes through onValueChange
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DeliveryAddressField(
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors()
) {
    // Read API key once per context so typing doesn't repeat manifest lookup
    val context = LocalContext.current
    val apiKey = remember(context) { geoapifyKey(context) }
    val uriHandler = LocalUriHandler.current
    var showSuggestions by remember { mutableStateOf(false) }

    // Trim search query while keeping text shown in the field as entered
    val query = value.trim()

    // Open dropdown after the user types at least 4 characters and a key is set
    val expanded = showSuggestions && apiKey.isNotEmpty() && query.length >= 4

    // Clear old suggestions when the query, dropdown, or key changes
    // Null result means the search is still pending while dropdown is open
    var result by remember(query, expanded, apiKey) {
        mutableStateOf<AddressSearchResult?>(null)
    }

    LaunchedEffect(query, expanded, apiKey) {
        if (expanded) {
            // Wait for a pause in typing. Any user input restarts the delay
            delay(450)
            result = GeoapifyAddressApi.search(query, apiKey)
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        // typing opens the menu
        onExpandedChange = { if (!it) showSuggestions = false }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                showSuggestions = true
                onValueChange(it)
            },
            label = label,
            modifier = modifier
                // Close dropdown when user moves to another field
                .onFocusChanged { if (!it.hasFocus) showSuggestions = false }
                // Anchor menu to the field so the user can continue typing
                .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = apiKey.isNotEmpty()),
            singleLine = singleLine,
            colors = colors,
            supportingText = if (apiKey.isNotEmpty()) {
                { Text("Address suggestions use Geoapify.",color = MaterialTheme.colorScheme.onPrimary) }
            } else {
                null
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { showSuggestions = false }
        ) {
            val matches = result as? AddressSearchResult.Matches

            // Show status message while searching or when there are no suggestions
            val message = when (result) {
                null -> "Searching…"
                AddressSearchResult.Unavailable -> "Search unavailable. You can keep typing."
                AddressSearchResult.RateLimited -> "Search is busy. You can keep typing."
                is AddressSearchResult.Matches ->
                    if (matches?.addresses.isNullOrEmpty()) "No matching addresses." else null
            }

            // Status text is displayed as a disabled row so it can't be selected
            if (message != null) {
                DropdownMenuItem(text = { Text(message) }, onClick = {}, enabled = false)
            }

            for (address in matches?.addresses.orEmpty()) {
                DropdownMenuItem(
                    text = { Text(address) },
                    onClick = {
                        showSuggestions = false
                        onValueChange(address)
                    }
                )
            }

            // Link to Geoapify and OpenStreetMap to credit address data
            DropdownMenuItem(
                text = { Text("Powered by Geoapify", style = MaterialTheme.typography.bodySmall) },
                onClick = { uriHandler.openUri("https://www.geoapify.com/") },
                modifier = Modifier.height(20.dp)
            )
            DropdownMenuItem(
                text = { Text("© OpenStreetMap contributors", style = MaterialTheme.typography.bodySmall) },
                onClick = { uriHandler.openUri("https://www.openstreetmap.org/copyright") },
                modifier = Modifier.height(20.dp)
            )

            // Show additional source credits returned with suggestion
            for (source in matches?.attributions.orEmpty()) {
                if (source != "© OpenStreetMap contributors") {
                    DropdownMenuItem(text = { Text(source) }, onClick = {}, enabled = false)
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun geoapifyKey(context: Context): String =
    context.packageManager
        .getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
        .metaData?.getString(GEOAPIFY_KEY).orEmpty().trim()