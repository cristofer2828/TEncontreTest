package com.example.teencontre.screens

import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import com.example.teencontre.data.local.DatabaseHelper
import com.example.teencontre.data.model.BaseUser
import com.example.teencontre.data.model.Organizacion
import com.example.teencontre.data.model.Usuario
import com.example.teencontre.data.remote.RetrofitClient
import com.example.teencontre.sharedprefs.PreferenceManager
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
private val FigmaOrange = Color(0xFFEF6C00)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizardAvistamientoAnuncio(onBackToSelector: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { PreferenceManager(context) }
    val usuario = remember { prefs.getLoggedUser() }
    val coroutineScope = rememberCoroutineScope()
    val dbHelper = remember { DatabaseHelper(context) }

    var step by remember { mutableIntStateOf(1) }
    val totalSteps = 5

    // --- ESTADOS DE CONTROL DE INTERFAZ ---
    var showPhotoSheet by remember { mutableStateOf(false) }
    var showDescSheet by remember { mutableStateOf(false) }
    var showLocationConfirmSheet by remember { mutableStateOf(false) }
    var showMapPickerAvistamiento by remember { mutableStateOf(false) }

    // --- ESTADOS DE DATOS DEL AVISTAMIENTO ---
    var razaMascota by remember { mutableStateOf("") }
    var petType by remember { mutableStateOf("Perro") }
    var gender by remember { mutableStateOf("Hembra") }
    var location by remember { mutableStateOf("") }
    var ubicacionLatLng by remember { mutableStateOf<LatLng?>(null) }
    var description by remember { mutableStateOf("") }
    var selectedDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedPhotos by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val usuarioActual = usuario as? BaseUser
    var contactName by remember(usuarioActual) {
        mutableStateOf(
            when (usuarioActual) {
                is Usuario -> usuarioActual.nombre
                is Organizacion -> usuarioActual.nombreOrg
                else -> ""
            }
        )
    }
    var contactPhone by remember(usuarioActual) {
        mutableStateOf(
            when (usuarioActual) {
                is Usuario -> usuarioActual.telefono
                is Organizacion -> usuarioActual.telefono
                else -> ""
            }
        )
    }
    var contactEmail by remember(usuarioActual) {
        mutableStateOf(usuarioActual?.email ?: "")
    }
    var acceptedTerms by remember { mutableStateOf(false) }

    val sdf = SimpleDateFormat("yyyy-MM-dd", LocalLocale.current.platformLocale)
    val apiService = RetrofitClient.instance

    // --- INTERCEPCIÓN DE PANTALLA COMPLETA PARA SELECCIONAR MAPA ---
    if (showMapPickerAvistamiento) {
        SeleccionarUbicacionScreen(
            onConfirmar = { latLng ->
                ubicacionLatLng = latLng
                location = "Obteniendo ubicación..."
                coroutineScope.launch {
                    val direccion = obtenerDireccionDesdeCoordenadas(context, latLng)
                    location = direccion
                    showMapPickerAvistamiento = false
                }
            },
            onBack = {
                showMapPickerAvistamiento = false
            }
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // --- BARRA SUPERIOR INDICADORA ---
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = { if (step > 1 && step <= totalSteps) step-- else onBackToSelector() },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Atrás",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(30.dp)
                    )
                }

                if (step <= totalSteps) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(130.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            strokeWidth = 6.dp
                        )
                        val unCuartoDeVuelta = -90f
                        val proporcionProgreso = step.toFloat() / totalSteps.toFloat()
                        Canvas(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            drawArc(
                                color = FigmaOrange,
                                startAngle = unCuartoDeVuelta,
                                sweepAngle = 360f * proporcionProgreso,
                                useCenter = false,
                                style = Stroke(
                                    width = 6.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = if (step <= totalSteps) "Avistamiento" else "Hecho",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                color = if (step <= totalSteps) FigmaOrange else MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- CONTENEDOR DINÁMICO DE PASOS ---
            Box(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                when (step) {
                    1 -> PasoMascotaAvistada(
                        raza = razaMascota,
                        type = petType,
                        gen = gender,
                        onRaza = { razaMascota = it },
                        onType = { petType = it },
                        onGen = { gender = it }
                    )
                    2 -> PasoFotoAvistamiento(selectedPhotos) { selectedPhotos = it }
                    3 -> PasoUbicacionAvistamiento(
                        lugar = location,
                        fecha = selectedDate,
                        selectedLatLng = ubicacionLatLng,
                        mostrarModal = showLocationConfirmSheet,
                        onLugar = { location = it },
                        onFecha = { selectedDate = it },
                        onOpenMap = { showMapPickerAvistamiento = true },
                        onDireccionConfirmada = {
                            showLocationConfirmSheet = false
                            step++
                        },
                        onDismissModal = { showLocationConfirmSheet = false }
                    )
                    4 -> PasoDescripcionAvistamiento(description) { description = it }
                    5 -> PasoContactoAvistamiento(
                        name = contactName,
                        phone = contactPhone,
                        email = contactEmail,
                        accepted = acceptedTerms,
                        onAccepted = { acceptedTerms = it }
                    )
                    6 -> PantallaHechoAvistamiento(onBackToSelector)
                }
            }

            // --- BOTONES DE NAVEGACIÓN ---
            if (step in 1..totalSteps) {
                Spacer(modifier = Modifier.height(40.dp))

                val isCurrentStepValid = when (step) {
                    1 -> true
                    2 -> selectedPhotos.isNotEmpty()
                    3 -> ubicacionLatLng != null && location.isNotBlank() && location != "Obteniendo ubicación..."
                    4 -> description.isNotBlank()
                    5 -> contactName.isNotBlank() && contactPhone.isNotBlank() && contactEmail.isNotBlank()
                    else -> false
                }

                NavigationButtonsAvistamiento(
                    step = step,
                    accepted = acceptedTerms,
                    isNextEnabled = isCurrentStepValid,
                    onNext = {
                        if (step == 3) {
                            showLocationConfirmSheet = true
                        } else if (step < totalSteps) {
                            step++
                        } else {
                            coroutineScope.launch(Dispatchers.IO) {
                                try {
                                    val textType = "text/plain".toMediaTypeOrNull()
                                    val imageType = "image/jpeg".toMediaTypeOrNull()

                                    val idUsuarioReal = (usuario?.id ?: 0).toString()
                                    val idUsuarioPart: RequestBody = idUsuarioReal.toRequestBody(textType)
                                    val especiePart: RequestBody = petType.toRequestBody(textType)
                                    val generoPart: RequestBody = gender.toRequestBody(textType)
                                    val fechaPart: RequestBody = sdf.format(Date(selectedDate)).toRequestBody(textType)
                                    val lugarPart: RequestBody = location.toRequestBody(textType)

                                    val detallesIntroducidos = StringBuilder()
                                    if (razaMascota.isNotBlank()) {
                                        detallesIntroducidos.append("Raza/Rasgos: $razaMascota. ")
                                    }
                                    detallesIntroducidos.append(description)
                                    val descPart: RequestBody = detallesIntroducidos.toString().trim().toRequestBody(textType)

                                    val contactoPart: RequestBody = contactName.toRequestBody(textType)
                                    val telefonoPart: RequestBody = contactPhone.toRequestBody(textType)
                                    val correoPart: RequestBody = contactEmail.toRequestBody(textType)

                                    var fotoPart: MultipartBody.Part? = null
                                    if (selectedPhotos.isNotEmpty()) {
                                        try {
                                            context.contentResolver.openInputStream(selectedPhotos[0])?.use { inputStream ->
                                                val bytes = inputStream.readBytes()
                                                val requestFile = bytes.toRequestBody(imageType)
                                                fotoPart = MultipartBody.Part.createFormData("foto", "avistamiento.jpg", requestFile)
                                            }
                                        } catch (e: Exception) {
                                            Log.e("WIZARD_UPLOAD", "Error leyendo bytes de imagen", e)
                                        }
                                    }

                                    val response = apiService.registrarAvistamiento(
                                        idUsuarioPart, especiePart, generoPart, fotoPart,
                                        fechaPart, lugarPart, descPart, contactoPart, telefonoPart, correoPart
                                    )

                                    withContext(Dispatchers.Main) {
                                        if (response.isSuccessful && response.body()?.success == true) {
                                            Toast.makeText(context, "Avistamiento publicado con éxito en Azure", Toast.LENGTH_SHORT).show()
                                            step = 6
                                        } else {
                                            val errorMsg = response.body()?.error
                                                ?: response.body()?.message
                                                ?: "Código HTTP: ${response.code()}"
                                            Toast.makeText(context, "Error del servidor: $errorMsg", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                } catch (e: Exception) {
                                    Log.e("WIZARD_UPLOAD_ERROR", "Error de red al conectar con Azure", e)
                                    withContext(Dispatchers.Main) {
                                        Toast.makeText(context, "Error de red: No se pudo subir a Azure", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        }
                    },
                    onBack = { if (step > 1) step-- else onBackToSelector() },
                    onOmit = {
                        if (step == 2) showPhotoSheet = true
                        if (step == 4) showDescSheet = true
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // --- BOTTOM SHEETS DE CONTROL ---
    if (showPhotoSheet) {
        OmitirFotoDialog(
            onDismiss = { showPhotoSheet = false },
            onConfirm = { showPhotoSheet = false; step++ }
        )
    }

    if (showDescSheet) {
        OmitirDescDialog(
            onDismiss = { showDescSheet = false },
            onConfirm = { showDescSheet = false; step++ }
        )
    }
}

@Composable
fun PasoMascotaAvistada(
    raza: String,
    type: String,
    gen: String,
    onRaza: (String) -> Unit,
    onType: (String) -> Unit,
    onGen: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "¿Qué mascota avistaste?",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Por favor, indique el tipo y sexo aproximado de la mascota",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(24.dp))
        SelectorDobleAvistamiento("Mascota", "Perro" to "Gato", type, onType)
        Spacer(Modifier.height(16.dp))
        SelectorDobleAvistamiento("Género", "Hembra" to "Macho", gen, onGen)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Raza o rasgos parecidos",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        OutlinedTextField(
            value = raza,
            onValueChange = onRaza,
            placeholder = {
                Text(
                    text = "Ej: Cruzado, Pitbull, Siamés...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
            )
        )
    }
}

@Composable
fun SelectorDobleAvistamiento(
    label: String,
    opciones: Pair<String, String>,
    seleccionado: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(opciones.first, opciones.second).forEach { op ->
                val isSel = seleccionado == op
                val shape = RoundedCornerShape(10.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(
                            width = 1.dp,
                            color = if (isSel) FigmaOrange else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            shape = shape
                        )
                        .clip(shape)
                        .clickable(role = Role.RadioButton) { onSelect(op) }
                        .background(if (isSel) FigmaOrange.copy(alpha = 0.12f) else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = op,
                        color = if (isSel) FigmaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun PasoFotoAvistamiento(photos: List<Uri>, onPhotosChanged: (List<Uri>) -> Unit) {
    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val procesadas = uris.mapNotNull { uri ->
                comprimirImagenGaleria(context, uri)
            }
            if (procesadas.isNotEmpty()) {
                onPhotosChanged(photos + procesadas)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Fotografía del avistamiento",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Sube imágenes claras para que el dueño pueda reconocer a su mascota rápidamente.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Foto",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        val boxShape = RoundedCornerShape(8.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(MaterialTheme.colorScheme.surfaceContainer, boxShape)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), boxShape)
                .clip(boxShape)
                .clickable { galleryLauncher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Añadir una foto",
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal
            )
        }

        if (photos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(photos) { uri ->
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(uri),
                            contentDescription = "Preview Avistamiento",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                        IconButton(
                            onClick = { onPhotosChanged(photos.filter { it != uri }) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .background(Color(0xCC000000), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Eliminar",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasoUbicacionAvistamiento(
    lugar: String,
    fecha: Long,
    selectedLatLng: LatLng?,
    mostrarModal: Boolean,
    onLugar: (String) -> Unit,
    onFecha: (Long) -> Unit,
    onOpenMap: () -> Unit,
    onDireccionConfirmada: () -> Unit,
    onDismissModal: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormatter = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "¿Dónde y cuándo lo avistaste?",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Indica la fecha exacta y la zona donde se le vio.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Fecha de avistamiento",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        val dateShape = RoundedCornerShape(8.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(MaterialTheme.colorScheme.surfaceContainer, dateShape)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), dateShape)
                .clip(dateShape)
                .clickable { showDatePicker = true }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val formattedDate = dateFormatter.format(Date(fecha))
                Text(
                    text = formattedDate,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Desplegar fecha",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Lugar de avistamiento",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onOpenMap,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = FigmaOrange
            )
        ) {
            Text("Seleccionar ubicación en el mapa", fontWeight = FontWeight.SemiBold)
        }
        if (selectedLatLng != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Ubicación seleccionada correctamente",
                color = FigmaOrange,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = lugar,
            onValueChange = onLugar,
            placeholder = {
                Text(
                    "Ej. Distrito, calle, avenidas de referencia,\nparque, lote o veterinaria",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    fontSize = 16.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 80.dp, max = 150.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = false,
            maxLines = 5,
            textStyle = TextStyle(fontSize = 16.sp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                focusedBorderColor = FigmaOrange,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
            )
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = fecha,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= System.currentTimeMillis()
                }
                override fun isSelectableYear(year: Int): Boolean {
                    return year <= Calendar.getInstance().get(Calendar.YEAR)
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { onFecha(it) }
                    showDatePicker = false
                }) {
                    Text("Aceptar", fontWeight = FontWeight.Bold, color = FigmaOrange)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (mostrarModal) {
        ModalBottomSheet(
            onDismissRequest = onDismissModal,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "¿Es la dirección correcta?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Una ubicación precisa ayuda a que el dueño reconozca la zona y pueda ir a buscarlo de inmediato.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onDireccionConfirmada,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FigmaOrange,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("Sí, correcto", fontWeight = FontWeight.Medium, fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onDismissModal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("No, quiero cambiar", fontWeight = FontWeight.Medium, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
fun PasoDescripcionAvistamiento(desc: String, onDescChanged: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Detalles adicionales",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "¿Tiene collar? ¿Está herido? ¿Hacia dónde se dirigía?",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = desc,
            onValueChange = onDescChanged,
            placeholder = {
                Text(
                    text = "Describe el estado o comportamiento de la mascota...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            shape = RoundedCornerShape(8.dp),
            maxLines = 5,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
            )
        )
    }
}

@Composable
fun PasoContactoAvistamiento(
    name: String,
    phone: String,
    email: String,
    accepted: Boolean,
    onAccepted: (Boolean) -> Unit
) {
    var terminosAceptados by remember(accepted) { mutableStateOf(accepted) }
    var datosPublicosAceptados by remember(accepted) { mutableStateOf(accepted) }
    var mostrarModalTerminos by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Text(
            text = "Los siguientes datos se mostrarán públicamente en tu avistamiento para que el dueño pueda contactarte directamente.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(20.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column {
                    Text(text = "Nombre de contacto", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = name.ifEmpty { "No registrado" }, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                }
                HorizontalDivider()
                Column {
                    Text(text = "Teléfono / Celular", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = phone.ifEmpty { "No registrado" }, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                }
                HorizontalDivider()
                Column {
                    Text(text = "Correo electrónico", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = email.ifEmpty { "No registrado" }, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Checkbox(
                checked = datosPublicosAceptados,
                onCheckedChange = { nuevoValor ->
                    datosPublicosAceptados = nuevoValor
                    onAccepted(nuevoValor && terminosAceptados)
                },
                colors = CheckboxDefaults.colors(checkedColor = FigmaOrange)
            )
            Text(
                text = "Acepto que mis datos se publiquen con fines de ayuda animal.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Checkbox(
                checked = terminosAceptados,
                onCheckedChange = { nuevoValor ->
                    terminosAceptados = nuevoValor
                    onAccepted(datosPublicosAceptados && nuevoValor)
                },
                colors = CheckboxDefaults.colors(checkedColor = FigmaOrange)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Text(
                    text = "Acepto los ",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Términos de Usuario",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FigmaOrange,
                    modifier = Modifier.clickable { mostrarModalTerminos = true }
                )
                Text(
                    text = ".",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (mostrarModalTerminos) {
        Dialog(onDismissRequest = { mostrarModalTerminos = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Términos de Usuario",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = { mostrarModalTerminos = false },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "1. USO RESPONSABLE: Esta sección es exclusiva para reportar avistamientos de mascotas y agilizar su reencuentro. Si el animal tiene collar o placa, prioriza contactar los datos que aparezcan en ellos.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                        Text(
                            text = "2. PRIVACIDAD Y CONTACTO: Al publicar, aceptas que tu información de contacto sea visible para que los dueños puedan comunicarse contigo directamente.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                        Text(
                            text = "3. VERIFICACIÓN DE PROPIEDAD: Por seguridad de la mascota, exige pruebas de propiedad (fotos previas, cartilla de vacunación o señas particulares) antes de entregarla a quien reclame ser su dueño.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                        Text(
                            text = "4. GRATUIDAD ABSOLUTA: Queda estrictamente prohibido solicitar recompensas, cobrar por el resguardo o lucrar de cualquier forma con el animal avistado.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                        Text(
                            text = "5. MAL USO: El reporte de casos falsos, fotos inapropiadas o el intento de retención ilegal de una mascota ajena resultará en la eliminación inmediata de tu cuenta.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                        Text(
                            text = "6. DESLINDE DE RESPONSABILIDAD: La aplicación actúa únicamente como un canal de difusión. No nos hacemos responsables por el estado de salud de la mascota, los gastos de su resguardo, ni las interacciones físicas entre los usuarios durante el reencuentro.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaHechoAvistamiento(onFinished: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Éxito",
            tint = FigmaOrange,
            modifier = Modifier.size(96.dp)
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = "¡Anuncio de avistamiento publicado!",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Gracias por reportarlo. Quien esté buscando a esta mascota podrá ver tu avistamiento para coordinar de inmediato.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(40.dp))
        Button(
            onClick = onFinished,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FigmaOrange),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Volver al Inicio", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun NavigationButtonsAvistamiento(
    step: Int,
    accepted: Boolean,
    isNextEnabled: Boolean,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onOmit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val botonHabilitado = isNextEnabled && (step != 5 || accepted)
        Button(
            onClick = onNext,
            enabled = botonHabilitado,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (botonHabilitado) FigmaOrange else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (botonHabilitado) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (step == 5) "Publicar" else "Siguiente",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        if (step == 2 || step == 4) {
            val omitShape = RoundedCornerShape(8.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(omitShape)
                    .clickable { onOmit() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Omitir",
                    color = FigmaOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OmitirFotoDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp, top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "¿Omitir fotos?",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Subir una foto aumenta radicalmente la velocidad de reconocimiento por parte de su dueño.",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FigmaOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Añadir foto", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Omitir de todas formas",
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OmitirDescDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp, top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "¿Omitir detalles?",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Mencionar si lleva collar o algún color en específico ayuda un montón a identificarlo.",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FigmaOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Escribir detalles", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Omitir de todas formas",
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}