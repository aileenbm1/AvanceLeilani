# Mi Avance

App Android personal para llevar el plan de alimentación y la rutina del gym:

- **Hoy:** calorías y macros contra la meta (1650 kcal · P150 · C175 · G30), checklist de comidas con horario, agua, suplementos, sueño, energía y ánimo, y días de refeed o comida libre.
- **Rutina:** la rutina del día según el split semanal, con registro de peso y repeticiones por serie (incluye drop sets), lo que hiciste la vez anterior, tips y cronómetro de descanso.
- **Semana / Mes:** cumplimiento día por día, refeeds del mes (x de 4), comidas libres y promedios.
- **Avance:** gráficas de peso, proteína y calorías por semana, fuerza por ejercicio, medidas y fotos.
- **Plan:** metas editables, meta de agua según tu peso, recordatorios y respaldo exportable.

Los datos se guardan solo en el teléfono.

## Instalar

Cada vez que se sube un cambio, GitHub Actions construye el APK y lo publica en
**Releases → "ultima-version" → MiAvance.apk**. Ábrelo desde el teléfono y acepta
"instalar apps de origen desconocido". Las versiones nuevas se instalan encima sin borrar tus datos.

## Tecnología

Kotlin + Jetpack Compose, datos en un archivo JSON local, notificaciones con AlarmManager.
El plan #1 y la rutina están en `app/src/main/java/com/leilani/avance/PlanData.kt`.

## Descarga desde Cloudflare Pages

El workflow también publica la rama **`descarga`** con una página sencilla (`index.html`)
y el `MiAvance.apk` más reciente. En Cloudflare Pages:

- Rama de producción: `descarga`
- Framework: None · Comando de build: (vacío) · Carpeta de salida: `/`

## Cuentas (Cloudflare D1)

La API vive en `functions/api/[[ruta]].js` (Pages Functions) y usa una base D1 conectada
con el nombre **`DB`**. El esquema está en `cloudflare/schema.sql`.
