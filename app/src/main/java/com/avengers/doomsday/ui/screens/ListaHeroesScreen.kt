package com.avengers.doomsday.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.avengers.doomsday.ui.components.DialogoEliminarHeroe
import com.avengers.doomsday.ui.components.TarjetaHeroe
import com.avengers.doomsday.ui.theme.DoomEmeraldBright
import com.avengers.doomsday.ui.theme.LatveriaSurface
import com.avengers.doomsday.ui.theme.TextSecondary
import com.avengers.doomsday.viewmodel.DoomsdayViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaHeroesScreen(
    viewModel: DoomsdayViewModel,
    onAgregarHeroe: () -> Unit,
    onEditarHeroe: (Int) -> Unit
) {
    val heroes by viewModel.heroes.collectAsState()
    val heroeParaEliminar by viewModel.heroeParaEliminar.collectAsState()
    val mensajeSnackbar by viewModel.mensajeSnackbar.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(mensajeSnackbar) {
        mensajeSnackbar?.let { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
            viewModel.limpiarMensajeSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "AVENGERS: DOOMSDAY",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = DoomEmeraldBright
                        )
                        Text(
                            text = "Base Táctica de Reclutas (${heroes.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LatveriaSurface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAgregarHeroe,
                containerColor = DoomEmeraldBright,
                contentColor = Color(0xFF041D0E)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Registrar nuevo héroe"
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (heroes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = DoomEmeraldBright.copy(alpha = 0.6f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Sin reclutas registrados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Presiona el botón + para registrar al primer héroe o variante contra Doctor Doom.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = heroes,
                    key = { it.id }
                ) { heroe ->
                    TarjetaHeroe(
                        heroe = heroe,
                        onEditar = { onEditarHeroe(heroe.id) },
                        onEliminar = { viewModel.solicitarEliminacion(heroe) }
                    )
                }
            }
        }

        heroeParaEliminar?.let { heroe ->
            DialogoEliminarHeroe(
                heroe = heroe,
                onConfirmar = { viewModel.confirmarEliminacion() },
                onCancelar = { viewModel.cancelarEliminacion() }
            )
        }
    }
}