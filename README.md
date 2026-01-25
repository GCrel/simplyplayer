# SimplyPlayer

Un reproductor de música minimalista y multiplataforma construido con Java y JavaFX.

![SimplyPlayer Demo](assets/screenshot.png)

## Características

* **Soporte Multiplataforma**: Funciona en Windows y Linux sin modificaciones
* **Conversión Automática**: Reproduce MP3, WAV, AAC y M4A de forma nativa. Convierte automáticamente formatos no soportados (FLAC, OGG, APE, WMA) a WAV en tiempo real para reproducción transparente
* **Metadatos Inteligentes**: Extrae y muestra automáticamente Artista, Título y Carátula del álbum usando JAudioTagger

## Tecnologías

* **Java 17** - Lenguaje de programación
* **JavaFX 21** - Framework de interfaz gráfica
* **Maven** - Gestión de dependencias y construcción
* **JAVE2** - Motor de conversión de audio basado en FFmpeg
* **JAudioTagger** - Lectura y procesamiento de metadatos

## Instalación y Ejecución

Este repositorio contiene el código fuente. Necesitarás JDK 17 o superior instalado. El proyecto incluye Maven Wrapper, por lo que no necesitas instalar Maven manualmente.

### 1. Clonar el repositorio
```bash
git clone https://github.com/gcrel/simplyplayer.git
cd simplyplayer
```
### 2. Compilar el proyecto
Este comando descargará automáticamente las dependencias (incluyendo los binarios nativos de FFmpeg para tu plataforma) y generará el ejecutable.

**En Windows:**
```bash
.\mvnw.cmd clean package
```

**En Linux**
```bash
./mvnw clean package
```

### 3. Ejecutar
```bash
java -jar target/simplyplayer-1.0-SNAPSHOT-shaded.jar
```

## Formatos Soportados

| Formato | Reproducción | Notas |
|--------|--------------|-------|
| MP3 | ✅ Nativa | Soporte directo de JavaFX |
| WAV | ✅ Nativa | Soporte directo de JavaFX |
| AAC / M4A | ✅ Nativa | Soporte directo de JavaFX |
| FLAC | ✅ Conversión | Convertido automáticamente vía JAVE2 |
| OGG | ✅ Conversión | Convertido automáticamente vía JAVE2 |
| APE | ✅ Conversión | Convertido automáticamente vía JAVE2 |
| WMA | ✅ Conversión | Convertido automáticamente vía JAVE2 |

