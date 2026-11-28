# 📺 Fire TV Camera Viewer

🌐 [🇺🇸 English](#en) | [🇲🇽 Español](#es)

---

<a id="en"></a>
# 🇺🇸 English

> 🎥 A local-only, multi-camera live viewer for Amazon Fire TV. Watch every IP camera on your network at once on the big screen — no camera limit, no cloud, no account.

![Status](https://img.shields.io/badge/status-in%20development-orange)
![Platform](https://img.shields.io/badge/platform-Fire%20TV%20%7C%20Android%20TV-blue)
![Language](https://img.shields.io/badge/language-Kotlin-purple)

---

## 🤔 The problem

Most free camera viewer apps limit how many cameras you can watch at the same time (often 3 or 4), and many manufacturer apps route video through the cloud. For a home or small business that wants a permanent monitor on a TV, that means paying for upgrades or depending on an internet connection just to see cameras that are a few meters away.

## 💡 The solution

**Fire TV Camera Viewer** turns a Fire TV (or any Android TV device) into a dedicated security monitor:

- 🏠 Streams video **directly from the cameras over the local network** using RTSP / ONVIF.
- ♾️ Shows **any number of cameras** in an automatic grid.
- 🎮 Is **fully controlled with the TV remote** — no phone or computer required.
- 🔒 **Stores nothing**: no recordings, no cloud uploads. Recording stays in each camera's own app or microSD card.

## ✨ Features

| Feature | Status |
|---|---|
| ➕ Add / edit / delete cameras (name, IP, user, password) | 🔲 Planned |
| 📹 Live view of a single camera (RTSP) | 🔲 Planned |
| 🔳 Automatic multi-camera grid (2×2, 3×3, 4×4…) | 🔲 Planned |
| 🖥️ Full-screen view with the remote (D-pad) | 🔲 Planned |
| 💾 Camera configuration saved on the device | 🔲 Planned |
| 🔄 Automatic reconnection when a camera drops | 🔲 Planned |
| 🔍 ONVIF auto-discovery of cameras on the network | 🔲 Planned |
| ⚡ Auto-start when the TV turns on | 🔲 Planned |

📋 See [USER_STORIES.md](USER_STORIES.md#en) for the full backlog with acceptance criteria.

## ⚙️ How it works

```
 ┌──────────────┐   RTSP (sub stream, low res)   ┌──────────────────────┐
 │  IP Camera 1 │ ─────────────────────────────▶ │                      │
 ├──────────────┤                                │   Fire TV Camera     │
 │  IP Camera 2 │ ─────────────────────────────▶ │   Viewer (Fire TV)   │ ──▶ TV
 ├──────────────┤                                │                      │
 │  IP Camera N │ ─────────────────────────────▶ │  Grid ⇄ Full screen  │
 └──────────────┘   RTSP (main stream, on focus) └──────────────────────┘
          ▲                                                 │
          └──────────── ONVIF discovery (WS-Discovery) ─────┘

                 Everything stays inside the local network.
```

🚀 **Performance strategy:** TV hardware can only decode a limited number of video streams at once. The grid uses each camera's low-resolution *sub stream*, and only the camera opened in full screen switches to the high-resolution *main stream*.

## 🛠️ Tech stack

- 🟣 **Kotlin** — Android TV / Fire OS app
- 🎨 **Jetpack Compose for TV** — remote-friendly UI
- ▶️ **LibVLC / Media3 ExoPlayer** — RTSP playback
- 🗄️ **Room** — local storage of camera configuration
- 🔐 **Android Keystore** — encryption of camera passwords
- 🧱 **MVVM + Coroutines / Flow** — architecture

## 📷 Compatible cameras

Any camera that exposes a **local RTSP stream** or supports **ONVIF Profile S** should work. Tested / target models:

| Brand | Models | Main stream | Sub stream |
|---|---|---|---|
| TP-Link Tapo | C100, C200, C310, C500, C320WS | `rtsp://IP:554/stream1` | `rtsp://IP:554/stream2` |

> ⚠️ **Tapo note:** RTSP/ONVIF only works on non-battery models, and requires creating a *camera account* in the Tapo app (Camera settings → Advanced → Camera account).

## 🚀 Getting started

### 📦 Requirements
- Android Studio (latest stable)
- A Fire TV device (Fire OS 7+) or Android TV device on the same network as the cameras
- One or more RTSP/ONVIF cameras

### 🔨 Build
```bash
git clone https://github.com/<your-user>/firetv-camera-viewer.git
cd firetv-camera-viewer
./gradlew assembleDebug
```

### 📲 Install on Fire TV
1. On the Fire TV: **Settings → My Fire TV → Developer options** → enable **ADB debugging**.
2. Find the Fire TV IP: **Settings → My Fire TV → About → Network**.
3. From your computer:
   ```bash
   adb connect <FIRE_TV_IP>:5555
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

## 🔒 Privacy & security

- 🏠 Video never leaves the local network.
- 🚫 No analytics, no accounts, no external servers.
- 🔐 Camera credentials are stored encrypted on the device and **never** committed to this repository.
- ⚠️ RTSP is not encrypted; use it only on a trusted, password-protected Wi-Fi network.

## 🗺️ Roadmap

- 🎯 **v0.1** — View one camera via RTSP
- 🔳 **v0.2** — Add/save cameras + multi-camera grid
- 🎮 **v0.3** — Full-screen navigation with the remote + auto-reconnect
- 🏁 **v1.0** — ONVIF discovery + auto-start on boot

## 👨‍💻 Author

**Martin Enrique Ortiz Maese** — Computer Systems Engineering, Instituto Tecnológico de Delicias (TecNM)

## 📄 License

This project is licensed under the MIT License — see [LICENSE](LICENSE) for details.

---
---

<a id="es"></a>
# 🇲🇽 Español

> 🎥 Visor de cámaras en vivo, solo en red local, para Amazon Fire TV. Mira todas las cámaras IP de tu red al mismo tiempo en la pantalla grande: sin límite de cámaras, sin nube y sin cuentas.

![Estado](https://img.shields.io/badge/estado-en%20desarrollo-orange)
![Plataforma](https://img.shields.io/badge/plataforma-Fire%20TV%20%7C%20Android%20TV-blue)
![Lenguaje](https://img.shields.io/badge/lenguaje-Kotlin-purple)

---

## 🤔 El problema

La mayoría de las apps gratuitas para ver cámaras limitan cuántas puedes ver al mismo tiempo (normalmente 3 o 4), y muchas apps de fabricantes mandan el video por la nube. Para una casa o un negocio pequeño que quiere un monitor fijo en la tele, eso significa pagar por versiones premium o depender de internet solo para ver cámaras que están a unos metros.

## 💡 La solución

**Fire TV Camera Viewer** convierte un Fire TV (o cualquier dispositivo Android TV) en un monitor de seguridad dedicado:

- 🏠 Recibe el video **directo de las cámaras por la red local** usando RTSP / ONVIF.
- ♾️ Muestra **cualquier número de cámaras** en un mosaico automático.
- 🎮 Se maneja **completamente con el control remoto de la tele**, sin necesidad de celular ni computadora.
- 🔒 **No guarda nada**: ni grabaciones ni subidas a la nube. La grabación se queda en la app de cada cámara o en su tarjeta microSD.

## ✨ Funciones

| Función | Estado |
|---|---|
| ➕ Agregar / editar / eliminar cámaras (nombre, IP, usuario, contraseña) | 🔲 Planeada |
| 📹 Ver una cámara en vivo (RTSP) | 🔲 Planeada |
| 🔳 Mosaico automático de cámaras (2×2, 3×3, 4×4…) | 🔲 Planeada |
| 🖥️ Pantalla completa con el control remoto (D-pad) | 🔲 Planeada |
| 💾 Configuración de cámaras guardada en el dispositivo | 🔲 Planeada |
| 🔄 Reconexión automática cuando una cámara se cae | 🔲 Planeada |
| 🔍 Detección automática de cámaras en la red (ONVIF) | 🔲 Planeada |
| ⚡ Inicio automático al encender la tele | 🔲 Planeada |

📋 Consulta [USER_STORIES.md](USER_STORIES.md#es) para ver todas las historias de usuario con sus criterios de aceptación.

## ⚙️ Cómo funciona

```
 ┌──────────────┐  RTSP (sub stream, baja res.)   ┌──────────────────────┐
 │  Cámara IP 1 │ ─────────────────────────────▶ │                      │
 ├──────────────┤                                │   Fire TV Camera     │
 │  Cámara IP 2 │ ─────────────────────────────▶ │   Viewer (Fire TV)   │ ──▶ Tele
 ├──────────────┤                                │                      │
 │  Cámara IP N │ ─────────────────────────────▶ │  Mosaico ⇄ Completa  │
 └──────────────┘  RTSP (main stream, al enfocar) └──────────────────────┘
          ▲                                                 │
          └──────────── Detección ONVIF (WS-Discovery) ─────┘

                 Todo se queda dentro de la red local.
```

🚀 **Estrategia de rendimiento:** el hardware de una tele solo puede decodificar pocos videos a la vez. El mosaico usa el *sub stream* de baja resolución de cada cámara, y solo la cámara abierta en pantalla completa cambia al *main stream* de alta resolución.

## 🛠️ Tecnologías

- 🟣 **Kotlin**: app para Android TV / Fire OS
- 🎨 **Jetpack Compose for TV**: interfaz pensada para el control remoto
- ▶️ **LibVLC / Media3 ExoPlayer**: reproducción RTSP
- 🗄️ **Room**: almacenamiento local de la configuración
- 🔐 **Android Keystore**: cifrado de las contraseñas de las cámaras
- 🧱 **MVVM + Coroutines / Flow**: arquitectura

## 📷 Cámaras compatibles

Debería funcionar cualquier cámara que ofrezca un **stream RTSP local** o soporte **ONVIF Profile S**. Modelos probados / objetivo:

| Marca | Modelos | Main stream | Sub stream |
|---|---|---|---|
| TP-Link Tapo | C100, C200, C310, C500, C320WS | `rtsp://IP:554/stream1` | `rtsp://IP:554/stream2` |

> ⚠️ **Nota sobre Tapo:** RTSP/ONVIF solo funciona en modelos que no son de batería, y requiere crear una *cuenta de cámara* en la app Tapo (Ajustes de la cámara → Configuración avanzada → Cuenta de la cámara).

## 🚀 Cómo empezar

### 📦 Requisitos
- Android Studio (última versión estable)
- Un Fire TV (Fire OS 7+) o dispositivo Android TV en la misma red que las cámaras
- Una o más cámaras con RTSP/ONVIF

### 🔨 Compilar
```bash
git clone https://github.com/<tu-usuario>/firetv-camera-viewer.git
cd firetv-camera-viewer
./gradlew assembleDebug
```

### 📲 Instalar en el Fire TV
1. En el Fire TV: **Configuración → Mi Fire TV → Opciones para desarrolladores** → activa **Depuración ADB**.
2. Busca la IP del Fire TV: **Configuración → Mi Fire TV → Acerca de → Red**.
3. Desde tu computadora:
   ```bash
   adb connect <IP_DEL_FIRE_TV>:5555
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

## 🔒 Privacidad y seguridad

- 🏠 El video nunca sale de la red local.
- 🚫 Sin analíticas, sin cuentas y sin servidores externos.
- 🔐 Las credenciales de las cámaras se guardan cifradas en el dispositivo y **nunca** se suben a este repositorio.
- ⚠️ RTSP no va cifrado; úsalo solo en una red Wi-Fi de confianza y protegida con contraseña.

## 🗺️ Hoja de ruta

- 🎯 **v0.1**: ver una cámara por RTSP
- 🔳 **v0.2**: agregar y guardar cámaras + mosaico
- 🎮 **v0.3**: pantalla completa con el control remoto + reconexión automática
- 🏁 **v1.0**: detección ONVIF + inicio automático

## 👨‍💻 Autor

**Martin Enrique Ortiz Maese**: Ingeniería en Sistemas Computacionales, Instituto Tecnológico de Delicias (TecNM)

## 📄 Licencia

Este proyecto está bajo la Licencia MIT; consulta [LICENSE](LICENSE) para más detalles.

---

⬆️ [Back to top / Volver arriba](#en)
