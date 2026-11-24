package com.epross.app.ui.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun ParcelMapScreen(onParcelSelected: (String) -> Unit) {
    val center = LatLng(20.37, -103.82)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(center, 14f)
    }

    val parcelPolygon = listOf(
        LatLng(20.375, -103.825),
        LatLng(20.378, -103.820),
        LatLng(20.372, -103.818),
        LatLng(20.370, -103.823)
    )

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {
        Polygon(
            points = parcelPolygon,
            fillColor = Color(0x3300FF00),
            strokeColor = Color(0xFF00AA00),
            strokeWidth = 6f,
            clickable = true,
            onClick = { onParcelSelected("Lote Norte - Maíz") }
        )

        Marker(
            state = MarkerState(position = LatLng(20.374, -103.821)),
            title = "Lote Norte",
            snippet = "Reporte activo: Riego programado"
        )
    }
}
