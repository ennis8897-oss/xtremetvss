XTREME TV NUEVO - PROYECTO PARA COMPILAR EN GITHUB

Este ZIP contiene el proyecto Android y el workflow de GitHub Actions.
No requiere Android Studio en tu PC.

COMO USARLO:
1. Descomprimí este ZIP.
2. En tu repositorio de GitHub, subí/reemplazá TODO el contenido de la carpeta del ZIP, incluyendo la carpeta .github y XtremeTV_Nuevo_AndroidTV.
3. Confirmá los cambios en la rama main.
4. Abrí Actions > Compilar XtremeTV APK.
5. Pulsá Run workflow y esperá a que termine en verde.
6. Abrí la ejecución terminada y descargá el artefacto XtremeTV-AndroidTV-APK.

El APK se compila en GitHub Actions. No incluye gradlew; el workflow instala Gradle 8.9 directamente.

USO DEL REPRODUCTOR:
- La app permite importar un JSON con estructura de categorías y lista de canales.
- Omite la categoría ADULTOS.
- Omite entradas que declaren drm_license_url. No extrae claves ni evita DRM.
- La presencia o ausencia de ese campo no demuestra que un stream esté autorizado o sea público.
- Importá y reproducí únicamente enlaces para los que tengas permiso y autorización.
