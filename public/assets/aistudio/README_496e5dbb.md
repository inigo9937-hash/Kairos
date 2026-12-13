# KAIROS EDU · MVP v0.3

Plataforma de aprendizaje adaptativo e inclusivo para Primaria (piloto: **fracciones, 5.º**).
Un tutor 1-a-1 que adapta **qué**, **cómo** y **cuándo** practica cada alumno/a, con un panel docente en tiempo real y resúmenes para familias.

> v0.1 era un prototipo HTML de un solo fichero (todo en el navegador). **v0.2 es un producto real**: servidor, base de datos, cuentas docentes, acceso de alumnos con código de aula y el motor adaptativo ejecutándose en servidor (la respuesta correcta nunca llega al dispositivo del alumno).

> **v0.3 · Multilingüe:** toda la aplicación (alumno, docente, familia, fichas y mensajes de error) y los ejercicios generados están en **castellano, euskera e inglés**. Selector `ES · EU · EN` en la barra superior; ver [Idiomas](#idiomas).

## Qué incluye

| Rol | Funcionalidad |
|---|---|
| **Alumno/a** | Entrada con código de clase → su código (A-07) → PIN de 3 pictogramas · Onboarding (avatar, intereses, formatos + 5 micro-retos de calibración con latencia) · Estudio adaptativo con 3 formatos (visual / historia según intereses / lectura fácil) + audio · Pistas graduales (3 niveles) · Feedback por patrón de error · Andamiaje automático a prerrequisitos · Repaso espaciado · Termómetro emocional y detección de fatiga → pausa activa · Retos sin pantalla · Puntos por **esfuerzo** e insignias |
| **Docente** | Registro/acceso · Aulas con códigos anónimos y tarjetas PIN imprimibles · Mapa de calor de dominio en directo · Alertas tempranas (bloqueo, fatiga, frustración) · Agrupamiento sugerido con actividad · Errores frecuentes del aula · Ficha del alumno con registro de eventos · **Fichas multinivel DUA** (Apoyo/Base/Reto) imprimibles, PDF o HTML · Exportación CSV y eventos JSON · Enlace para familias (caduca y revocable) · Borrado de datos (RGPD art. 17) |
| **Familia** | Resumen semanal sin notas ni comparaciones: tiempo, logros, foco actual, estado emocional e ideas para casa según intereses |
| **Transversal** | PWA instalable con service worker · Barra de accesibilidad (tamaño, contraste, espaciado para dislexia, sin animaciones) · Guardarraíles de contenido · Proveedor de contenido enchufable (plantillas hoy, LLM mañana) |

## Arranque rápido

Requisitos: **Node ≥ 20**.

```bash
npm install
npm run build            # cliente (Vite) + servidor (esbuild)
cd server && SEED_DEMO=1 JWT_SECRET=$(openssl rand -hex 32) npm start
# → http://localhost:3000
```

Datos demo (con `SEED_DEMO=1`):

- Docente: `demo@kairos.edu` / `kairos1234`
- Código de clase: `DEMO5B` · alumnos A-01…A-24 · PIN de todos: 🐶🐱🐸
- A-01 está sin calibrar (para probar el onboarding); A-06, A-18 bloqueados; A-07 con fatiga.

### Desarrollo

```bash
npm run dev     # servidor con recarga (:3000) + Vite (:5173, proxy /api → :3000)
npm test        # tests del motor + API
npm run typecheck
```

## Estructura

```
packages/engine   Motor adaptativo puro (TypeScript, sin E/S): BKT, decisiones, andamiaje,
                  fatiga, generadores, guardarraíles, proveedor de contenido, prompt LLM
server            API Express + SQLite (better-sqlite3), JWT, analítica, fichas, semilla demo
client            React + Vite PWA (alumno, docente, familia)
docs              Arquitectura, privacidad/RGPD, integración LLM
```

Más detalle en [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [docs/PRIVACY.md](docs/PRIVACY.md) y [docs/LLM.md](docs/LLM.md).

## Configuración (variables de entorno)

Ver [.env.example](.env.example). Imprescindible en producción: `JWT_SECRET` (si falta se genera uno efímero y las sesiones se pierden al reiniciar).

## Estado y siguientes pasos

- [x] Motor adaptativo en servidor + tests
- [x] API completa + tests de integración
- [x] Cliente PWA con las tres vistas
- [ ] Migrar a PostgreSQL gestionado en la UE (la capa `store.ts` concentra todas las consultas)
- [ ] Proveedor LLM real (ver `docs/LLM.md`) — **la clave vive solo en el servidor**
- [ ] Más contenidos (decimales, porcentajes…) y lengua
- [ ] Modo offline completo para retos (cola de sincronización)
- [ ] EIPD (evaluación de impacto) y contrato de encargado con los centros piloto

## Idiomas

- Idiomas: `es` (castellano), `eu` (euskera), `en` (inglés). Lista en `packages/engine/src/i18n.ts` (`LANGS`, `LANG_INFO`).
- **Cliente:** textos de interfaz en `client/src/i18n.tsx` (un diccionario por idioma con las mismas claves; TypeScript avisa si falta alguna). El idioma se elige con el selector y se guarda en `localStorage` (`kairos_lang`); también acepta `?lang=eu`. Por defecto, el idioma del navegador.
- **Servidor:** el cliente envía la cabecera `X-Lang` en cada petición; `langMiddleware` traduce los mensajes de error y elige el idioma de informes, fichas y resúmenes de familia.
- **Motor:** cada ejercicio se genera en un idioma (`item.lang`) que se fija al crearlo. Si el alumno cambia de idioma con un ejercicio abierto y sin tocar, el servidor lo regenera en el nuevo idioma. Insignias y ritmo se guardan como identificadores y se traducen al mostrarse.
- **Fechas en euskera:** se formatean a mano (`dayMonth`, `shortDate`) porque muchos navegadores no traen los nombres de los meses en euskera.
- **Añadir un idioma:** añadir el código a `LANGS`/`LANG_INFO`, completar las tablas `L` del motor (TypeScript marcará todas), el diccionario del cliente y `SERVER_ERRORS`.
- ⚠️ Los textos en euskera e inglés deben revisarlos personas nativas antes del piloto.
