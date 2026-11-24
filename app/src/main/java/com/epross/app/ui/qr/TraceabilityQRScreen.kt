package com.epross.app.ui.qr

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

fun generateQRCode(content: String, size: Int = 512): Bitmap? {
    return runCatching {
        val encoder = BarcodeEncoder()
        encoder.encodeBitmap(content, BarcodeFormat.QR_CODE, size, size)
    }.getOrNull()
}

@Composable
fun TraceabilityQRScreen(parcelId: String, lotName: String) {
    val qrPayload = "https://epross.app/traceability/$parcelId"
    val qrBitmap = generateQRCode(qrPayload)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Certificación de Trazabilidad", style = MaterialTheme.typography.headlineMedium)
        Text("Lote: $lotName", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(32.dp))

        qrBitmap?.let { bitmap ->
            Card(elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Código QR de Trazabilidad",
                    modifier = Modifier
                        .size(260.dp)
                        .padding(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "Este código contiene el historial auditado de fertilización, riego y plaguicidas.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
