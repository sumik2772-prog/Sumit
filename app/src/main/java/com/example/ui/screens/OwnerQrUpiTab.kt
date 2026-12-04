package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.RestaurantProfile
import com.example.data.model.TableQrEntity
import com.example.ui.components.ErrorBanner
import com.example.ui.theme.HerbGreen
import com.example.ui.theme.HerbGreenContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.UpiCobalt
import com.example.ui.theme.UpiCobaltContainer
import com.example.util.QrCodeGenerator
import com.example.util.QrPrintShareHelper
import com.example.util.UpiHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val WhatsAppGreen = Color(0xFF16A34A)
private val PresetTables = listOf("Table 1", "Table 2", "Table 3", "Table 4", "Table 5", "Table 6")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerQrUpiTab(
    profile: RestaurantProfile,
    savedTableQrs: List<TableQrEntity>,
    onSaveUpiId: (String) -> Unit,
    onAddTableQr: (String) -> String?,
    onPreviewTableMenu: (tableLabel: String) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var upiInput by rememberSaveable(profile.upiId) { mutableStateOf(profile.upiId) }
    var customTableInput by rememberSaveable { mutableStateOf("") }
    var addQrError by remember { mutableStateOf<String?>(null) }
    var busyTableAction by remember { mutableStateOf<String?>(null) }

    val savedNamesLower = remember(savedTableQrs) {
        savedTableQrs.map { it.tableName.lowercase() }.toSet()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Restaurant UPI ID Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. रेस्टोरेंट UPI ID",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "कस्टमर का ऑर्डर पेमेंट सीधे इसी UPI ID पर आएगा।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = upiInput,
                            onValueChange = { upiInput = it },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qr_upi_id_input")
                        )
                        Button(
                            onClick = { onSaveUpiId(upiInput) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("qr_upi_save_button")
                        ) {
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. Table QR Options & Add QR Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "2. कस्टम टेबल QR कोड बनाएं (Add QR)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Table 1, 2, 3, 4, 5, 6 चुनें या नया टेबल जोड़ें — एक बार बनने के बाद QR यहीं स्थायी रूप से सेव रहेगा।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PresetTables.forEach { tableName ->
                            val isSaved = savedNamesLower.contains(tableName.lowercase())
                            val tagKey = tableName.lowercase().replace(" ", "_")
                            if (isSaved) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = HerbGreenContainer,
                                    border = BorderStroke(1.dp, HerbGreen.copy(alpha = 0.35f)),
                                    onClick = {
                                        onShowToast("$tableName का QR कोड नीचे सेव है — आप इसे अलग से प्रिंट या शेयर कर सकते हैं।")
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("preset_qr_saved_$tagKey")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "$tableName Saved",
                                            tint = HerbGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tableName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = HerbGreen
                                        )
                                    }
                                }
                            } else {
                                FilledTonalButton(
                                    onClick = {
                                        addQrError = onAddTableQr(tableName)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("add_qr_$tagKey")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add QR for $tableName",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Add QR • $tableName",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ErrorBanner(message = addQrError)
                    if (addQrError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customTableInput,
                            onValueChange = {
                                customTableInput = it
                                addQrError = null
                            },
                            placeholder = { Text("जैसे: Table 7 या Family Cabin") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qr_table_label_input")
                        )
                        Button(
                            onClick = {
                                val err = onAddTableQr(customTableInput)
                                addQrError = err
                                if (err == null) {
                                    customTableInput = ""
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("qr_add_custom_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add QR", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. Permanent Saved Table QR Codes Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "स्थायी टेबल QR कार्ड्स (${savedTableQrs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = UpiCobaltContainer
                ) {
                    Text(
                        text = "Permanent Saved",
                        style = MaterialTheme.typography.labelSmall,
                        color = UpiCobalt,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Individual Persistent QR Cards (Table 1, Table 2, Table 3, Table 4, etc.)
        items(
            items = savedTableQrs,
            key = { it.tableName },
            contentType = { "table_qr_card" }
        ) { tableQr ->
            val isBusy = busyTableAction == tableQr.tableName
            SavedTableQrCard(
                tableQr = tableQr,
                restaurantName = profile.name,
                isBusy = isBusy,
                onPrintQr = { bmp ->
                    if (busyTableAction == null) {
                        busyTableAction = tableQr.tableName
                        coroutineScope.launch {
                            try {
                                val started = QrPrintShareHelper.printTableQrCode(
                                    context = context,
                                    restaurantName = profile.name,
                                    tableName = tableQr.tableName,
                                    qrBitmap = bmp
                                )
                                if (!started) {
                                    onShowToast("प्रिंटर सेवा उपलब्ध नहीं हो सकी।")
                                }
                            } finally {
                                busyTableAction = null
                            }
                        }
                    }
                },
                onShareWhatsapp = { bmp ->
                    if (busyTableAction == null) {
                        busyTableAction = tableQr.tableName
                        coroutineScope.launch {
                            try {
                                val ok = QrPrintShareHelper.shareTableQrImage(
                                    context = context,
                                    restaurantName = profile.name,
                                    tableName = tableQr.tableName,
                                    tableLink = tableQr.tableLink,
                                    qrBitmap = bmp,
                                    whatsappOnly = true
                                )
                                if (!ok) {
                                    UpiHelper.shareTableLink(context, tableQr.tableName, tableQr.tableLink)
                                }
                            } finally {
                                busyTableAction = null
                            }
                        }
                    }
                },
                onShareAnywhere = { bmp ->
                    if (busyTableAction == null) {
                        busyTableAction = tableQr.tableName
                        coroutineScope.launch {
                            try {
                                val ok = QrPrintShareHelper.shareTableQrImage(
                                    context = context,
                                    restaurantName = profile.name,
                                    tableName = tableQr.tableName,
                                    tableLink = tableQr.tableLink,
                                    qrBitmap = bmp,
                                    whatsappOnly = false
                                )
                                if (!ok) {
                                    UpiHelper.shareTableLink(context, tableQr.tableName, tableQr.tableLink)
                                }
                            } finally {
                                busyTableAction = null
                            }
                        }
                    }
                },
                onCopyLink = {
                    UpiHelper.copyToClipboard(context, "${tableQr.tableName} Link", tableQr.tableLink)
                    onShowToast("${tableQr.tableName} का लिंक कॉपी हो गया!")
                },
                onPreviewMenu = { onPreviewTableMenu(tableQr.tableName) }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun SavedTableQrCard(
    tableQr: TableQrEntity,
    restaurantName: String,
    isBusy: Boolean,
    onPrintQr: (Bitmap) -> Unit,
    onShareWhatsapp: (Bitmap) -> Unit,
    onShareAnywhere: (Bitmap) -> Unit,
    onCopyLink: () -> Unit,
    onPreviewMenu: () -> Unit
) {
    val tagKey = remember(tableQr.tableName) {
        tableQr.tableName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
    }
    var qrBitmap by remember(tableQr.tableLink) {
        mutableStateOf(QrCodeGenerator.getCachedQrBitmap(tableQr.tableLink, sizePx = 560))
    }
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(tableQr.tableLink) {
        if (qrBitmap == null) {
            qrBitmap = QrCodeGenerator.generateQrBitmap(tableQr.tableLink, sizePx = 560)
        }
    }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_qr_card_$tagKey"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tableQr.tableName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = tableQr.tableLink,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = HerbGreenContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = HerbGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Saved",
                            style = MaterialTheme.typography.labelSmall,
                            color = HerbGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Distinct Printable QR Box
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(184.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = qrBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "QR code for ${tableQr.tableName}",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = "Generating QR",
                                modifier = Modifier.size(64.dp),
                                tint = Color.Black
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$restaurantName • ${tableQr.tableName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Scan to Order",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Print + WhatsApp Share Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { qrBitmap?.let(onPrintQr) },
                    enabled = qrBitmap != null && !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("qr_print_$tagKey")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Print,
                        contentDescription = "Print ${tableQr.tableName} QR",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Print", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { qrBitmap?.let(onShareWhatsapp) },
                    enabled = qrBitmap != null && !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("qr_whatsapp_$tagKey")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Share ${tableQr.tableName} QR on WhatsApp",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Share Anywhere + Copy Link Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { qrBitmap?.let(onShareAnywhere) },
                    enabled = qrBitmap != null && !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("qr_share_$tagKey")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share QR")
                }

                OutlinedButton(
                    onClick = {
                        copied = true
                        onCopyLink()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("qr_copy_$tagKey")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = if (copied) HerbGreen else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (copied) "Copied!" else "Copy Link")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            FilledTonalButton(
                onClick = onPreviewMenu,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("qr_preview_$tagKey")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Preview Menu (${tableQr.tableName})",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
