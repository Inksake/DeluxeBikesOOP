# Plan de pruebas manual — Deluxe Bikes

Ejecutar `Launcher` (o la app instalada). Antes de empezar, borrar `deluxebikes.db` y la carpeta `media/` para partir limpio.

## 1. Inicio sin datos
- La tabla aparece vacía con «No hay bicicletas para mostrar.» y sin errores.
- Se crearon `deluxebikes.db` y `media/` junto a la aplicación.

## 2. Registrar las cuatro bicicletas
| Tipo | Código | Año | Peso | Datos específicos | Costo esperado |
|---|---|---|---|---|---|
| Eléctrica | BIC-E01 | 2023 | 22.5 | Autonomía 60, batería **no** certificada, garantía sí | $56.250 |
| Eléctrica | BIC-E02 | 2022 | 24.0 | Autonomía 45, batería certificada, garantía no | $45.000 |
| Montaña | BIC-M01 | 2021 | 13.5 | Suspensiones 2 | $34.500 |
| Montaña | BIC-M02 | 2020 | 12.0 | Suspensiones 1 | $30.000 |

Esperado: cada registro aparece de inmediato en la tabla con IDs 1, 2, 3 y 4 y el mensaje «… registrada correctamente.».

## 3. Editar
- Seleccionar BIC-E01 ▸ *Editar* ▸ marcar «Batería certificada» ▸ *Guardar cambios*.
- Esperado: costo de BIC-E01 pasa a **$45.000** y el mensaje dice «actualizada correctamente».

## 4. Persistencia
- Cerrar y reabrir: aparecen las mismas 4 bicicletas, con BIC-E01 ya modificada.
- Eliminar BIC-M02 ▸ reabrir: ya no aparece.
- Los datos están en `deluxebikes.db` (se puede abrir con DB Browser for SQLite o `sqlite3`).

## 5. Imágenes
1. Al registrar o editar, *Seleccionar imagen…* y elegir un .png/.jpg: se ve la vista previa y se guarda con el registro.
2. En `media/` debe existir `<id>.<extensión>` (ej. `1.jpg`) y en la tabla `bicicleta` la columna `imagen` guarda solo ese nombre.
3. Cerrar y reabrir; seleccionar la fila: la imagen vuelve a mostrarse.
4. Editar y reemplazar la imagen (idealmente por otra extensión): se muestra la nueva y el archivo anterior ya no está en `media/`.
5. Eliminar la bicicleta: su archivo desaparece de `media/`.

## 6. Validaciones
- Código vacío, año 1999 o peso 0: el área de mensajes explica el error y no se guarda nada.
- Registrar un código repetido (ej. BIC-E02 otra vez): mensaje «ya existe una bicicleta con ese código.».

## 7. Falla de la base de datos (no debe caerse la aplicación)
- Cerrar la app, reemplazar `deluxebikes.db` por un archivo de texto cualquiera y abrir de nuevo.
- Esperado: ventana abierta, tabla vacía y mensaje rojo «Error al leer la información: …».

## 8. Instalador (Windows)
- Ejecutar `scripts\crear_instalador_windows.bat`, instalar en otro perfil de usuario y abrir desde el menú Inicio.
- Registrar datos e imágenes, cerrar y reabrir: todo debe persistir (quedan en `%LOCALAPPDATA%\DeluxeBikes`).
