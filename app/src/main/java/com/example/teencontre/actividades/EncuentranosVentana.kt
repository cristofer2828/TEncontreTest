package com.example.teencontre.actividades

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.teencontre.R
import com.example.teencontre.data.model.MostrarPublicaciones
import com.example.teencontre.viewmodel.PublicacionSeleccionadaViewModel
import com.example.teencontre.viewmodel.PublicacionesViewModel

private fun resolverCategoriaPublicacion(publicacion: MostrarPublicaciones): String {
    val tipoUpper = publicacion.tipo?.trim()?.uppercase() ?: ""
    val estadoUpper = publicacion.estado?.trim()?.uppercase() ?: ""

    return when {
        tipoUpper in listOf("ADOPCIÓN", "ADOPCION") -> "ADOPCION"
        tipoUpper == "AVISTAMIENTO" -> "AVISTAMIENTO"
        estadoUpper == "ENCONTRADO" -> "ENCONTRADO"
        estadoUpper == "PERDIDO" -> "PERDIDO"
        tipoUpper in listOf("ENCONTRADO", "ENCONTRADA") -> "ENCONTRADO"
        tipoUpper in listOf("PERDIDO", "PERDIDA") -> "PERDIDO"
        else -> tipoUpper.ifEmpty { "PUBLICACIÓN" }
    }
}

private fun etiquetaVisibleCategoria(categoria: String): String {
    return when (categoria) {
        "PERDIDO" -> "Perdido"
        "ENCONTRADO" -> "Encontrado"
        "AVISTAMIENTO" -> "Avistamiento"
        "ADOPCION" -> "Adopción"
        else -> categoria
    }
}

