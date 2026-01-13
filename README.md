# SimplyPlayer

Un reproductor de música para windos, construido con **Java** y **JavaFX**.

![SimplyPlayer Demo](assets/screenshot.png)

## Características

* **Soporte Universal:** Reproduce formatos estándar y **convierte automáticamente** formatos no nativos (como FLAC, OGG, WMA) a WAV en tiempo real para su reproducción transparente.
* **Metadatos Inteligentes:** Lectura automática de Artista, Título y Carátula (Album Art) usando *Jaudiotagger*.

## Tecnologías

* **Java 17**
* **JavaFX 21**
* **Maven** (Sistema de construcción)
* **JAVE2** (Motor de conversión de audio basado en FFmpeg)
* **Jaudiotagger** (Gestión de metadatos)

## Instalación y Ejecución

Como este repositorio contiene el código fuente limpio, necesitarás compilarlo primero. El proyecto incluye un "wrapper" de Maven, por lo que solo necesitas tener instalado el **JDK 17** o superior.

### 1. Clonar el repositorio
```bash
git clone https://github.com/gcrel/simplyplayer.git cd simplyplayer
```
### 2. Compilar el proyecto
Este comando descargará las dependencias (incluyendo los binarios de FFmpeg) y generará el ejecutable.

**En Windows:**
```bash
.\mvnw.cmd clean package
```
### 3. Ejecutar
```bash
java -jar target/simplyplayer-1.0-SNAPSHOT-shaded.jar
```

