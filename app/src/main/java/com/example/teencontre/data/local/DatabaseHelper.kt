package com.example.teencontre.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.teencontre.data.model.AvistamientoModel
import com.example.teencontre.data.model.MascotasAdopcionModel
import com.example.teencontre.data.model.MascotasPerdidasModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "teencontre_app.db"
        private const val DATABASE_VERSION = 10

        // ---- TABLA PERDIDOS ----
        const val TABLE_PERDIDOS = "addPerdido"
        const val PERDIDO_ID = "id"
        const val PERDIDO_USER_ID = "idUsuario"
        const val PERDIDO_NOMBRE = "nombreM"
        const val PERDIDO_ESPECIE = "especie"
        const val PERDIDO_GENERO = "genero"
        const val PERDIDO_RAZA = "raza"
        const val PERDIDO_FOTO = "foto"
        const val PERDIDO_FECHA = "fecha"
        const val PERDIDO_LUGAR = "lugar"
        const val PERDIDO_DESCRIPCION = "descripcion"
        const val PERDIDO_CONTACTO = "contacto"
        const val PERDIDO_TELEFONO = "telefono"
        const val PERDIDO_ESTADO = "estado"
        const val PERDIDO_FECHA_ENCONTRADO = "fechaEncontrado"

        // ---- TABLA AVISTAMIENTOS ----
        const val TABLE_ENCONTRADOS = "addEncontrada"
        const val ENCONTRADO_ID = "id"
        const val ENCONTRADO_USER_ID = "idUsuario"
        const val ENCONTRADO_ESPECIE = "especie"
        const val ENCONTRADO_GENERO = "genero"
        const val ENCONTRADO_FOTO = "foto"
        const val ENCONTRADO_FECHA = "fecha"
        const val ENCONTRADO_LUGAR = "lugar"
        const val ENCONTRADO_DESCRIPCION = "descripcion"
        const val ENCONTRADO_CONTACTO = "contacto"
        const val ENCONTRADO_TELEFONO = "telefono"

        // ---- TABLA ADOPCIONES ----
        const val TABLE_ADOPCION = "addAdopcion"
        const val ADOPCION_ID = "id"
        const val ADOPCION_USER_ID = "idUsuario"
        const val ADOPCION_ESPECIE = "especie"
        const val ADOPCION_GENERO = "genero"
        const val ADOPCION_RAZA = "raza"
        const val ADOPCION_VACUNADO = "vacunado"
        const val ADOPCION_ESTERILIZADO = "esterilizado"
        const val ADOPCION_DESPARASITADO = "desparasitado"
        const val ADOPCION_TAMANO = "tamano"
        const val ADOPCION_TEMPERAMENTO = "temperamento"
        const val ADOPCION_FOTO = "foto"
        const val ADOPCION_DESCRIPCION = "descripcion"
        const val ADOPCION_ORGANIZACION = "nombreOrganizacion"
        const val ADOPCION_TELEFONO = "telefono"
        const val ADOPCION_CORREO = "correo"
        const val ADOPCION_ESTADO = "estado"
        const val ADOPCION_UBICACION = "ubicacion"
    }

    private fun obtenerTimestampLima(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("America/Lima")
        }
        return sdf.format(Date())
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createPerdidos = """
            CREATE TABLE $TABLE_PERDIDOS (
                $PERDIDO_ID INTEGER PRIMARY KEY,
                $PERDIDO_USER_ID INTEGER,
                $PERDIDO_NOMBRE TEXT, $PERDIDO_ESPECIE TEXT, $PERDIDO_GENERO TEXT, $PERDIDO_RAZA TEXT,
                $PERDIDO_FOTO BLOB, $PERDIDO_FECHA TEXT, $PERDIDO_LUGAR TEXT, $PERDIDO_DESCRIPCION TEXT,
                $PERDIDO_CONTACTO TEXT, $PERDIDO_TELEFONO TEXT,
                $PERDIDO_ESTADO TEXT DEFAULT 'Perdido',
                $PERDIDO_FECHA_ENCONTRADO TEXT
            )
        """.trimIndent()

        val createEncontrados = """
            CREATE TABLE $TABLE_ENCONTRADOS (
                $ENCONTRADO_ID INTEGER PRIMARY KEY,
                $ENCONTRADO_USER_ID INTEGER,
                $ENCONTRADO_ESPECIE TEXT, $ENCONTRADO_GENERO TEXT, $ENCONTRADO_FOTO BLOB,
                $ENCONTRADO_FECHA TEXT, $ENCONTRADO_LUGAR TEXT, $ENCONTRADO_DESCRIPCION TEXT,
                $ENCONTRADO_CONTACTO TEXT, $ENCONTRADO_TELEFONO TEXT
            )
        """.trimIndent()

        val createAdopcion = """
            CREATE TABLE $TABLE_ADOPCION (
                $ADOPCION_ID INTEGER PRIMARY KEY,
                $ADOPCION_USER_ID INTEGER,
                $ADOPCION_ESPECIE TEXT, $ADOPCION_GENERO TEXT, $ADOPCION_RAZA TEXT,
                $ADOPCION_VACUNADO INTEGER, $ADOPCION_ESTERILIZADO INTEGER, $ADOPCION_DESPARASITADO INTEGER,
                $ADOPCION_TAMANO TEXT, $ADOPCION_TEMPERAMENTO TEXT, $ADOPCION_FOTO BLOB,
                $ADOPCION_DESCRIPCION TEXT, $ADOPCION_ORGANIZACION TEXT, $ADOPCION_TELEFONO TEXT,
                $ADOPCION_CORREO TEXT, $ADOPCION_ESTADO TEXT, $ADOPCION_UBICACION TEXT
            )
        """.trimIndent()

        db?.execSQL(createPerdidos)
        db?.execSQL(createEncontrados)
        db?.execSQL(createAdopcion)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (db == null) return

        // Recrear tablas de Perdidos y Avistamientos sin 'correo' y con 'fechaEncontrado' en Perdidos
        db.execSQL("DROP TABLE IF EXISTS ${TABLE_PERDIDOS}_old")
        db.execSQL("ALTER TABLE $TABLE_PERDIDOS RENAME TO ${TABLE_PERDIDOS}_old")

        db.execSQL("DROP TABLE IF EXISTS ${TABLE_ENCONTRADOS}_old")
        db.execSQL("ALTER TABLE $TABLE_ENCONTRADOS RENAME TO ${TABLE_ENCONTRADOS}_old")

        db.execSQL("DROP TABLE IF EXISTS $TABLE_ADOPCION")

        onCreate(db)

        db.execSQL("""
            INSERT INTO $TABLE_PERDIDOS (
                $PERDIDO_ID, $PERDIDO_USER_ID, $PERDIDO_NOMBRE, $PERDIDO_ESPECIE,
                $PERDIDO_GENERO, $PERDIDO_RAZA, $PERDIDO_FOTO, $PERDIDO_FECHA,
                $PERDIDO_LUGAR, $PERDIDO_DESCRIPCION, $PERDIDO_CONTACTO, $PERDIDO_TELEFONO,
                $PERDIDO_ESTADO
            )
            SELECT
                $PERDIDO_ID, $PERDIDO_USER_ID, $PERDIDO_NOMBRE, $PERDIDO_ESPECIE,
                $PERDIDO_GENERO, $PERDIDO_RAZA, $PERDIDO_FOTO, $PERDIDO_FECHA,
                $PERDIDO_LUGAR, $PERDIDO_DESCRIPCION, $PERDIDO_CONTACTO, $PERDIDO_TELEFONO,
                COALESCE($PERDIDO_ESTADO, 'Perdido')
            FROM ${TABLE_PERDIDOS}_old
        """.trimIndent())
        db.execSQL("DROP TABLE IF EXISTS ${TABLE_PERDIDOS}_old")

        db.execSQL("""
            INSERT INTO $TABLE_ENCONTRADOS (
                $ENCONTRADO_ID, $ENCONTRADO_USER_ID, $ENCONTRADO_ESPECIE, $ENCONTRADO_GENERO,
                $ENCONTRADO_FOTO, $ENCONTRADO_FECHA, $ENCONTRADO_LUGAR, $ENCONTRADO_DESCRIPCION,
                $ENCONTRADO_CONTACTO, $ENCONTRADO_TELEFONO
            )
            SELECT
                $ENCONTRADO_ID, $ENCONTRADO_USER_ID, $ENCONTRADO_ESPECIE, $ENCONTRADO_GENERO,
                $ENCONTRADO_FOTO, $ENCONTRADO_FECHA, $ENCONTRADO_LUGAR, $ENCONTRADO_DESCRIPCION,
                $ENCONTRADO_CONTACTO, $ENCONTRADO_TELEFONO
            FROM ${TABLE_ENCONTRADOS}_old
        """.trimIndent())
        db.execSQL("DROP TABLE IF EXISTS ${TABLE_ENCONTRADOS}_old")
    }

    // ============================================================================
    // MÉTODOS PARA MASCOTAS PERDIDAS
    // ============================================================================

    fun insertPerdido(p: MascotasPerdidasModel): Long {
        val db = this.writableDatabase
        val estadoFinal = p.estado ?: "Perdido"
        val fechaEncontradoFinal = if (estadoFinal.equals("Encontrado", ignoreCase = true)) {
            p.fechaEncontrado ?: obtenerTimestampLima()
        } else {
            null
        }

        val values = ContentValues().apply {
            put(PERDIDO_USER_ID, p.idUsuario)
            put(PERDIDO_NOMBRE, p.nombreM)
            put(PERDIDO_ESPECIE, p.especie)
            put(PERDIDO_GENERO, p.genero)
            put(PERDIDO_RAZA, p.raza)
            put(PERDIDO_FOTO, p.foto as? ByteArray)
            put(PERDIDO_FECHA, p.fecha)
            put(PERDIDO_LUGAR, p.lugar)
            put(PERDIDO_DESCRIPCION, p.descripcion)
            put(PERDIDO_CONTACTO, p.contacto)
            put(PERDIDO_TELEFONO, p.telefono)
            put(PERDIDO_ESTADO, estadoFinal)
            put(PERDIDO_FECHA_ENCONTRADO, fechaEncontradoFinal)
        }
        return db.insert(TABLE_PERDIDOS, null, values)
    }

    fun getAllPerdidos(): List<MascotasPerdidasModel> {
        val lista = mutableListOf<MascotasPerdidasModel>()
        val db = this.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_PERDIDOS", null)
        if (cursor.moveToFirst()) {
            do {
                val fechaEncontradoIdx = cursor.getColumnIndex(PERDIDO_FECHA_ENCONTRADO)
                val modelo = MascotasPerdidasModel(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(PERDIDO_ID)),
                    idUsuario = cursor.getInt(cursor.getColumnIndexOrThrow(PERDIDO_USER_ID)),
                    nombreM = cursor.getString(cursor.getColumnIndexOrThrow(PERDIDO_NOMBRE)),
                    especie = cursor.getString(cursor.getColumnIndexOrThrow(PERDIDO_ESPECIE)),
                    genero = cursor.getString(cursor.getColumnIndexOrThrow(PERDIDO_GENERO)),
                    raza = cursor.getString(cursor.getColumnIndexOrThrow(PERDIDO_RAZA)),
                    foto = cursor.getBlob(cursor.getColumnIndexOrThrow(PERDIDO_FOTO)),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow(PERDIDO_FECHA)),
                    lugar = cursor.getString(cursor.getColumnIndexOrThrow(PERDIDO_LUGAR)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(PERDIDO_DESCRIPCION)),
                    contacto = cursor.getString(cursor.getColumnIndexOrThrow(PERDIDO_CONTACTO)),
                    telefono = cursor.getString(cursor.getColumnIndexOrThrow(PERDIDO_TELEFONO)),
                    estado = cursor.getString(cursor.getColumnIndexOrThrow(PERDIDO_ESTADO)) ?: "Perdido",
                    fechaEncontrado = if (fechaEncontradoIdx >= 0) cursor.getString(fechaEncontradoIdx) else null
                )
                lista.add(modelo)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    fun updatePerdido(p: MascotasPerdidasModel): Int {
        val db = this.writableDatabase
        val estadoFinal = p.estado ?: "Perdido"
        val fechaEncontradoFinal = if (estadoFinal.equals("Encontrado", ignoreCase = true)) {
            p.fechaEncontrado ?: obtenerTimestampLima()
        } else {
            null
        }

        val values = ContentValues().apply {
            put(PERDIDO_USER_ID, p.idUsuario)
            put(PERDIDO_NOMBRE, p.nombreM)
            put(PERDIDO_ESPECIE, p.especie)
            put(PERDIDO_GENERO, p.genero)
            put(PERDIDO_RAZA, p.raza)
            if (p.foto != null) put(PERDIDO_FOTO, p.foto as? ByteArray)
            put(PERDIDO_FECHA, p.fecha)
            put(PERDIDO_LUGAR, p.lugar)
            put(PERDIDO_DESCRIPCION, p.descripcion)
            put(PERDIDO_CONTACTO, p.contacto)
            put(PERDIDO_TELEFONO, p.telefono)
            put(PERDIDO_ESTADO, estadoFinal)
            put(PERDIDO_FECHA_ENCONTRADO, fechaEncontradoFinal)
        }
        return db.update(TABLE_PERDIDOS, values, "$PERDIDO_ID = ?", arrayOf(p.id.toString()))
    }

    fun updateEstadoPerdido(id: Int, nuevoEstado: String): Int {
        val db = this.writableDatabase
        val esEncontrado = nuevoEstado.equals("Encontrado", ignoreCase = true)
        val values = ContentValues().apply {
            put(PERDIDO_ESTADO, nuevoEstado)
            put(PERDIDO_FECHA_ENCONTRADO, if (esEncontrado) obtenerTimestampLima() else null)
        }
        return db.update(TABLE_PERDIDOS, values, "$PERDIDO_ID = ?", arrayOf(id.toString()))
    }

    fun deletePerdido(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_PERDIDOS, "$PERDIDO_ID = ?", arrayOf(id.toString()))
    }

    // ============================================================================
    // MÉTODOS PARA AVISTAMIENTOS
    // ============================================================================

    fun insertEncontrada(e: AvistamientoModel): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(ENCONTRADO_USER_ID, e.idUsuario)
            put(ENCONTRADO_ESPECIE, e.especie)
            put(ENCONTRADO_GENERO, e.genero)
            put(ENCONTRADO_FOTO, e.foto as? ByteArray)
            put(ENCONTRADO_FECHA, e.fecha)
            put(ENCONTRADO_LUGAR, e.lugar)
            put(ENCONTRADO_DESCRIPCION, e.descripcion)
            put(ENCONTRADO_CONTACTO, e.contacto)
            put(ENCONTRADO_TELEFONO, e.telefono)
        }
        return db.insert(TABLE_ENCONTRADOS, null, values)
    }

    fun getAllEncontradas(): List<AvistamientoModel> {
        val lista = mutableListOf<AvistamientoModel>()
        val db = this.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_ENCONTRADOS", null)
        if (cursor.moveToFirst()) {
            do {
                val modelo = AvistamientoModel(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(ENCONTRADO_ID)),
                    idUsuario = cursor.getInt(cursor.getColumnIndexOrThrow(ENCONTRADO_USER_ID)),
                    especie = cursor.getString(cursor.getColumnIndexOrThrow(ENCONTRADO_ESPECIE)),
                    genero = cursor.getString(cursor.getColumnIndexOrThrow(ENCONTRADO_GENERO)),
                    foto = cursor.getBlob(cursor.getColumnIndexOrThrow(ENCONTRADO_FOTO)),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow(ENCONTRADO_FECHA)),
                    lugar = cursor.getString(cursor.getColumnIndexOrThrow(ENCONTRADO_LUGAR)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(ENCONTRADO_DESCRIPCION)),
                    contacto = cursor.getString(cursor.getColumnIndexOrThrow(ENCONTRADO_CONTACTO)),
                    telefono = cursor.getString(cursor.getColumnIndexOrThrow(ENCONTRADO_TELEFONO))
                )
                lista.add(modelo)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    fun updateEncontrada(e: AvistamientoModel): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(ENCONTRADO_USER_ID, e.idUsuario)
            put(ENCONTRADO_ESPECIE, e.especie)
            put(ENCONTRADO_GENERO, e.genero)
            if (e.foto != null) put(ENCONTRADO_FOTO, e.foto as? ByteArray)
            put(ENCONTRADO_FECHA, e.fecha)
            put(ENCONTRADO_LUGAR, e.lugar)
            put(ENCONTRADO_DESCRIPCION, e.descripcion)
            put(ENCONTRADO_CONTACTO, e.contacto)
            put(ENCONTRADO_TELEFONO, e.telefono)
        }
        return db.update(TABLE_ENCONTRADOS, values, "$ENCONTRADO_ID = ?", arrayOf(e.id.toString()))
    }

    fun deleteEncontrada(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_ENCONTRADOS, "$ENCONTRADO_ID = ?", arrayOf(id.toString()))
    }

    // ============================================================================
    // MÉTODOS PARA CASOS DE ADOPCIÓN
    // ============================================================================

    fun insertAdopcion(a: MascotasAdopcionModel): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(ADOPCION_ID, a.id)
            put(ADOPCION_USER_ID, a.idUsuario)
            put(ADOPCION_ESPECIE, a.especie)
            put(ADOPCION_GENERO, a.genero)
            put(ADOPCION_RAZA, a.raza)
            put(ADOPCION_VACUNADO, if (a.vacunado) 1 else 0)
            put(ADOPCION_ESTERILIZADO, if (a.esterilizado) 1 else 0)
            put(ADOPCION_DESPARASITADO, if (a.desparasitado) 1 else 0)
            put(ADOPCION_TAMANO, a.tamano)
            put(ADOPCION_TEMPERAMENTO, a.temperamento)
            put(ADOPCION_FOTO, a.foto as? ByteArray)
            put(ADOPCION_DESCRIPCION, a.descripcion)
            put(ADOPCION_ORGANIZACION, a.nombreOrganizacion)
            put(ADOPCION_TELEFONO, a.telefono)
            put(ADOPCION_CORREO, a.correo)
            put(ADOPCION_ESTADO, a.estado)
            put(ADOPCION_UBICACION, a.ubicacion)
        }

        return db.insert(TABLE_ADOPCION, null, values)
    }
}