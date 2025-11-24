README - Generar un APK firmado (release) con Android Studio

Resumen
-------
Este README explica de forma simple y práctica cómo generar un APK en modo release firmado (signed) usando Android Studio y también muestra comandos útiles para crear un keystore, configurar el proyecto y verificar la firma.

Pasos rápidos
-------------
1. Crear (o usar) un keystore.
2. Configurar la firma en Android Studio o en Gradle.
3. Generar el APK firmado desde Android Studio (Build -> Generate Signed Bundle / APK).
4. Verificar la firma con `apksigner`.

1) Preparación
---------------
- Asegúrate de actualizar `versionCode` y `versionName` en `app/build.gradle` o `app/build.gradle.kts` si corresponde.
- Ten a mano la ruta del SDK de Android (BUILD_TOOLS) para las herramientas `apksigner` y `zipalign` si vas a usar verificación manual.

2) Crear un keystore (opción desde Android Studio)
-------------------------------------------------
- En Android Studio: Build -> Generate Signed Bundle / APK -> Create new... y completa los campos (Key store path, passwords, Alias, CN/OU/O/L/S/C).

3) Crear un keystore (opción con keytool desde PowerShell)
---------------------------------------------------------
Puedes crear un keystore con el comando (ejecutar en PowerShell):

```powershell
keytool -genkeypair -v -keystore C:\ruta\mi-keystore.jks -alias mi_alias -keyalg RSA -keysize 2048 -validity 10000
```

Rellena los datos cuando te los pida (contraseña, nombre, organización, país).

4) Generar APK firmado (Android Studio - GUI)
---------------------------------------------
1. En Android Studio ve a: Build -> Generate Signed Bundle / APK.
2. Elige: APK -> Next.
3. Selecciona el módulo `app` y el keystore (o crea uno nuevo si no existe).
4. Ingresa alias y contraseñas.
5. Build Variant: `release`.
6. Marca las opciones de Signature Versions (V1 y V2 recommended).
7. Finish. Android Studio construirá y colocará el APK en `app/build/outputs/apk/release/` (por ejemplo `app-release.apk`).

5) Generar APK firmado por línea de comandos (Gradle)
-----------------------------------------------------
- Crea un archivo `key.properties` en la raíz del proyecto con este contenido (no lo subas al control de versiones):

```
storeFile=C:\ruta\mi-keystore.jks
storePassword=tu_store_password
keyAlias=mi_alias
keyPassword=tu_key_password
```

- En `app/build.gradle.kts` (Kotlin DSL) añade una `signingConfig` que lea ese archivo (ejemplo simplificado):

// ...ejemplo (añadir en `android {}`)

signingConfigs {
    create("release") {
        // lee el key.properties y asigna las propiedades
    }
}

// luego asignar signingConfig = signingConfigs.getByName("release") en buildTypes.release

- Ejecutar desde PowerShell (en la raíz del proyecto):

```powershell
./gradlew assembleRelease
```

El APK resultante estará en `app/build/outputs/apk/release/`.

6) Verificar la firma del APK
-----------------------------
Usa `apksigner` (viene con el SDK) para verificar e imprimir certificados:

```powershell
"%ANDROID_HOME%\build-tools\<version>\apksigner" verify --print-certs app\build\outputs\apk\release\app-release.apk
```

Sustituye `<version>` por la versión de build-tools instalada (por ejemplo `34.0.0`).

7) Buenas prácticas y notas
---------------------------
- Guarda y respalda tu keystore: perderlo implica no poder actualizar la app antigua en Google Play.
- Para Play Store, considera usar Google Play App Signing (recomendado).
- No subas `key.properties` ni el keystore a un repositorio público.
- En integración continua, usa variables de entorno y almacenes secretos para manejar las contraseñas.

Solución de problemas comunes
-----------------------------
- Error de contraseña: verifica que el `storePassword` y `keyPassword` sean correctos.
- Herramientas no encontradas: asegúrate de tener definido `%ANDROID_HOME%` o `ANDROID_SDK_ROOT` y de que las build-tools estén instaladas.
- APK no firmado o firma inválida: vuelve a generar con opciones V1 y V2 seleccionadas.

Resumen final
-------------
- La forma más sencilla es usar el asistente de Android Studio (Generate Signed Bundle / APK).
- Para automatización, configura `key.properties` y `signingConfigs` y ejecuta `./gradlew assembleRelease`.
- Verifica la firma con `apksigner` y conserva de forma segura el keystore.

Fecha: 2025-11-17

