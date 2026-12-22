# UKIKU Lite

Fork liviano de [UKIKU](https://github.com/jordyamc/UKIKU), de Jordy Mendoza (licencia MIT), para Android 5 a 7.

- Base: v238. Identificador: `knf.kuma.lite` (convive con UKIKU).
- Sin Firebase ni anuncios: no hay cuenta, copia en la nube ni ranking. El código propio está en `knf.kuma.lite`.
- Certificados raíz modernos para Android 5 a 7 en `res/raw/modern_roots.pem`.
- `maven-lite` trae DoubleTapPlayerView 1.0.5 adaptada a Media3 (el parche está al lado).

## Compilar

JDK 21 y Android SDK 36. Crear `local.properties` con `sdk.dir` y las claves que lee `app/build.gradle`
(pueden ser ficticias; las `buildConfigField` van entre comillas, por ejemplo `DROPBOX_TOKEN="ficticio"`).

    sh ./gradlew :app:assembleDebug "-Dorg.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8"
