package com.nyx.ai.migration

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable fun PortableTransferCard(activeWork: Boolean) {
    val context = LocalContext.current
    val transfer = remember(context) { PortableTransfer(context) }
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<Pair<PortableArchive,String>?>(null) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try { val count = transfer.export(uri); message = "Exported $count conversations/archives. Destination durability was not verified." }
            catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { message = "Export failed; the selected document may contain partial data. Original app data is unchanged." }
            finally { busy = false }
        }
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try { preview = transfer.preview(uri) }
            catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { message = "Import rejected: invalid, oversized or unsupported portable archive. No records imported." }
            finally { busy = false }
        }
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Portable data · NYX → DroidCortex", style = MaterialTheme.typography.titleMedium)
            Text("Transfer conversations and read-only objective/settings summaries using a versioned archive. Credentials, permissions, executable state, private model paths and workspace files are excluded. Use Workbench Save as for approved artifacts and reimport GGUF weights separately.")
            Text("Exports contain private conversation text and are not encrypted. Save only to storage you trust. Legacy NYX must already provide a compatible export; DroidCortex cannot read its private data.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { export.launch("DroidCortex-data-v1.json") }, enabled = !busy && !activeWork) { Text("Export data") }
                OutlinedButton(onClick = { open.launch(arrayOf("application/json","text/plain")) }, enabled = !busy && !activeWork) { Text("Import archive") }
            }
            if (message.isNotEmpty()) Text(message)
        }
    }
    val selected = preview
    if (selected != null) AlertDialog(onDismissRequest = { preview = null }, title = { Text("Review portable import") },
        text = { Text("${selected.first.conversations.size} conversations/archives from ${selected.first.source}. Existing records stay intact. No tools, grants, providers or objectives will be activated. Imported content remains untrusted.") },
        confirmButton = { TextButton(enabled = !busy && !activeWork, onClick = {
            scope.launch {
                busy = true
                try { transfer.importApproved(selected.first, selected.second); message = "Import complete. Existing records preserved; imported history can be reviewed in Chat."; preview = null }
                catch (cancel: CancellationException) { throw cancel }
                catch (_: Exception) { message = "Import failed; database transaction rolled back."; preview = null }
                finally { busy = false }
            }
        }) { Text("Import reviewed data") } },
        dismissButton = { TextButton(onClick = { preview = null }) { Text("Cancel") } })
}
