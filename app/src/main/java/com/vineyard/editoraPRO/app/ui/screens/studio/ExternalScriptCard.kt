package com.vineyard.editoraPRO.app.ui.screens.studio

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vineyard.editoraPRO.app.ui.components.EditoraCard
import com.vineyard.editoraPRO.app.ui.components.EditoraTextField
import com.vineyard.editoraPRO.app.ui.components.PillTone
import com.vineyard.editoraPRO.app.ui.components.StatusPill
import com.vineyard.editoraPRO.app.ui.theme.EditoraAccentCyan
import com.vineyard.editoraPRO.app.ui.theme.EditoraBorder
import com.vineyard.editoraPRO.app.ui.theme.EditoraSurface
import com.vineyard.editoraPRO.app.ui.theme.EditoraSurface2
import com.vineyard.editoraPRO.app.ui.theme.EditoraTextMuted
import com.vineyard.editoraPRO.app.ui.theme.EditoraTextPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExternalScriptCard(
    scriptText: String,
    isBusy: Boolean,
    hasRefAudio: Boolean,
    refName: String,
    hasTrackingData: Boolean = false,
    trackingSummaryText: String = "",
    isQrGenerationEnabled: Boolean = true,
    onToggleQrGenerationEnabled: () -> Unit = {},
    onOpenQrGallery: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    onImportQrFromImage: (Uri) -> Unit = {},
    onBuildPromptPack: () -> String,
    onScriptChanged: (String) -> Unit,
    onRunOffline: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val pickScriptLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val loaded = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                }.getOrElse { "" }
                withContext(Dispatchers.Main) {
                    if (loaded.isNotBlank()) {
                        onScriptChanged(loaded)
                        onShowToast("Script loaded (${loaded.length} chars). Tap Run Offline!")
                    } else {
                        onShowToast("Selected file was empty or unreadable.")
                    }
                }
            }
        }
    }

    val pickQrImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            onImportQrFromImage(uri)
        }
    }

    EditoraCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "No-API Mode (AI Studio Web)",
                color = EditoraTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            StatusPill(
                text = if (hasRefAudio) "Ref Audio: On" else "Ref Audio: Off",
                tone = if (hasRefAudio) PillTone.READY else PillTone.NEUTRAL
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = EditoraSurface2,
            border = BorderStroke(1.dp, EditoraBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "1. Copy Prompt Pack (includes app runtime SDK, dynamic MediaPipe/EdgeSAM rules & aligned clip names).\n" +
                        "2. Generate script in Google AI Studio Web with your video/media.\n" +
                        "3. Upload Ref Video in Step 1 ONLY if you want its audio; otherwise skip Step 1, paste/upload script below & Run Offline.",
                    color = EditoraTextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
                if (hasRefAudio && refName.isNotBlank()) {
                    Text(
                        text = "Active Ref Audio Source: $refName",
                        color = EditoraAccentCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (trackingSummaryText.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = trackingSummaryText,
                            color = if (hasTrackingData) EditoraAccentCyan else EditoraTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(
                            text = if (hasTrackingData) "Tracking: Included" else "Tracking: Excluded",
                            tone = if (hasTrackingData) PillTone.READY else PillTone.NEUTRAL
                        )
                    }
                }
            }
        }

        // ---- TOP ROW: 3 Compact Icon Actions (Copy Prompt | QR Gallery Hub & Toggle | Upload File) ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Copy Prompt Pack Icon Button
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .testTag("copy_external_prompt_button"),
                shape = RoundedCornerShape(10.dp),
                color = EditoraSurface,
                border = BorderStroke(1.dp, EditoraBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {
                                val pack = onBuildPromptPack()
                                if (pack.isNotBlank()) {
                                    clipboard.setText(AnnotatedString(pack))
                                    onShowToast(
                                        if (hasTrackingData) {
                                            "Prompt Pack + Tracking Data copied! Paste into AI Studio Web."
                                        } else {
                                            "Prompt Pack copied! Paste into AI Studio Web."
                                        }
                                    )
                                }
                            }
                        )
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy Prompt Pack",
                        tint = EditoraAccentCyan,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Copy Prompt",
                        color = EditoraTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // 2. Middle QR Gallery Hub & Long-Press Toggle Button
            Surface(
                modifier = Modifier
                    .weight(1.1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .testTag("qr_gallery_hub_button"),
                shape = RoundedCornerShape(10.dp),
                color = if (isQrGenerationEnabled) EditoraAccentCyan.copy(alpha = 0.12f) else EditoraSurface,
                border = BorderStroke(
                    1.dp,
                    if (isQrGenerationEnabled) EditoraAccentCyan.copy(alpha = 0.45f) else EditoraBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = onOpenQrGallery,
                            onLongClick = onToggleQrGenerationEnabled
                        )
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.QrCode2,
                        contentDescription = "QR Code Gallery (Hold to toggle)",
                        tint = if (isQrGenerationEnabled) EditoraAccentCyan else EditoraTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isQrGenerationEnabled) "QR Hub (ON)" else "QR Hub (OFF)",
                        color = if (isQrGenerationEnabled) EditoraAccentCyan else EditoraTextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // 3. Upload .txt / .js Script Button
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .testTag("upload_external_script_button"),
                shape = RoundedCornerShape(10.dp),
                color = EditoraSurface,
                border = BorderStroke(1.dp, EditoraBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {
                                pickScriptLauncher.launch(arrayOf("text/*", "application/javascript", "*/*"))
                            }
                        )
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.UploadFile,
                        contentDescription = "Upload Script File",
                        tint = EditoraAccentCyan,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Upload .js",
                        color = EditoraTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        EditoraTextField(
            value = scriptText,
            onValueChange = onScriptChanged,
            placeholder = "Paste script from Google AI Studio Web here (supports ===JSON_RESULT=== + ===CODE_RESULT=== or raw JS)...",
            singleLine = false,
            minLines = 3,
            maxLines = 6,
            testTag = "external_script_input"
        )

        // ---- BOTTOM ROW: 3 Compact Actions (Run Offline | Scan QR | Upload QR Image) + Clear ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val canRun = !isBusy && scriptText.isNotBlank()

            // 1. Run Script Offline (Compact Action)
            Surface(
                modifier = Modifier
                    .weight(1.3f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .testTag("run_external_script_button"),
                shape = RoundedCornerShape(10.dp),
                color = if (canRun) EditoraAccentCyan.copy(alpha = 0.18f) else EditoraSurface,
                border = BorderStroke(
                    1.dp,
                    if (canRun) EditoraAccentCyan else EditoraBorder.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            enabled = canRun,
                            onClick = onRunOffline
                        )
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = "Run Script Offline",
                        tint = if (canRun) EditoraAccentCyan else EditoraTextMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Run Offline",
                        color = if (canRun) EditoraTextPrimary else EditoraTextMuted.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            // 2. Scan QR Code Icon Action
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .testTag("scan_qr_button"),
                shape = RoundedCornerShape(10.dp),
                color = EditoraSurface,
                border = BorderStroke(1.dp, EditoraBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(onClick = onOpenQrScanner)
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.QrCodeScanner,
                        contentDescription = "Scan QR Code",
                        tint = EditoraAccentCyan,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Scan",
                        color = EditoraTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // 3. Upload QR Code Image Action
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .testTag("upload_qr_image_button"),
                shape = RoundedCornerShape(10.dp),
                color = EditoraSurface,
                border = BorderStroke(1.dp, EditoraBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = { pickQrImageLauncher.launch("image/*") }
                        )
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = "Import QR Image from Gallery",
                        tint = EditoraAccentCyan,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Image",
                        color = EditoraTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // 4. Clear Button (Only visible when scriptText is not blank)
            if (scriptText.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("clear_external_script_button"),
                    shape = RoundedCornerShape(10.dp),
                    color = EditoraSurface2,
                    border = BorderStroke(1.dp, EditoraBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .combinedClickable(onClick = { onScriptChanged("") })
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear Script",
                            tint = EditoraTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}