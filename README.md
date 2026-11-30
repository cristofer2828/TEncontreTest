# TEncontre!

**TEncontre!** es una aplicación móvil nativa para Android con mapas de ubicación interactivos y reportes estructurados de avistamiento, diseñada para centralizar alertas y reducir el tiempo de búsqueda y localización de **perros domésticos extraviados.

![Banner TEncontre](assets/banner.png)

## Desarrollado para la Universidad Privada del Norte (UPN) — Tesis de Ingeniería de Sistemas Computacionales (2026)

---

## Características principales

* **Publicación geolocalizada de perros perdidos:** Registro detallado con fotografías, nombre, género, raza, señas particulares, fecha de extravío y última ubicación marcada en el mapa.
* **Reportes estructurados de avistamiento:** Permite a cualquier ciudadano notificar el avistamiento de un perro indicando fecha, hora, ubicación exacta, fotografía y rasgos visibles sin alterar el estado de la alerta principal.
* **Mapa interactivo en tiempo real:** Visualización georreferenciada mediante Google Maps SDK para ubicar puntos de extravío, avistamientos recientes y la posición actual del usuario.
* **Búsqueda, filtros y trazabilidad de casos:** Filtrado rápido por estado (*Perdido*, *Avistamiento*, *Encontrado*), sistema de comentarios por publicación y actualización formal del hallazgo con registro automático de fecha y hora (`FechaEncontrado`).
* **Gestión de perfiles y accesibilidad:** Autenticación de usuarios y organizaciones, edición de perfil, notificaciones por correo y soporte para **Modo Oscuro**.

## Arquitectura y tecnologías utilizadas

El sistema implementa una arquitectura **Cliente-Servidor** con servicios REST desplegados en la nube:

| Componente | Tecnología / Herramienta | Función |
| :--- | :--- | :--- |
| **Cliente Móvil** | Kotlin (2.2.10) + Jetpack Compose (1.10.4) | Interfaz nativa declarativa para Android. |
| **Geolocalización** | Google Maps SDK for Android (19.0.0) | Mapas interactivos y selección de coordenadas. |
| **Almacenamiento Local** | SQLite | Caché local en el dispositivo móvil. |
| **Backend (API REST)** | Azure App Service (PHP / JSON) | Servicios web para gestión de usuarios, alertas y avistamientos. |
| **Base de Datos Cloud** | Azure SQL Database (v12.0) | Persistencia relacional centralizada en la nube. |
| **Entorno & Pruebas** | Android Studio Panda 4 & Postman | Compilación, depuración y validación de endpoints REST. |

## Resultados de evaluación experimental

Evaluado mediante casos simulados controlados ($n = 20$ participantes, diseño $O_1 - X - O_2$ en San Juan de Lurigancho, Lima - Perú, 2026), el uso de **TEncontre** demostró reducciones estadísticamente significativas ($W = 0$; $p < 0,001$) frente al procedimiento convencional en las tres etapas del proceso:

* **Difusión de la alerta de mascota perdida:** reducción del **41,1%** en la mediana de tiempo (de `8,25 min` a `4,86 min`).
* **Recepción del primer reporte de avistamiento:** reducción del **51,3%** en la mediana de tiempo (de `15,96 min` a `7,78 min`).
* **Localización y confirmación del hallazgo:** reducción del **30,5%** en la mediana de tiempo (de `27,62 min` a `19,19 min`).

## Requisitos técnicos (Cliente Android)

* **Sistema Operativo:** Android 8.0 (Oreo) o superior.
* **Memoria RAM:** 4 GB mínimo.
* **Almacenamiento:** 100 MB libres.
* **Conectividad y sensores:** Acceso a Internet (Wi-Fi o datos móviles), GPS activado y cámara (opcional).

## Instalación y ejecución

1. Clona este repositorio en tu equipo local:
   ```bash
   git clone [https://github.com/cristofer2828/TEncontreTest.git](https://github.com/cristofer2828/TEncontreTest.git)
2.Aqui encontraras el Apk gratuito de nuestra aplicación 
   ```bash
   https://cosmic-malasada-cd2458.netlify.app/
