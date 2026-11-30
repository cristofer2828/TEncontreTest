# TEncontre!

**TEncontre!** es una aplicación móvil nativa para Android con mapas de ubicación interactivos y reportes estructurados de avistamiento, diseñada para centralizar alertas y reducir el tiempo de búsqueda y localización de **perros domésticos extraviados**[cite: 5, 17, 21].

![Banner TEncontre](assets/banner.png)

## Desarrollado para la Universidad Privada del Norte (UPN) — Tesis de Ingeniería de Sistemas Computacionales (2026)

---

## Características principales

* **Publicación geolocalizada de perros perdidos:** Registro detallado con fotografías, nombre, género, raza, señas particulares, fecha de extravío y última ubicación marcada en el mapa[cite: 45, 47, 112, 113, 114].
* **Reportes estructurados de avistamiento:** Permite a cualquier ciudadano notificar el avistamiento de un perro indicando fecha, hora, ubicación exacta, fotografía y rasgos visibles sin alterar el estado de la alerta principal[cite: 46, 116, 118, 120].
* **Mapa interactivo en tiempo real:** Visualización georreferenciada mediante Google Maps SDK para ubicar puntos de extravío, avistamientos recientes y la posición actual del usuario[cite: 47, 117, 123].
* **Búsqueda, filtros y trazabilidad de casos:** Filtrado rápido por estado (*Perdido*, *Avistamiento*, *Encontrado*), sistema de comentarios por publicación y actualización formal del hallazgo con registro automático de fecha y hora (`FechaEncontrado`)[cite: 45, 46, 118, 121, 122].
* **Gestión de perfiles y accesibilidad:** Autenticación de usuarios y organizaciones, edición de perfil, notificaciones por correo y soporte para **Modo Oscuro**[cite: 45, 111, 112].

## Arquitectura y tecnologías utilizadas

El sistema implementa una arquitectura **Cliente-Servidor** con servicios REST desplegados en la nube[cite: 20, 21, 44]:

| Componente | Tecnología / Herramienta | Función |
| :--- | :--- | :--- |
| **Cliente Móvil** | Kotlin (2.2.10) + Jetpack Compose (1.10.4) | Interfaz nativa declarativa para Android[cite: 21, 44, 123]. |
| **Geolocalización** | Google Maps SDK for Android (19.0.0) | Mapas interactivos y selección de coordenadas[cite: 22, 44, 123]. |
| **Almacenamiento Local** | SQLite | Caché local en el dispositivo móvil[cite: 21, 44]. |
| **Backend (API REST)** | Azure App Service (PHP / JSON) | Servicios web para gestión de usuarios, alertas y avistamientos[cite: 21, 44, 123]. |
| **Base de Datos Cloud** | Azure SQL Database (v12.0) | Persistencia relacional centralizada en la nube. |
| **Entorno & Pruebas** | Android Studio Panda 4 & Postman | Compilación, depuración y validación de endpoints REST[cite: 44, 123]. |

## Resultados de evaluación experimental

Evaluado mediante casos simulados controlados ($n = 20$ participantes, diseño $O_1 - X - O_2$ en San Juan de Lurigancho, Lima - Perú, 2026), el uso de **TEncontre** demostró reducciones estadísticamente significativas ($W = 0$; $p < 0,001$) frente al procedimiento convencional en las tres etapas del proceso[cite: 14]:

* **Difusión de la alerta de mascota perdida:** reducción del **41,1%** en la mediana de tiempo (de `8,25 min` a `4,86 min`)[cite: 14, 57].
* **Recepción del primer reporte de avistamiento:** reducción del **51,3%** en la mediana de tiempo (de `15,96 min` a `7,78 min`)[cite: 14, 57].
* **Localización y confirmación del hallazgo:** reducción del **30,5%** en la mediana de tiempo (de `27,62 min` a `19,19 min`)[cite: 14, 57].

## Requisitos técnicos (Cliente Android)

* **Sistema Operativo:** Android 8.0 (Oreo) o superior.
* **Memoria RAM:** 4 GB mínimo[cite: 124].
* **Almacenamiento:** 100 MB libres[cite: 124].
* **Conectividad y sensores:** Acceso a Internet (Wi-Fi o datos móviles), GPS activado y cámara (opcional)[cite: 124].

## Instalación y ejecución

1. Clona este repositorio en tu equipo local:
   ```bash
   git clone [https://github.com/cristofer2828/TEncontreTest.git](https://github.com/cristofer2828/TEncontreTest.git)
