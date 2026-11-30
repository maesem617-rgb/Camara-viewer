# 📺Camera Viewer

🌐 [🇺🇸 English](#en) | [🇲🇽 Español](#es)

---

<a id="en"></a>
# 🇺🇸 English

> 🎥 A local-only, multi-camera live viewer for Amazon Fire TV. Watch every ONVIF IP camera on your network at once on the big screen — no camera limit, no cloud, no account.

![Status](https://img.shields.io/badge/status-in%20development-orange)
![Platform](https://img.shields.io/badge/platform-Fire%20TV%20%7C%20Android%20TV-blue)
![Language](https://img.shields.io/badge/language-Kotlin-purple)
![ONVIF](https://img.shields.io/badge/ONVIF-Profile%20S-green)

---

## 🤔 The problem

Most free camera viewer apps limit how many cameras you can watch at the same time (often 3 or 4), and many manufacturer apps route video through the cloud. For a home or small business that wants a permanent monitor on a TV, that means paying for upgrades or depending on an internet connection just to see cameras that are a few meters away.

## 💡 The solution

**Fire TV Camera Viewer** turns a Fire TV (or any Android TV device) into a dedicated security monitor that works with **any ONVIF Profile S camera**, whatever the brand:

- 🔑 You only enter the camera's **IP address, username and password** (the ones you set up in the manufacturer's app). The app gets the video stream URLs **by itself via ONVIF** — you never type an RTSP URL (except in an optional advanced mode).
- 🏠 Streams video **directly from the cameras over the local network** using RTSP.
- ♾️ Shows **any number of cameras** in an automatic grid.
- 🎮 Is **fully controlled with the TV remote** — no phone or computer required.
- 🔒 **Stores nothing**: no recordings, no cloud uploads. Recording stays in each camera's own app or microSD card.

## ✨ Features

| Feature | Story | Status |
|---|---|---|
| 🧪 ONVIF test with real cameras | SPIKE-01 · v0.1 | 🔲 Planned |
| ➕ Add / edit / delete cameras with just IP, user and password (ONVIF auto-setup) | US-01 · v0.1 | 🔲 Planned |
| 📹 Live view of a single camera (RTSP) | US-02 · v0.1 | 🔲 Planned |
| 🔳 Automatic multi-camera grid (2×2, 3×3, 4×4…) | US-03 · v0.2 | 🔲 Planned |
| 💾 Camera configuration saved on the device | US-05 · v0.2 | 🔲 Planned |
| 🖥️ Full-screen view with the remote (D-pad) | US-04 · v0.3 | 🔲 Planned |
| 🔄 Automatic reconnection when a camera drops | US-06 · v0.3 | 🔲 Planned |
| 🔍 Automatic camera search on the network (WS-Discovery) | US-07 · v1.0 | 🔲 Planned |
| ⚡ Auto-start when the TV turns on | US-08 · v1.0 | 🔲 Planned |
| 🔐 PIN to protect the settings | US-09 · Backlog | 💭 Idea |
| 📤 Export / import configuration | US-10 · Backlog | 💭 Idea |
| ℹ️ "About / Support" screen | US-11 · Backlog | 💭 Idea |

📋 See [USER_STORIES.md](USER_STORIES.md#en) for the full backlog with acceptance criteria.

## ⚙️ How it works

When you add a camera, the app talks to it using **ONVIF** (SOAP over HTTP) to discover its video streams, and then plays them over **RTSP**:

1. 🕒 **GetSystemDateAndTime** — reads the camera's clock, so the authentication timestamp matches the camera's time.
2. 🔑 **WS-Security UsernameToken** — authenticates every request with the username and password (password digest + nonce + timestamp).
3. 🎞️ **GetProfiles** — gets the camera's media profiles: high resolution (*main stream*) and low resolution (*sub stream*).
4. 🔗 **GetStreamUri** — asks for the RTSP URL of each profile.
5. ▶️ **RTSP playback** — the grid plays the *sub stream*; full screen plays the *main stream*.

```
   Fire TV Camera Viewer                             ONVIF camera
   (IP + user + password)                 (ONVIF port: 80, 8000, 8080, 8899, 2020)
            │                                               │
            │  1. GetSystemDateAndTime ───────────────────▶ │
            │  ◀──────────────────────── camera clock (UTC) │
            │                                               │
            │  2. WS-Security UsernameToken                 │
            │     (digest of nonce + time + password)       │
            │                                               │
            │  3. GetProfiles ────────────────────────────▶ │
            │  ◀────────── main profile (high) + sub (low)  │
            │                                               │
            │  4. GetStreamUri (each profile) ────────────▶ │
            │  ◀───────────────── rtsp://… main, sub URLs   │
            │                                               │
            │  5. RTSP playback (port 554) ◀═══════════════ │
            ▼
   Grid ── sub stream (low res)
   Full screen ── main stream (high res) ──▶ TV

               Everything stays inside the local network.
```

🚀 **Performance strategy:** TV hardware can only decode a limited number of video streams at once. The grid uses each camera's low-resolution *sub stream*, and only the camera opened in full screen switches to the high-resolution *main stream*.

## 🛠️ Tech stack

- 🟣 **Kotlin** — Android TV / Fire OS app
- 🎨 **Jetpack Compose for TV** — remote-friendly UI
- 📡 **ONVIF (SOAP over HTTP)** — gets the camera's profiles and RTSP URLs
- 🔍 **WS-Discovery** — finds ONVIF cameras on the local network
- ▶️ **LibVLC / Media3 ExoPlayer** — RTSP playback
- 🗄️ **Room** — local storage of camera configuration
- 🔐 **Android Keystore** — encryption of camera passwords
- 🧱 **MVVM + Coroutines / Flow** — architecture

## 📷 Compatible cameras

✅ **Any ONVIF Profile S camera.** You don't need to know its RTSP URL: the app asks the camera for it.

Example brands:

| Brand | What to set up in the manufacturer's app |
|---|---|
| Steren | Enable **ONVIF** in the *Steren Home* app and set its password. |
| TP-Link Tapo | Create a **camera account** in the Tapo app (Camera settings → Advanced → Camera account). ⚠️ Non-battery models only. |
| Imou | Use the device username and password; ONVIF support depends on model and firmware. |
| Hikvision | Make sure **ONVIF** is enabled and use a user with access to it. |
| Dahua | Make sure **ONVIF** is enabled and use the device username and password. |

> ⚠️ **ONVIF port:** it varies by brand (common values: **80, 8000, 8080, 8899, 2020**). If you leave it empty, the app tries these ports automatically.
>
> 🛠️ **Camera without ONVIF?** Use the optional **advanced mode** to enter an RTSP URL manually.

🧪 Cameras tested by the project are listed in [docs/compatibility.md](docs/compatibility.md#en).

## 🚀 Getting started

### 📦 Requirements
- 💻 **VS Code** with these extensions:
  - Kotlin
  - Gradle for Java
  - Claude Code
- ☕ **JDK 21**, with `JAVA_HOME` pointing to it
- 🤖 **Android SDK** with **platform-tools** (`adb`)
- 📺 A Fire TV device (Fire OS 7+) or Android TV device on the same network as the cameras
- 📷 One or more ONVIF Profile S cameras

Check that everything is ready:
```bash
java -version     # should show version 21
echo $JAVA_HOME   # PowerShell: echo $env:JAVA_HOME
adb version
```

### 🔨 Build
```bash
git clone https://github.com/maesem617-rgb/Camara-viewer.git
cd Camara-viewer
./gradlew assembleDebug
```

### 📲 Install on Fire TV
1. On the Fire TV: **Settings → My Fire TV → Developer options** → enable **ADB debugging**.
2. Find the Fire TV IP: **Settings → My Fire TV → About → Network**.
3. From your computer, connect with `adb` and install:
   ```bash
   adb connect <FIRE_TV_IP>:5555
   ./gradlew installDebug
   ```
   💡 Alternative: `adb install app/build/outputs/apk/debug/app-debug.apk`

## 🌿 Development workflow

- 🔒 `main` is **protected**: nobody pushes to it directly.
- 🌱 **One branch per story**, named `feature/us-XX-short-description` (for example `feature/us-01-add-camera`).
- 🔀 Every change goes in through a **Pull Request** whose description includes `Closes #N` (the story's issue number), so the issue closes automatically when it is merged.

## 🔒 Privacy & security

- 🏠 Video never leaves the local network.
- 🚫 No analytics, no accounts, no external servers.
- 🔐 Camera credentials are stored encrypted on the device and **never** committed to this repository.
- ⚠️ RTSP is not encrypted; use it only on a trusted, password-protected Wi-Fi network.

## 🗺️ Roadmap

- 🎯 **v0.1** — ONVIF test with real cameras + add a camera (IP, user, password) + view one camera
- 🔳 **v0.2** — Multi-camera grid + saved configuration
- 🎮 **v0.3** — Full-screen navigation with the remote + auto-reconnect
- 🏁 **v1.0** — Automatic camera search (WS-Discovery) + auto-start on boot
- 💭 **Backlog** (after v1.0) — Settings PIN, export / import configuration, "About / Support" screen

## 👨‍💻 Author

**Martin Enrique Ortiz Maese** — Computer Systems Engineering, Instituto Tecnológico de Delicias (TecNM)

## 📄 License

This project is licensed under the MIT License — see [LICENSE](LICENSE) for details.

---
---

<a id="es"></a>
# 🇲🇽 Español

> 🎥 Visor de cámaras en vivo, solo en red local, para Amazon Fire TV. Mira todas las cámaras IP ONVIF de tu red al mismo tiempo en la pantalla grande: sin límite de cámaras, sin nube y sin cuentas.

![Estado](https://img.shields.io/badge/estado-en%20desarrollo-orange)
![Plataforma](https://img.shields.io/badge/plataforma-Fire%20TV%20%7C%20Android%20TV-blue)
![Lenguaje](https://img.shields.io/badge/lenguaje-Kotlin-purple)
![ONVIF](https://img.shields.io/badge/ONVIF-Profile%20S-green)

---

## 🤔 El problema

La mayoría de las apps gratuitas para ver cámaras limitan cuántas puedes ver al mismo tiempo (normalmente 3 o 4), y muchas apps de fabricantes mandan el video por la nube. Para una casa o un negocio pequeño que quiere un monitor fijo en la tele, eso significa pagar por versiones premium o depender de internet solo para ver cámaras que están a unos metros.

## 💡 La solución

**Fire TV Camera Viewer** convierte un Fire TV (o cualquier dispositivo Android TV) en un monitor de seguridad dedicado que funciona con **cualquier cámara ONVIF Profile S**, sin importar la marca:

- 🔑 Solo escribes la **dirección IP, el usuario y la contraseña** de la cámara (los que configuraste en la app del fabricante). La app obtiene **sola, por ONVIF**, las URLs del video: nunca escribes una URL RTSP (salvo en un modo avanzado opcional).
- 🏠 Recibe el video **directo de las cámaras por la red local** usando RTSP.
- ♾️ Muestra **cualquier número de cámaras** en un mosaico automático.
- 🎮 Se maneja **completamente con el control remoto de la tele**, sin necesidad de celular ni computadora.
- 🔒 **No guarda nada**: ni grabaciones ni subidas a la nube. La grabación se queda en la app de cada cámara o en su tarjeta microSD.

## ✨ Funciones

| Función | Historia | Estado |
|---|---|---|
| 🧪 Prueba de ONVIF con cámaras reales | SPIKE-01 · v0.1 | 🔲 Planeada |
| ➕ Agregar / editar / eliminar cámaras solo con IP, usuario y contraseña (configuración automática por ONVIF) | US-01 · v0.1 | 🔲 Planeada |
| 📹 Ver una cámara en vivo (RTSP) | US-02 · v0.1 | 🔲 Planeada |
| 🔳 Mosaico automático de cámaras (2×2, 3×3, 4×4…) | US-03 · v0.2 | 🔲 Planeada |
| 💾 Configuración de cámaras guardada en el dispositivo | US-05 · v0.2 | 🔲 Planeada |
| 🖥️ Pantalla completa con el control remoto (D-pad) | US-04 · v0.3 | 🔲 Planeada |
| 🔄 Reconexión automática cuando una cámara se cae | US-06 · v0.3 | 🔲 Planeada |
| 🔍 Búsqueda automática de cámaras en la red (WS-Discovery) | US-07 · v1.0 | 🔲 Planeada |
| ⚡ Inicio automático al encender la tele | US-08 · v1.0 | 🔲 Planeada |
| 🔐 PIN para proteger los ajustes | US-09 · Backlog | 💭 Idea |
| 📤 Exportar / importar configuración | US-10 · Backlog | 💭 Idea |
| ℹ️ Pantalla "Acerca de / Soporte" | US-11 · Backlog | 💭 Idea |

📋 Consulta [USER_STORIES.md](USER_STORIES.md#es) para ver todas las historias de usuario con sus criterios de aceptación.

## ⚙️ Cómo funciona

Al agregar una cámara, la app se comunica con ella por **ONVIF** (SOAP sobre HTTP) para descubrir sus streams de video, y luego los reproduce por **RTSP**:

1. 🕒 **GetSystemDateAndTime**: lee el reloj de la cámara para que la hora de la autenticación coincida con la de la cámara.
2. 🔑 **Autenticación WS-Security UsernameToken**: cada petición se autentica con el usuario y la contraseña (digest de la contraseña + nonce + hora).
3. 🎞️ **GetProfiles**: obtiene los perfiles de la cámara: alta resolución (*main stream*) y baja resolución (*sub stream*).
4. 🔗 **GetStreamUri**: pide la URL RTSP de cada perfil.
5. ▶️ **Reproducción RTSP**: el mosaico reproduce el *sub stream*; la pantalla completa, el *main stream*.

```
   Fire TV Camera Viewer                              Cámara ONVIF
   (IP + usuario + contraseña)            (puerto ONVIF: 80, 8000, 8080, 8899, 2020)
            │                                               │
            │  1. GetSystemDateAndTime ───────────────────▶ │
            │  ◀────────────────── reloj de la cámara (UTC) │
            │                                               │
            │  2. WS-Security UsernameToken                 │
            │     (digest de nonce + hora + contraseña)     │
            │                                               │
            │  3. GetProfiles ────────────────────────────▶ │
            │  ◀──────── perfil main (alta) + sub (baja)    │
            │                                               │
            │  4. GetStreamUri (cada perfil) ─────────────▶ │
            │  ◀──────────────── URLs rtsp://… main y sub   │
            │                                               │
            │  5. Reproducción RTSP (puerto 554) ◀═════════ │
            ▼
   Mosaico ── sub stream (baja res.)
   Pantalla completa ── main stream (alta res.) ──▶ Tele

               Todo se queda dentro de la red local.
```

🚀 **Estrategia de rendimiento:** el hardware de una tele solo puede decodificar pocos videos a la vez. El mosaico usa el *sub stream* de baja resolución de cada cámara, y solo la cámara abierta en pantalla completa cambia al *main stream* de alta resolución.

## 🛠️ Tecnologías

- 🟣 **Kotlin**: app para Android TV / Fire OS
- 🎨 **Jetpack Compose for TV**: interfaz pensada para el control remoto
- 📡 **ONVIF (SOAP sobre HTTP)**: obtiene los perfiles y las URLs RTSP de la cámara
- 🔍 **WS-Discovery**: encuentra las cámaras ONVIF en la red local
- ▶️ **LibVLC / Media3 ExoPlayer**: reproducción RTSP
- 🗄️ **Room**: almacenamiento local de la configuración
- 🔐 **Android Keystore**: cifrado de las contraseñas de las cámaras
- 🧱 **MVVM + Coroutines / Flow**: arquitectura

## 📷 Cámaras compatibles

✅ **Cualquier cámara ONVIF Profile S.** No necesitas saber su URL RTSP: la app se la pide a la cámara.

Marcas de ejemplo:

| Marca | Qué configurar en la app del fabricante |
|---|---|
| Steren | Activa **ONVIF** en la app *Steren Home* y define su contraseña. |
| TP-Link Tapo | Crea una **cuenta de cámara** en la app Tapo (Ajustes de la cámara → Configuración avanzada → Cuenta de la cámara). ⚠️ Solo modelos sin batería. |
| Imou | Usa el usuario y la contraseña del dispositivo; el soporte de ONVIF depende del modelo y del firmware. |
| Hikvision | Verifica que **ONVIF** esté activado y usa un usuario con acceso a ONVIF. |
| Dahua | Verifica que **ONVIF** esté activado y usa el usuario y la contraseña del dispositivo. |

> ⚠️ **Puerto ONVIF:** cambia según la marca (valores comunes: **80, 8000, 8080, 8899, 2020**). Si lo dejas vacío, la app prueba estos puertos automáticamente.
>
> 🛠️ **¿Cámara sin ONVIF?** Usa el **modo avanzado** opcional para escribir una URL RTSP a mano.

🧪 Las cámaras probadas por el proyecto se registran en [docs/compatibility.md](docs/compatibility.md#es).

## 🚀 Cómo empezar

### 📦 Requisitos
- 💻 **VS Code** con estas extensiones:
  - Kotlin
  - Gradle for Java
  - Claude Code
- ☕ **JDK 21**, con `JAVA_HOME` apuntando a él
- 🤖 **Android SDK** con **platform-tools** (`adb`)
- 📺 Un Fire TV (Fire OS 7+) o dispositivo Android TV en la misma red que las cámaras
- 📷 Una o más cámaras ONVIF Profile S

Verifica que todo esté listo:
```bash
java -version     # debe mostrar la versión 21
echo $JAVA_HOME   # PowerShell: echo $env:JAVA_HOME
adb version
```

### 🔨 Compilar
```bash
git clone https://github.com/maesem617-rgb/Camara-viewer.git
cd Camara-viewer
./gradlew assembleDebug
```

### 📲 Instalar en el Fire TV
1. En el Fire TV: **Configuración → Mi Fire TV → Opciones para desarrolladores** → activa **Depuración ADB**.
2. Busca la IP del Fire TV: **Configuración → Mi Fire TV → Acerca de → Red**.
3. Desde tu computadora, conéctate con `adb` e instala:
   ```bash
   adb connect <IP_DEL_FIRE_TV>:5555
   ./gradlew installDebug
   ```
   💡 Alternativa: `adb install app/build/outputs/apk/debug/app-debug.apk`

## 🌿 Flujo de desarrollo

- 🔒 `main` está **protegida**: nadie hace push directo a ella.
- 🌱 **Una rama por historia**, con el nombre `feature/us-XX-descripcion-corta` (por ejemplo `feature/us-01-add-camera`).
- 🔀 Todo cambio entra por un **Pull Request** cuya descripción incluye `Closes #N` (el número del issue de la historia), para que el issue se cierre solo al hacer merge.

## 🔒 Privacidad y seguridad

- 🏠 El video nunca sale de la red local.
- 🚫 Sin analíticas, sin cuentas y sin servidores externos.
- 🔐 Las credenciales de las cámaras se guardan cifradas en el dispositivo y **nunca** se suben a este repositorio.
- ⚠️ RTSP no va cifrado; úsalo solo en una red Wi-Fi de confianza y protegida con contraseña.

## 🗺️ Hoja de ruta

- 🎯 **v0.1**: prueba de ONVIF con cámaras reales + agregar una cámara (IP, usuario, contraseña) + ver una cámara
- 🔳 **v0.2**: mosaico de cámaras + configuración guardada
- 🎮 **v0.3**: pantalla completa con el control remoto + reconexión automática
- 🏁 **v1.0**: búsqueda automática de cámaras (WS-Discovery) + inicio automático
- 💭 **Backlog** (después de v1.0): PIN para ajustes, exportar / importar configuración, pantalla "Acerca de / Soporte"

## 👨‍💻 Autor

**Martin Enrique Ortiz Maese**: Ingeniería en Sistemas Computacionales, Instituto Tecnológico de Delicias (TecNM)

## 📄 Licencia

Este proyecto está bajo la Licencia MIT; consulta [LICENSE](LICENSE) para más detalles.

---

⬆️ [Back to top / Volver arriba](#en)
