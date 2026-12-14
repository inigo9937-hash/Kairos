# KAIROS EDU

> **Plataforma de aprendizaje adaptativo e inclusivo de fracciones para 5.º de Primaria**
> (ES/EU/EN) con tutor 1-a-1, panel docente y resumen familiar.

**KAIROS EDU** es una plataforma educativa Android que enseña **fracciones** a alumnado de
5.º de Primaria mediante un **tutor adaptativo 1-a-1**: cada ejercicio se elige según el
dominio real de cada estudiante (con *Bayesian Knowledge Tracing*), se personaliza con sus
intereses y se presenta en el formato que mejor le funciona. Incluye un **panel docente**
con alertas y agrupamientos, y un **resumen familiar** temporal y revocable, con privacidad
por diseño. Todo funciona **sin conexión** (persistencia local) y está preparado para la
diversidad del aula: tres idiomas, lectura fácil, pictogramas, voz y modo dislexia.

---

## Índice

- [Para quién es](#para-quién-es)
- [Currículo: 5 competencias de fracciones](#currículo-5-competencias-de-fracciones)
- [Motor adaptativo](#motor-adaptativo)
- [Generación de ejercicios](#generación-de-ejercicios)
- [Inclusión y accesibilidad](#inclusión-y-accesibilidad)
- [Analítica docente](#analítica-docente)
- [Privacidad](#privacidad)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Puesta en marcha](#puesta-en-marcha)
- [Tests](#tests)
- [Stack tecnológico](#stack-tecnológico)

---

## Para quién es

| Rol | Qué encuentra |
|---|---|
| **Estudiante** | Acceso por **código de clase + PIN de pictogramas** 🐶🐱🐸, onboarding con estado de ánimo e intereses, sesión de estudio con pistas, cambio de formato al vuelo, voz (TTS), insignias y puntos de esfuerzo, pausas activas. |
| **Docente** | Autenticación, dashboard de aula, detalle por estudiante (dominio por competencia, eventos de aprendizaje), **alertas** (bloqueo, fatiga, frustración), **agrupamientos sugeridos**, patrones de error, generador de **hojas DUA** y tarjetas PIN imprimibles. |
| **Familia** | Acceso con **token familiar**: resumen con minutos de práctica, esfuerzo, insignias, enfoque actual, ánimo e **ideas para trabajar en casa** — temporal y revocable por el docente. |

## Currículo: 5 competencias de fracciones

| Código | Competencia | Requisito previo |
|---|---|---|
| **F1** | Concepto de fracción | — |
| **F2** | Fracciones equivalentes | F1 |
| **F3** | Comparar fracciones | F2 |
| **F4** | Sumar y restar (mismo denominador) | F1 |
| **F5** | Problemas con distinto denominador | F3 |

El grafo de prerrequisitos guía la **frontera curricular**: solo se avanza cuando el
prerrequisito está consolidado.

## Motor adaptativo

- **BKT (*Bayesian Knowledge Tracing*)** por competencia: probabilidad inicial `0.25`,
  transición `0.22`, *slip* `0.10`, *guess* `0.22`, con **maestría en 0.75** y umbral de
  apoyo en 0.40. El uso de pistas ajusta el *slip* para no sobreestimar el dominio.
- **Decisiones adaptativas** (`AdaptiveEngine`):
  - *Scaffolding* automático al prerrequisito tras 2 errores consecutivos.
  - **Repaso espaciado** de competencias ya dominadas según su fecha de repaso.
  - Avance por frontera curricular y **consolidación** de la competencia más débil.
  - **Detección de fatiga** → recomendación de **pausa activa**.
- **Puntos de esfuerzo** que premian el trabajo real (el acierto suma, pero el intento
  honesto siempre recompensa) e **insignias**: primer paso 🌱, persistencia 💼, explorador
  de pistas 🧭, jugador de equipo 🤝, constructor de fracciones 🧩 y bienestar ☀️.
- Programación de **repasos espaciados** según dominio y racha de aciertos.

## Generación de ejercicios

- **Generador propio** (`FractionGenerator`) por competencia, con **guardrails de calidad**
  verificados en tests (en todos los idiomas y formatos).
- **Tres formatos de presentación** intercambiables durante la sesión:
  - **Visual** — modelos de área: tarta 🥧, barras, barras comparativas y barras de suma.
  - **Historia** — problemas contextualizados con los **intereses** del estudiante (deporte,
    cocina, música, espacio, animales, gaming).
  - **Lectura fácil** — enunciados simplificados.
- **Hojas DUA** (Diseño Universal para el Aprendizaje) personalizadas por nivel
  (*Apoyo / Base / Reto*) y competencia, exportables e imprimibles.

## Inclusión y accesibilidad

- **Trilingüe**: español, **euskera** e inglés (interfaz, ejercicios y fechas).
- **Lectura por voz (TTS)** en el idioma activo.
- **PIN de pictogramas** con emojis para accesos sin depender de la lectura/escritura.
- **Ajustes de accesibilidad**: tamaño de texto (varios niveles), **alto contraste**,
  **modo dislexia** (tipografía Lexend) y **reducción de movimiento**.
- **Check-in de ánimo** (😄🙂😴😣) y **pausas activas** cuidando el bienestar, no solo el
  rendimiento.
- Detección de **patrones de error** típicos de las fracciones (sumar denominadores,
  invertir partes, «más grande el denominador = más grande», equivalencia, error aritmético)
  para intervenir a tiempo.

## Analítica docente

`AnalyticsEngine` convierte los eventos de aprendizaje en decisiones de aula:

- **Alertas** por estudiante: `BLOCKED` (bloqueo), `FATIGUE` (fatiga) y `FRUSTRATION`
  (frustración), con severidad alta/media.
- **Agrupamientos sugeridos** para trabajo cooperativo o refuerzo.
- **Agregación de patrones de error** del aula para planificar la intervención.
- **Tarjetas PIN** y hojas DUA listas para imprimir (exportación HTML + impresión).

## Privacidad

- **100 % local**: los datos de aula y estudiante se guardan en **Room** en el dispositivo;
  no hay cuentas de menores ni datos en la nube.
- El **resumen familiar** se accede por token, **expira** (`expiresAt`) y puede ser
  **revocado** por el docente en cualquier momento.
- Pantalla de **Privacidad** explicada en los tres idiomas.

## Arquitectura

```
UI (Compose + Navigation)  →  KairosViewModel (StateFlow)  →  KairosRepository  →  Room (SQLite)
                                     │
                                     ├── domain/engine: BktEngine · AdaptiveEngine
                                     │                  FractionGenerator · AnalyticsEngine
                                     └── domain/i18n:   KairosStrings · ExerciseContentStrings
```

La capa de **dominio** (motores y generador) es pura y está cubierta por tests unitarios;
la UI es una capa fina en Compose sobre estado reactivo.

## Estructura del proyecto

```
Kairos/
├── app/
│   ├── build.gradle.kts              # Módulo de la app (SDK 24–36, Compose, Room)
│   └── src/
│       ├── main/java/com/example/
│       │   ├── MainActivity.kt       # Entry point + navegación por roles
│       │   ├── domain/
│       │   │   ├── engine/           # BktEngine, AdaptiveEngine, FractionGenerator, AnalyticsEngine
│       │   │   ├── model/KairosModels.kt   # Dominio (skills, ejercicios, DUA, alertas…)
│       │   │   └── i18n/             # UI y contenidos de ejercicios en ES/EU/EN
│       │   ├── data/
│       │   │   ├── local/            # Room (entities, DAO, database), PreferencesManager, DemoSeeder
│       │   │   └── repository/KairosRepository.kt
│       │   └── ui/
│       │       ├── viewmodel/KairosViewModel.kt
│       │       ├── screens/          # HomeRoles, Student (login/onboarding/estudio), Teacher (auth/dashboard/detalle), Family, Privacy
│       │       ├── components/       # FractionVisuals, TtsHelper, ExportHelper, AccessibilitySheet, TopBar
│       │       └── theme/            # Color, Theme, Type (Lexend + Plus Jakarta Sans)
│       ├── test/java/com/example/KairosEngineTest.kt   # Tests de los motores
│       └── androidTest/              # Tests instrumentados (Espresso, Compose UI)
├── public/assets/aistudio/           # Assets exportados de AI Studio
├── gradle/libs.versions.toml         # Catálogo de versiones
├── metadata.json                     # Metadatos del proyecto (AI Studio)
├── .env.example
└── build.gradle.kts / settings.gradle.kts
```

## Puesta en marcha

### Requisitos

- **Android Studio** (Hedgehog o superior recomendado) con **JDK 11+**
- Dispositivo o emulador con **Android 7.0 (API 24)** o superior

### 1. Clonar el repositorio

```bash
git clone https://github.com/inigo9937-hash/Kairos.git
cd Kairos
```

### 2. Compilar y ejecutar

```bash
./gradlew assembleDebug      # compilar
./gradlew installDebug       # instalar en el dispositivo/emulador
```

### 3. Probar con el aula de demostración

La app siembra datos de demostración en el primer arranque (`DemoSeeder`):

| Acceso | Credenciales |
|---|---|
| **Código de clase** | `DEMO5B` |
| **Docente** | `demo@kairos.edu` / `kairos1234` |
| **Token familiar** | `FAM-A07` |

> **Nota sobre firmas:** la configuración de *signing* del `build.gradle.kts` está pensada
> para entornos de AI Studio (keystore de subida vía variables de entorno
> `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`). Para desarrollo local basta con la
> variante `debug`, ya configurada.

## Tests

- **Tests de los motores** (`KairosEngineTest`) — cubren la lógica de aprendizaje:

  ```bash
  ./gradlew testDebugUnitTest
  ```

  - BKT: la maestría se actualiza de forma monótona.
  - Generador: los ejercicios pasan los *guardrails* en todas las competencias, formatos e
    idiomas.
  - Adaptativo: *scaffolding* tras errores consecutivos y pausa por fatiga.
  - Analítica: detección de alertas y agrupamientos.
  - i18n: formato de fechas en euskera.

- **Tests instrumentados** — Espresso y Compose UI Testing:

  ```bash
  ./gradlew connectedDebugAndroidTest
  ```

## Stack tecnológico

| Capa | Tecnología |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Arquitectura | MVVM, Kotlin Coroutines, Flow/StateFlow, capa de dominio pura |
| Aprendizaje adaptativo | Bayesian Knowledge Tracing (BKT), *spaced review*, *scaffolding* |
| Persistencia | Room (KSP), preferencias locales |
| Accesibilidad | TTS, pictogramas, Lexend (dislexia), alto contraste, lectura fácil, DUA/UDL |
| Build | Gradle (Kotlin DSL), Version Catalog, Secrets Plugin |
| Tests | JUnit, Robolectric, Espresso, Compose UI Test |

---

*KAIROS EDU — cada estudiante aprende fracciones a su ritmo, con el formato y el apoyo que
necesita; el docente ve el aula con datos; la familia acompaña con privacidad.*
