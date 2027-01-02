/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui.whatsnew

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dynamicisland.R

/**
 * "What's new" dialog: shown once after the app updates (the stored version code is
 * older than the running one) and reopenable from the Help screen.
 */
@Composable
fun WhatsNewDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.whatsnew_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = { WhatsNewContent(items = items) },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.padding(4.dp)) {
                Text(stringResource(R.string.whatsnew_ok))
            }
        }
    )
}

/**
 * v1.0.23: the changelog body is a normal composable so it also renders in the
 * Robolectric visual tour (an AlertDialog lives in a separate window that the
 * harness cannot capture — the reason the old `18_whatsnew_fa` shot was blank).
 */
@Composable
fun WhatsNewContent(items: Array<String> = stringArrayResource(R.array.whats_new_items)) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            Text(
                // Visible bullet keeps the changelog structured in both LTR and RTL;
                // the array itself carries the translation.
                text = "• $item",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
