#!/bin/sh
# =====================================================================
#  Deluxe Bikes - version portable para Linux (solo para probar el empaquetado en Linux Mint).
#  El instalador oficial es el de Windows (crear_instalador_windows.bat).
#  Requisitos: JDK 21 con jpackage y Maven. Resultado: target/app-image/DeluxeBikes
# =====================================================================
set -e
cd "$(dirname "$0")/.."

mvn -q clean package -DskipTests
cp target/deluxebikes-1.0.jar target/libs/

jpackage --type app-image \
  --name DeluxeBikes \
  --app-version 1.0 \
  --input target/libs \
  --main-jar deluxebikes-1.0.jar \
  --main-class cl.duoc.tallerbicicletas.Launcher \
  --dest target/app-image \
  --java-options "-Dfile.encoding=UTF-8"

echo "Listo: ejecuta target/app-image/DeluxeBikes/bin/DeluxeBikes"
