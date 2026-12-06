package com.avengers.doomsday.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.avengers.doomsday.ui.components.AvatarHeroe
import com.avengers.doomsday.ui.components.CampoTactico
import com.avengers.doomsday.ui.theme.DoomEmeraldBright
import com.avengers.doomsday.ui.theme.LatveriaSurface
import com.avengers.doomsday.ui.theme.TextSecondary
import com.avengers.doomsday.viewmodel.DoomsdayViewModel
import java.io.File
import java.io.FileOutputStream

private fun guardarImagenEnAlmacenamientoLocal(context: Context, uri: Uri): String? {
    return try {
        val archivoDestino = File(context.filesDir, "heroe_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(archivoDestino).use { output ->
                input.copyTo(output)
            }
        }
        archivoDestino.absolutePath
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioHeroeScreen(
    heroeId: Int,
    viewModel: DoomsdayViewModel,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val formState by viewModel.formularioState.collectAsState()
    val estadosDisponibles = listOf("Activo", "En misión", "Herido")

    val selectorGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val rutaGuardada = guardarImagenEnAlmacenamientoLocal(context, uri)
            if (rutaGuardada != null) {
                viewModel.onImagenChange(rutaGuardada)
            }
        }
    }

    LaunchedEffect(heroeId) {
        if (heroeId == 0) {
            viewModel.prepararNuevoHeroe()
        } else {
            viewModel.cargarHeroeParaEditar(heroeId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (heroeId == 0) "Registrar Recluta" else "Editar Expediente",
                        fontWeight = FontWeight.Bold,
                        color = DoomEmeraldBright
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a la lista",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LatveriaSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AvatarHeroe(
                    nombreHeroe = formState.nombreHeroe,
                    imagenPath = formState.imagenPath,
                    size = 92.dp
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        selectorGaleria.launch("image/*")
                    },
                    border = BorderStroke(1.dp, DoomEmeraldBright),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = DoomEmeraldBright
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (formState.imagenPath.isBlank()) "Seleccionar foto del héroe" else "Cambiar foto",
                        color = DoomEmeraldBright,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "Completa los datos tácticos del héroe o variante:",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            CampoTactico(
                valor = formState.nombreHeroe,
                onValorChange = viewModel::onNombreChange,
                etiqueta = "Nombre de héroe (ej. Doctor Strange)",
                mensajeError = formState.errorNombre
            )

            CampoTactico(
                valor = formState.identidadReal,
                onValorChange = viewModel::onIdentidadChange,
                etiqueta = "Identidad real (ej. Stephen Strange)",
                mensajeError = formState.errorIdentidad
            )

            CampoTactico(
                valor = formState.universo,
                onValorChange = viewModel::onUniversoChange,
                etiqueta = "Universo de origen (ej. Tierra-616)",
                mensajeError = formState.errorUniverso
            )

            CampoTactico(
                valor = formState.habilidadPrincipal,
                onValorChange = viewModel::onHabilidadChange,
                etiqueta = "Habilidad principal (ej. Artes Místicas)",
                mensajeError = formState.errorHabilidad
            )

            CampoTactico(
                valor = formState.nivelPoder,
                onValorChange = viewModel::onNivelPoderChange,
                etiqueta = "Nivel de poder (1 - 100)",
                mensajeError = formState.errorNivelPoder,
                esNumerico = true
            )

            Text(
                text = "Estado operativo:",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                estadosDisponibles.forEach { opcion ->
                    FilterChip(
                        selected = formState.estado == opcion,
                        onClick = { viewModel.onEstadoChange(opcion) },
                        label = { Text(opcion) }
                    )
                }
            }

            formState.errorGeneral?.let { errorMsg ->
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.guardarHeroe(onGuardadoExitoso = onVolver) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DoomEmeraldBright,
                    contentColor = Color(0xFF041D0E)
                )
            ) {
                Text(
                    text = if (heroeId == 0) "REGISTRAR EN BASE TÁCTICA" else "GUARDAR CAMBIOS",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}