@Composable
fun EncuentranosScreen(
    onProfileClick: () -> Unit,
    onPublishClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val publicacionesViewModel: PublicacionesViewModel = viewModel()
    val publicacionSeleccionadaViewModel: PublicacionSeleccionadaViewModel = viewModel()

    LaunchedEffect(Unit) {
        publicacionesViewModel.cargarPublicaciones()
    }

    val publicaciones = publicacionesViewModel.publicaciones
    var mostrarFiltros by remember { mutableStateOf(false) }

    // Estados/categorías
    var filtroPerdido by remember { mutableStateOf(false) }
    var filtroAvistamiento by remember { mutableStateOf(false) }
    var filtroEncontrado by remember { mutableStateOf(false) }
    var filtroAdopcion by remember { mutableStateOf(false) }

    // Filtro por especie
    var perro by remember { mutableStateOf(false) }
    var gato by remember { mutableStateOf(false) }
    var otro by remember { mutableStateOf(false) }

    val hayFiltroEstado = filtroPerdido || filtroAvistamiento || filtroEncontrado || filtroAdopcion

    val publicacionesFiltradas = publicaciones.filter { publicacion ->
        val categoria = resolverCategoriaPublicacion(publicacion)

        val coincideEstado = !hayFiltroEstado ||
                (filtroPerdido && categoria == "PERDIDO") ||
                (filtroAvistamiento && categoria == "AVISTAMIENTO") ||
                (filtroEncontrado && categoria == "ENCONTRADO") ||
                (filtroAdopcion && categoria == "ADOPCION")

        val especieStr = publicacion.especie ?: ""
        val coincideTipo = (!perro && !gato && !otro) ||
                (perro && especieStr.equals("Perro", true)) ||
                (gato && especieStr.equals("Gato", true)) ||
                (otro && !especieStr.equals("Perro", true) && !especieStr.equals("Gato", true))

        coincideEstado && coincideTipo
    }

    val filtrosSeleccionados = buildList {
        if (filtroPerdido) add("Perdido")
        if (filtroAvistamiento) add("Avistamiento")
        if (filtroEncontrado) add("Encontrado")
        if (filtroAdopcion) add("Adopción")
        if (perro) add("Perro")
        if (gato) add("Gato")
        if (otro) add("Otro")
    }.joinToString(", ")

    var pantallaActiva by remember { mutableStateOf("encuentranos") }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                currentRoute = pantallaActiva,
                onProfileClick = onProfileClick,
                onPublishClick = onPublishClick,
                onEncuentranosClick = {
                    pantallaActiva = "encuentranos"
                    publicacionesViewModel.cargarPublicaciones()
                    onNavigate("encuentranos")
                },
                onMapaClick = {
                    pantallaActiva = "mapa"
                    onNavigate("mapa")
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = 0.dp,
                    end = 0.dp,
                    bottom = 0.dp
                )
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Publicaciones",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    painter = painterResource(id = android.R.drawable.ic_menu_search),
                    contentDescription = null
                )
            }

            // SECCIÓN DE FILTROS
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { mostrarFiltros = !mostrarFiltros }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Filtros: ")
                    Text(
                        text = filtrosSeleccionados.ifEmpty { "No seleccionado" },
                        color = Color(0xFF6C63FF),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = if (mostrarFiltros)
                            Icons.Default.KeyboardArrowUp
                        else
                            Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            }

            if (mostrarFiltros) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Estado / Tipo de publicación", fontWeight = FontWeight.Bold)
                        FiltroItem("Perdido", filtroPerdido) { filtroPerdido = it }
                        FiltroItem("Avistamiento", filtroAvistamiento) { filtroAvistamiento = it }
                        FiltroItem("Encontrado", filtroEncontrado) { filtroEncontrado = it }
                        FiltroItem("Adopción", filtroAdopcion) { filtroAdopcion = it }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        Text("Tipo de mascota", fontWeight = FontWeight.Bold)
                        FiltroItem("Perro", perro) { perro = it }
                        FiltroItem("Gato", gato) { gato = it }
                        FiltroItem("Otro", otro) { otro = it }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { mostrarFiltros = false },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text("Aplicar Filtros")
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 8.dp,
                    end = 8.dp,
                    top = 4.dp,
                    bottom = paddingValues.calculateBottomPadding() + 16.dp
                )
            ) {
                items(publicacionesFiltradas) { publicacion ->
                    val categoria = resolverCategoriaPublicacion(publicacion)
                    val etiqueta = etiquetaVisibleCategoria(categoria)

                    val (colorTexto, colorFondo) = when (categoria) {
                        "PERDIDO" -> Pair(
                            Color(0xFF6A1B9A),
                            Color(0xFFEDE7F6)
                        )
                        "ENCONTRADO" -> Pair(
                            Color(0xFF2E7D32),
                            Color(0xFFE8F5E9)
                        )
                        "AVISTAMIENTO" -> Pair(
                            Color(0xFFEF6C00),
                            Color(0xFFFFF3E0)
                        )
                        "ADOPCION" -> Pair(
                            Color(0xFF0288D1),
                            Color(0xFFE3F2FD)
                        )
                        else -> Pair(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                publicacionSeleccionadaViewModel.seleccionar(publicacion)
                                onNavigate("detalle_anuncio")
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {
                        Row(modifier = Modifier.padding(12.dp)) {
                            AsyncImage(
                                model = publicacion.foto,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop,
                                placeholder = painterResource(R.drawable.logo_perros),
                                error = painterResource(R.drawable.logo_perros)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colorFondo
                                ) {
                                    Text(
                                        text = etiqueta,
                                        color = colorTexto,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                val tieneNombre = !publicacion.nombreMascota.isNullOrBlank()
                                Text(
                                    text = if (tieneNombre) {
                                        publicacion.nombreMascota
                                    } else {
                                        when (categoria) {
                                            "ADOPCION" -> "Mascota en Adopción"
                                            "AVISTAMIENTO" -> "Avistamiento de ${publicacion.especie ?: "Mascota"}"
                                            else -> publicacion.especie ?: "Mascota"
                                        }
                                    },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = publicacion.descripcion ?: "Sin descripción.",
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "📍 ${publicacion.lugar ?: "Sin ubicación"}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                publicacion.fechaRegistro?.let {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "📅 $it",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FiltroItem(
    texto: String,
    seleccionado: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!seleccionado) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = seleccionado,
            onCheckedChange = onCheckedChange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = texto,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}