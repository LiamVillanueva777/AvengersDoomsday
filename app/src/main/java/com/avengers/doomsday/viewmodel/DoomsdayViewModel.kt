package com.avengers.doomsday.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.avengers.doomsday.data.HeroeEntity
import com.avengers.doomsday.data.HeroeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormularioUiState(
    val id: Int = 0,
    val nombreHeroe: String = "",
    val identidadReal: String = "",
    val universo: String = "Tierra-616",
    val habilidadPrincipal: String = "",
    val nivelPoder: String = "",
    val estado: String = "Activo",
    val imagenPath: String = "",
    val errorNombre: String? = null,
    val errorIdentidad: String? = null,
    val errorUniverso: String? = null,
    val errorHabilidad: String? = null,
    val errorNivelPoder: String? = null,
    val errorGeneral: String? = null
)

class DoomsdayViewModel(private val repository: HeroeRepository) : ViewModel() {

    val heroes: StateFlow<List<HeroeEntity>> = repository.todosLosHeroes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _formularioState = MutableStateFlow(FormularioUiState())
    val formularioState: StateFlow<FormularioUiState> = _formularioState.asStateFlow()

    private val _heroeParaEliminar = MutableStateFlow<HeroeEntity?>(null)
    val heroeParaEliminar: StateFlow<HeroeEntity?> = _heroeParaEliminar.asStateFlow()

    private val _mensajeSnackbar = MutableStateFlow<String?>(null)
    val mensajeSnackbar: StateFlow<String?> = _mensajeSnackbar.asStateFlow()

    fun limpiarMensajeSnackbar() {
        _mensajeSnackbar.value = null
    }

    fun prepararNuevoHeroe() {
        _formularioState.value = FormularioUiState()
    }

    fun cargarHeroeParaEditar(id: Int) {
        viewModelScope.launch {
            try {
                val heroe = repository.obtenerPorId(id)
                if (heroe != null) {
                    _formularioState.value = FormularioUiState(
                        id = heroe.id,
                        nombreHeroe = heroe.nombreHeroe,
                        identidadReal = heroe.identidadReal,
                        universo = heroe.universo,
                        habilidadPrincipal = heroe.habilidadPrincipal,
                        nivelPoder = heroe.nivelPoder.toString(),
                        estado = heroe.estado,
                        imagenPath = heroe.imagenPath
                    )
                } else {
                    _mensajeSnackbar.value = "No se encontró el registro solicitado"
                }
            } catch (e: Exception) {
                _mensajeSnackbar.value = "Error al cargar el héroe: ${e.localizedMessage}"
            }
        }
    }

    fun onNombreChange(valor: String) {
        _formularioState.update { it.copy(nombreHeroe = valor, errorNombre = null, errorGeneral = null) }
    }

    fun onIdentidadChange(valor: String) {
        _formularioState.update { it.copy(identidadReal = valor, errorIdentidad = null, errorGeneral = null) }
    }

    fun onUniversoChange(valor: String) {
        _formularioState.update { it.copy(universo = valor, errorUniverso = null, errorGeneral = null) }
    }

    fun onHabilidadChange(valor: String) {
        _formularioState.update { it.copy(habilidadPrincipal = valor, errorHabilidad = null, errorGeneral = null) }
    }

    fun onNivelPoderChange(valor: String) {
        _formularioState.update { it.copy(nivelPoder = valor, errorNivelPoder = null, errorGeneral = null) }
    }

    fun onEstadoChange(valor: String) {
        _formularioState.update { it.copy(estado = valor, errorGeneral = null) }
    }

    fun onImagenChange(rutaLocal: String) {
        _formularioState.update { it.copy(imagenPath = rutaLocal, errorGeneral = null) }
    }

    fun guardarHeroe(onGuardadoExitoso: () -> Unit) {
        val actual = _formularioState.value
        val nombreLimpio = actual.nombreHeroe.trim()
        val identidadLimpia = actual.identidadReal.trim()
        val universoLimpio = actual.universo.trim()
        val habilidadLimpia = actual.habilidadPrincipal.trim()
        val poderTexto = actual.nivelPoder.trim()
        val poderNumero = poderTexto.toIntOrNull()

        val errNombre = if (nombreLimpio.isBlank()) "El nombre de héroe es obligatorio" else null
        val errIdentidad = if (identidadLimpia.isBlank()) "La identidad real es obligatoria" else null
        val errUniverso = if (universoLimpio.isBlank()) "El universo es obligatorio (ej. Tierra-616)" else null
        val errHabilidad = if (habilidadLimpia.isBlank()) "La habilidad principal es obligatoria" else null
        val errPoder = when {
            poderTexto.isBlank() -> "El nivel de poder es obligatorio"
            poderNumero == null || poderNumero !in 1..100 -> "Debe ser un número entero entre 1 y 100"
            else -> null
        }

        if (errNombre != null || errIdentidad != null || errUniverso != null || errHabilidad != null || errPoder != null) {
            _formularioState.update {
                it.copy(
                    errorNombre = errNombre,
                    errorIdentidad = errIdentidad,
                    errorUniverso = errUniverso,
                    errorHabilidad = errHabilidad,
                    errorNivelPoder = errPoder,
                    errorGeneral = "Corrige los campos marcados antes de guardar"
                )
            }
            return
        }

        viewModelScope.launch {
            try {
                val heroe = HeroeEntity(
                    id = actual.id,
                    nombreHeroe = nombreLimpio,
                    identidadReal = identidadLimpia,
                    universo = universoLimpio,
                    habilidadPrincipal = habilidadLimpia,
                    nivelPoder = poderNumero!!,
                    estado = actual.estado,
                    imagenPath = actual.imagenPath
                )
                if (actual.id == 0) {
                    repository.insertar(heroe)
                    _mensajeSnackbar.value = "Recluta ${heroe.nombreHeroe} registrado con éxito"
                } else {
                    repository.actualizar(heroe)
                    _mensajeSnackbar.value = "Expediente de ${heroe.nombreHeroe} actualizado"
                }
                onGuardadoExitoso()
            } catch (e: Exception) {
                _formularioState.update {
                    it.copy(errorGeneral = "Error al guardar en la base local: ${e.localizedMessage}")
                }
            }
        }
    }

    fun solicitarEliminacion(heroe: HeroeEntity) {
        _heroeParaEliminar.value = heroe
    }

    fun cancelarEliminacion() {
        _heroeParaEliminar.value = null
        _mensajeSnackbar.value = "Eliminación cancelada"
    }

    fun confirmarEliminacion() {
        val heroe = _heroeParaEliminar.value ?: return
        viewModelScope.launch {
            try {
                repository.eliminar(heroe)
                _heroeParaEliminar.value = null
                _mensajeSnackbar.value = "Recluta ${heroe.nombreHeroe} eliminado"
            } catch (e: Exception) {
                _heroeParaEliminar.value = null
                _mensajeSnackbar.value = "Error al eliminar registro: ${e.localizedMessage}"
            }
        }
    }
}

class DoomsdayViewModelFactory(private val repository: HeroeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DoomsdayViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DoomsdayViewModel(repository) as T
        }
        throw IllegalArgumentException("Clase ViewModel desconocida")
    }
}