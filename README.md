# Qumara (mod de Minecraft Java 1.21.1 · Fabric + GeckoLib)

## Qué incluye
- Entidad **Qumara** (jefe) con 4 ataques: zarpazo, mordisco, latigazo de lengua y golpe de raíces.
- Animaciones: idle, walk, spawn, hurt, death + los 4 ataques (están dentro de `qumara.bbmodel`).
- **Barra de vida propia** arriba al centro (el marco de enredadera que mandaste).
- **Música de jefe** en bucle mientras Qumara esté viva cerca (silencia la música normal).
- Huevo generador en la pestaña de huevos del creativo, o `/summon qumara:qumara`.

## Lo que falta poner (3 pasos)
1. Abre `qumara.bbmodel` en Blockbench y exporta:
   - **File > Export > Export Bedrock Geometry** → `src/main/resources/assets/qumara/geo/entity/qumara.geo.json`
   - Panel Animate > **Export Animations** (todas) → `src/main/resources/assets/qumara/animations/entity/qumara.animation.json`
2. Pon tus audios `.ogg` en `src/main/resources/assets/qumara/sounds/`:
   `mob/ambient hurt death spawn step swipe bite tongue roots` y `music/boss`.
3. Abre la carpeta en IntelliJ IDEA (importa como proyecto Gradle) y ejecuta `runClient`.
   Si no resuelve GeckoLib, cambia `geckolib_version` en `gradle.properties`.

## Dónde tocar
- Vida/daño/velocidad: `QumaraEntity.createAttributes()`.
- Ataques y tiempos: `entity/goal/QumaraAttackGoal.java` (impactTick/totalTicks van en ticks; 20 = 1 s).
- Tamaño de la barra: `SCALE` en `client/QumaraBossBarHud.java`.
