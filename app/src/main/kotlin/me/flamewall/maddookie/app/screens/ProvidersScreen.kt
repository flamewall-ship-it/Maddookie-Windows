package me.flamewall.maddookie.app.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.ExtensionOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragData
import androidx.compose.ui.draganddrop.awtTransferable
import androidx.compose.ui.draganddrop.dragData
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import me.flamewall.maddookie.app.data.AppSettings
import me.flamewall.maddookie.app.data.ProviderInfo
import me.flamewall.maddookie.app.data.ImportedProviderStatus
import me.flamewall.maddookie.app.data.ProviderCatalog
import me.flamewall.maddookie.app.ui.MaddookieColors
import me.flamewall.maddookie.app.ui.PageScrollbar
import me.flamewall.maddookie.app.ui.UiText
import me.flamewall.maddookie.app.ui.uiText
import java.awt.datatransfer.DataFlavor
import java.io.File

/**
 * The video providers the viewer imported.
 *
 * Maddookie ships with bundled WebAssembly providers, and more can be dropped in from disk.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun ProvidersScreen(
    catalog: ProviderCatalog,
    settings: AppSettings,
    onSettingsChange: ((AppSettings) -> AppSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    var bundled by remember { mutableStateOf<List<ProviderInfo>>(emptyList()) }
    var imported by remember { mutableStateOf<List<ImportedProviderStatus>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun refresh(importFailures: List<String> = emptyList()) {
        scope.launch {
            loading = true
            error = null
            try {
                bundled = catalog.bundled()
                imported = catalog.importedWithStatus()
                error = importFailures.takeIf { it.isNotEmpty() }?.joinToString("\n")
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                error = (importFailures + (failure.message ?: "Couldn't read the providers.")).joinToString("\n")
            } finally {
                loading = false
            }
        }
    }

    val dropTarget = remember {
        object : DragAndDropTarget {
            override fun onDrop(event: DragAndDropEvent): Boolean {
                val files = try {
                    (event.dragData() as? DragData.FilesList)?.readFiles()?.map { java.io.File(it) }
                } catch (e: Exception) {
                    null
                } ?: run {
                    val transferable = event.awtTransferable
                    if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                        (transferable.getTransferData(DataFlavor.javaFileListFlavor) as? List<*>)?.filterIsInstance<File>()
                    } else {
                        emptyList()
                    }
                }
                if (files.isNullOrEmpty()) return false
                scope.launch {
                    refresh(importProviderFiles(files, catalog))
                }
                return true
            }
        }
    }

    LaunchedEffect(Unit) {
        refresh()
    }

    val scrollState = rememberScrollState()
    Box(modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .dragAndDropTarget(shouldStartDragAndDrop = { true }, target = dropTarget)
            .verticalScroll(scrollState)
            .padding(horizontal = 32.dp, vertical = 30.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Extension,
                contentDescription = null,
                tint = MaddookieColors.Foreground,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.width(13.dp))
            Column {
                Text(uiText(UiText.PROVIDERS), color = MaddookieColors.Foreground, fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold)
                Text(
                    uiText(UiText.PROVIDER_SCREEN_DESCRIPTION),
                    color = MaddookieColors.MutedForeground,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }

        if (loading) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(color = MaddookieColors.Foreground, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(uiText(UiText.PROVIDER_LOADING), color = MaddookieColors.MutedForeground, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }

        error?.let { message ->
            Text(message, color = MaddookieColors.Destructive, fontSize = 13.sp, lineHeight = 18.sp)
        }

        if (!loading) {
            if (bundled.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Bundled", color = MaddookieColors.Foreground, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Built-in catalog integration and bundled WebAssembly modules. Availability depends on initialization and the source.",
                        color = MaddookieColors.MutedForeground,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    bundled.forEach { info ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaddookieColors.Card)
                                .border(1.dp, MaddookieColors.Border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(info.name, color = MaddookieColors.Foreground, fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium)
                                Text(info.source, color = MaddookieColors.MutedForeground, fontSize = 12.sp, lineHeight = 16.sp)
                            }
                        }
                    }
                }
            }

            if (imported.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(top = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        Icons.Rounded.ExtensionOff,
                        contentDescription = null,
                        tint = MaddookieColors.MutedForeground,
                        modifier = Modifier.size(52.dp),
                    )
                    Text(uiText(UiText.PROVIDER_EMPTY), color = MaddookieColors.Foreground, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        uiText(UiText.PROVIDER_EMPTY_DETAIL),
                        color = MaddookieColors.MutedForeground,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.widthIn(max = 460.dp),
                    )
                    Button(
                        onClick = {
                            val selected = chooseProviderFiles()
                            if (selected.isNotEmpty()) {
                                scope.launch { refresh(importProviderFiles(selected, catalog)) }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaddookieColors.Primary,
                            contentColor = MaddookieColors.PrimaryForeground,
                        ),
                    ) {
                        Text(uiText(UiText.PROVIDER_IMPORT), fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(onClick = { refresh() }) {
                        Text(uiText(UiText.REFRESH), fontSize = 14.sp, lineHeight = 18.sp)
                    }
                }
            } else {
                ProviderBrowser(imported, settings.providerGridDensity, { density -> onSettingsChange { it.copy(providerGridDensity = density) } }) { status ->
                    scope.launch {
                        try {
                            catalog.remove(status.module)
                            refresh()
                        } catch (cancelled: kotlinx.coroutines.CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            error = failure.message ?: "Couldn't remove the provider."
                        }
                    }
                }
                Text(
                    uiText(UiText.PROVIDER_LIMITS),
                    color = MaddookieColors.MutedForeground, fontSize = 12.sp, lineHeight = 17.sp,
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val selected = chooseProviderFiles()
                            if (selected.isNotEmpty()) {
                                scope.launch { refresh(importProviderFiles(selected, catalog)) }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaddookieColors.Primary,
                            contentColor = MaddookieColors.PrimaryForeground,
                        ),
                    ) {
                        Text(uiText(UiText.PROVIDER_IMPORT), fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(onClick = { refresh() }) {
                        Text(uiText(UiText.REFRESH), fontSize = 14.sp, lineHeight = 18.sp)
                    }
                }

                Text(
                    uiText(UiText.PROVIDER_SANDBOX),
                    color = MaddookieColors.MutedForeground,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }
    }
    PageScrollbar(scrollState, Modifier.align(Alignment.CenterEnd))
    }
}