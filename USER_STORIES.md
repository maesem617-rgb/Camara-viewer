# 📋 User Stories / Historias de usuario

🌐 [🇺🇸 English](#en) | [🇲🇽 Español](#es)

---

<a id="en"></a>
# 🇺🇸 English

Each story maps to one GitHub Issue. Copy the title as the issue title and the rest as the body.

🏷️ Suggested labels: `user-story` (or `spike` for technical research), plus a priority:
- 🔴 `P1` — must-have
- 🟡 `P2` — important
- 🟢 `P3` — nice-to-have

| # | Story | Milestone | Priority |
|---|---|---|---|
| SPIKE-01 | 🧪 Test ONVIF with real cameras | v0.1 | 🔴 P1 |
| US-01 | ➕ Add a camera (IP, username and password) | v0.1 | 🔴 P1 |
| US-02 | 📹 View a single camera | v0.1 | 🔴 P1 |
| US-03 | 🔳 Multi-camera grid | v0.2 | 🔴 P1 |
| US-05 | 💾 Save the configuration | v0.2 | 🔴 P1 |
| US-04 | 🎮 Full screen with the remote | v0.3 | 🔴 P1 |
| US-06 | 🔄 Automatic reconnection | v0.3 | 🟡 P2 |
| US-07 | 🔍 Automatic camera search (WS-Discovery) | v1.0 | 🟡 P2 |
| US-08 | ⚡ Auto-start on boot | v1.0 | 🟢 P3 |
| US-09 | 🔐 PIN for settings | Backlog | 🟢 P3 |
| US-10 | 📤 Export / import configuration | Backlog | 🟢 P3 |
| US-11 | ℹ️ "About / Support" screen | Backlog | 🟢 P3 |

🗺️ **Milestones:** v0.1 → SPIKE-01, US-01, US-02 · v0.2 → US-03, US-05 · v0.3 → US-04, US-06 · v1.0 → US-07, US-08 · Backlog (after v1.0) → US-09, US-10, US-11

---

## 🧪 SPIKE-01 · Test ONVIF with real cameras
🏁 **Milestone:** v0.1 · 🔴 **Priority:** P1

**As a** developer, **I want** to check the ONVIF connection with my real cameras, **so that** I can validate the flow before building the app.

✅ **Acceptance criteria**
- [ ] Get `GetProfiles` and `GetStreamUri` responses from at least one camera.
- [ ] Document the brand, model, ONVIF port and whether it has a sub stream.
- [ ] Play the obtained RTSP URL in VLC.
- [ ] Record the results in [docs/compatibility.md](docs/compatibility.md#en) — **without** passwords or IP addresses.

---

## ➕ US-01 · Add a camera (IP, username and password)
🏁 **Milestone:** v0.1 · 🔴 **Priority:** P1

**As a** user, **I want** to add a camera by entering only its IP address, username and password (the ones I set up in the manufacturer's app), **so that** the app can find its video by itself and I never have to type an RTSP URL.

✅ **Acceptance criteria**
- [ ] A form with fields: name, IP address, username, password and an optional ONVIF port.
- [ ] The IP address format is validated before saving.
- [ ] If no port is given, the app automatically tries 80, 8000, 8080, 8899 and 2020.
- [ ] The app gets the profiles and RTSP URLs via ONVIF (`GetProfiles` / `GetStreamUri`) and stores them with the camera.
- [ ] A "Test connection" button shows clear messages: success, wrong username or password, camera without ONVIF, or camera not found.
- [ ] I can edit and delete an existing camera.
- [ ] An "Advanced mode" lets me type an RTSP URL manually for cameras without ONVIF.
- [ ] Everything can be done with the TV remote and on-screen keyboard.
- [ ] The app declares the `INTERNET` permission in `AndroidManifest.xml` (without it, neither ONVIF nor RTSP can connect).
- [ ] A `network_security_config` allows cleartext HTTP, because ONVIF uses `http://` and Android blocks that traffic by default (targetSdk 28+). The app only communicates with devices on the local network.

---

## 📹 US-02 · View a single camera
🏁 **Milestone:** v0.1 · 🔴 **Priority:** P1

**As a** user, **I want** to see the live video of one camera on the TV, **so that** I can check what is happening in that area.

✅ **Acceptance criteria**
- [ ] The app plays the RTSP URL obtained via ONVIF in US-01 (or the manual URL from advanced mode).
- [ ] Video starts in less than 5 seconds on a normal home network.
- [ ] If the camera can't be reached, a clear message is shown instead of a black screen.
- [ ] The camera name is shown on screen.

---

## 🔳 US-03 · Multi-camera grid
🏁 **Milestone:** v0.2 · 🔴 **Priority:** P1

**As a** user, **I want** to see all my cameras at the same time in a grid, **so that** I can watch the whole place at a glance.

✅ **Acceptance criteria**
- [ ] The grid layout adjusts automatically to the number of cameras (1, 2×2, 3×3, 4×4…).
- [ ] There is no limit on the number of cameras.
- [ ] Each tile uses the camera's low-resolution sub stream (from its ONVIF low-res profile; if the camera only has one profile, that one is used).
- [ ] Each tile shows the camera name.
- [ ] A camera that fails shows "No connection" without affecting the others.

---

## 🎮 US-04 · Full screen with the remote
🏁 **Milestone:** v0.3 · 🔴 **Priority:** P1

**As a** user, **I want** to move between cameras with the remote and open one in full screen, **so that** I can see details without a phone or computer.

✅ **Acceptance criteria**
- [ ] The D-pad moves the focus between grid tiles, and the focused tile is clearly highlighted.
- [ ] Pressing OK/Select opens that camera in full screen using the high-resolution main stream (from its ONVIF high-res profile).
- [ ] Pressing Back returns to the grid.
- [ ] Left/Right in full screen switches to the previous/next camera.

---

## 💾 US-05 · Save the configuration
🏁 **Milestone:** v0.2 · 🔴 **Priority:** P1

**As a** user, **I want** the app to remember my cameras, **so that** I don't have to enter them again every time I open it.

✅ **Acceptance criteria**
- [ ] Cameras (including their ONVIF port and the main/sub stream URLs) are stored locally on the device (Room database).
- [ ] Passwords are stored encrypted (Android Keystore), never in plain text.
- [ ] The configuration persists after closing the app and restarting the Fire TV.
- [ ] I can change the order in which cameras appear in the grid.
- [ ] Automatic backup is disabled (`android:allowBackup="false"`, and `dataExtractionRules` excludes the data on Android 12+), because Keystore keys are never backed up and restored passwords could not be decrypted.

---

## 🔄 US-06 · Automatic reconnection
🏁 **Milestone:** v0.3 · 🟡 **Priority:** P2

**As a** user, **I want** a camera that loses connection to reconnect by itself, **so that** the monitor keeps working without anyone touching it.

✅ **Acceptance criteria**
- [ ] When a stream (main or sub) drops, the tile shows "Reconnecting…".
- [ ] The app retries with increasing wait times (e.g. 2 s, 5 s, 10 s, then every 30 s).
- [ ] When the camera is back, the video resumes automatically.
- [ ] A camera reconnecting doesn't freeze or slow down the other tiles.

---

## 🔍 US-07 · Automatic camera search (WS-Discovery)
🏁 **Milestone:** v1.0 · 🟡 **Priority:** P2

**As a** user, **I want** the app to find the cameras on my network automatically, **so that** I don't have to look up each IP address and ONVIF port.

✅ **Acceptance criteria**
- [ ] A "Search cameras" button sends a WS-Discovery probe on the local network.
- [ ] Found cameras are listed with their IP and model (if available).
- [ ] Selecting one opens the "Add camera" form (US-01) with the IP and ONVIF port already filled in; I only enter the username and password.
- [ ] Cameras already added are marked as such in the list.

---

## ⚡ US-08 · Auto-start on boot
🏁 **Milestone:** v1.0 · 🟢 **Priority:** P3

**As a** user, **I want** the app to open automatically when the Fire TV turns on, **so that** the TV works as a dedicated camera monitor.

✅ **Acceptance criteria**
- [ ] A setting turns auto-start on or off (off by default).
- [ ] When enabled, the app opens the grid after the Fire TV boots.
- [ ] The screen doesn't go to sleep or show the screensaver while the grid is visible.

---

## 🔐 US-09 · PIN for settings
🏁 **Milestone:** Backlog (after v1.0) · 🟢 **Priority:** P3

**As a** user, **I want** to protect the settings with a PIN, **so that** nobody deletes or changes the cameras by accident.

✅ **Acceptance criteria**
- [ ] A setting turns the PIN on or off (off by default).
- [ ] When enabled, adding, editing or deleting cameras and changing settings asks for the PIN.
- [ ] Watching the grid and full screen never asks for the PIN.
- [ ] The PIN is entered with the remote and stored securely on the device.

---

## 📤 US-10 · Export / import configuration
🏁 **Milestone:** Backlog (after v1.0) · 🟢 **Priority:** P3

**As a** user, **I want** to export the camera configuration and import it on another TV, **so that** I can set up several TVs quickly.

✅ **Acceptance criteria**
- [ ] I can export the list of cameras to a file.
- [ ] I can import that file on another device, and the cameras appear ready to use.
- [ ] Passwords are never exported in plain text (they are left out or protected).
- [ ] Importing shows how many cameras were added and doesn't duplicate existing ones.

---

## ℹ️ US-11 · "About / Support" screen
🏁 **Milestone:** Backlog (after v1.0) · 🟢 **Priority:** P3

**As a** user, **I want** an "About / Support" screen with contact details, **so that** I know who to ask for help.

✅ **Acceptance criteria**
- [ ] The screen shows the app name and version.
- [ ] It shows support contact details.
- [ ] It can be opened and closed with the remote.

---
---

<a id="es"></a>
# 🇲🇽 Español

Cada historia corresponde a un Issue de GitHub. Copia el título como título del issue y el resto como el cuerpo.

🏷️ Etiquetas sugeridas: `user-story` (o `spike` para investigación técnica), más una prioridad:
- 🔴 `P1`: indispensable
- 🟡 `P2`: importante
- 🟢 `P3`: deseable

| # | Historia | Versión | Prioridad |
|---|---|---|---|
| SPIKE-01 | 🧪 Probar ONVIF con cámaras reales | v0.1 | 🔴 P1 |
| US-01 | ➕ Agregar una cámara (IP, usuario y contraseña) | v0.1 | 🔴 P1 |
| US-02 | 📹 Ver una cámara | v0.1 | 🔴 P1 |
| US-03 | 🔳 Mosaico de cámaras | v0.2 | 🔴 P1 |
| US-05 | 💾 Guardar la configuración | v0.2 | 🔴 P1 |
| US-04 | 🎮 Pantalla completa con el control | v0.3 | 🔴 P1 |
| US-06 | 🔄 Reconexión automática | v0.3 | 🟡 P2 |
| US-07 | 🔍 Búsqueda automática de cámaras (WS-Discovery) | v1.0 | 🟡 P2 |
| US-08 | ⚡ Inicio automático al encender | v1.0 | 🟢 P3 |
| US-09 | 🔐 PIN para ajustes | Backlog | 🟢 P3 |
| US-10 | 📤 Exportar / importar configuración | Backlog | 🟢 P3 |
| US-11 | ℹ️ Pantalla "Acerca de / Soporte" | Backlog | 🟢 P3 |

🗺️ **Versiones:** v0.1 → SPIKE-01, US-01, US-02 · v0.2 → US-03, US-05 · v0.3 → US-04, US-06 · v1.0 → US-07, US-08 · Backlog (después de v1.0) → US-09, US-10, US-11

---

## 🧪 SPIKE-01 · Probar ONVIF con cámaras reales
🏁 **Versión:** v0.1 · 🔴 **Prioridad:** P1

**Como** desarrollador, **quiero** comprobar la conexión ONVIF con mis cámaras reales, **para** validar el flujo antes de construir la app.

✅ **Criterios de aceptación**
- [ ] Obtener las respuestas de `GetProfiles` y `GetStreamUri` de al menos una cámara.
- [ ] Documentar la marca, el modelo, el puerto ONVIF y si tiene sub stream.
- [ ] Reproducir en VLC la URL RTSP obtenida.
- [ ] Registrar los resultados en [docs/compatibility.md](docs/compatibility.md#es), **sin** contraseñas ni direcciones IP.

---

## ➕ US-01 · Agregar una cámara (IP, usuario y contraseña)
🏁 **Versión:** v0.1 · 🔴 **Prioridad:** P1

**Como** usuario, **quiero** agregar una cámara escribiendo solo su dirección IP, usuario y contraseña (los que configuré en la app del fabricante), **para que** la app encuentre sola su video y yo nunca tenga que escribir una URL RTSP.

✅ **Criterios de aceptación**
- [ ] Un formulario con los campos: nombre, dirección IP, usuario, contraseña y un puerto ONVIF opcional.
- [ ] El formato de la IP se valida antes de guardar.
- [ ] Si no se escribe el puerto, la app prueba automáticamente 80, 8000, 8080, 8899 y 2020.
- [ ] La app obtiene los perfiles y las URLs RTSP por ONVIF (`GetProfiles` / `GetStreamUri`) y los guarda con la cámara.
- [ ] Un botón "Probar conexión" muestra mensajes claros: conexión correcta, usuario o contraseña incorrectos, cámara sin ONVIF o no se encontró la cámara.
- [ ] Puedo editar y eliminar una cámara ya agregada.
- [ ] Un "Modo avanzado" me permite escribir una URL RTSP a mano para cámaras sin ONVIF.
- [ ] Todo se puede hacer con el control remoto y el teclado en pantalla.
- [ ] La app declara el permiso `INTERNET` en `AndroidManifest.xml` (sin él no se pueden conectar ni ONVIF ni RTSP).
- [ ] Un `network_security_config` permite HTTP sin cifrar, porque ONVIF usa `http://` y Android bloquea ese tráfico por defecto (targetSdk 28+). La app solo se comunica con dispositivos de la red local.

---

## 📹 US-02 · Ver una cámara
🏁 **Versión:** v0.1 · 🔴 **Prioridad:** P1

**Como** usuario, **quiero** ver el video en vivo de una cámara en la tele, **para** revisar qué está pasando en esa zona.

✅ **Criterios de aceptación**
- [ ] La app reproduce la URL RTSP obtenida por ONVIF en US-01 (o la URL manual del modo avanzado).
- [ ] El video arranca en menos de 5 segundos en una red doméstica normal.
- [ ] Si no se puede conectar con la cámara, aparece un mensaje claro en lugar de una pantalla negra.
- [ ] El nombre de la cámara se muestra en pantalla.

---

## 🔳 US-03 · Mosaico de cámaras
🏁 **Versión:** v0.2 · 🔴 **Prioridad:** P1

**Como** usuario, **quiero** ver todas mis cámaras al mismo tiempo en un mosaico, **para** vigilar todo el lugar de un vistazo.

✅ **Criterios de aceptación**
- [ ] El mosaico se acomoda solo según el número de cámaras (1, 2×2, 3×3, 4×4…).
- [ ] No hay límite en el número de cámaras.
- [ ] Cada recuadro usa el sub stream de baja resolución de la cámara (de su perfil ONVIF de baja resolución; si la cámara solo tiene un perfil, se usa ese).
- [ ] Cada recuadro muestra el nombre de la cámara.
- [ ] Una cámara que falla muestra "Sin conexión" sin afectar a las demás.

---

## 🎮 US-04 · Pantalla completa con el control
🏁 **Versión:** v0.3 · 🔴 **Prioridad:** P1

**Como** usuario, **quiero** moverme entre las cámaras con el control remoto y abrir una en pantalla completa, **para** ver detalles sin usar un celular ni una computadora.

✅ **Criterios de aceptación**
- [ ] Las flechas del control mueven el foco entre los recuadros, y el recuadro seleccionado se resalta claramente.
- [ ] Al presionar OK/Seleccionar, esa cámara se abre en pantalla completa con el main stream de alta resolución (de su perfil ONVIF de alta resolución).
- [ ] Al presionar Atrás, se regresa al mosaico.
- [ ] En pantalla completa, Izquierda/Derecha cambia a la cámara anterior/siguiente.

---

## 💾 US-05 · Guardar la configuración
🏁 **Versión:** v0.2 · 🔴 **Prioridad:** P1

**Como** usuario, **quiero** que la app recuerde mis cámaras, **para** no tener que volver a escribirlas cada vez que la abro.

✅ **Criterios de aceptación**
- [ ] Las cámaras (incluidos su puerto ONVIF y las URLs del main y sub stream) se guardan localmente en el dispositivo (base de datos Room).
- [ ] Las contraseñas se guardan cifradas (Android Keystore), nunca en texto plano.
- [ ] La configuración se mantiene después de cerrar la app y de reiniciar el Fire TV.
- [ ] Puedo cambiar el orden en que aparecen las cámaras en el mosaico.
- [ ] El respaldo automático está desactivado (`android:allowBackup="false"`, y `dataExtractionRules` excluye los datos en Android 12+), porque las llaves del Keystore nunca se respaldan y las contraseñas restauradas no se podrían descifrar.

---

## 🔄 US-06 · Reconexión automática
🏁 **Versión:** v0.3 · 🟡 **Prioridad:** P2

**Como** usuario, **quiero** que una cámara que pierde la conexión se reconecte sola, **para que** el monitor siga funcionando sin que nadie lo toque.

✅ **Criterios de aceptación**
- [ ] Cuando un stream (main o sub) se cae, el recuadro muestra "Reconectando…".
- [ ] La app reintenta con esperas cada vez más largas (por ejemplo 2 s, 5 s, 10 s y luego cada 30 s).
- [ ] Cuando la cámara vuelve, el video se reanuda automáticamente.
- [ ] Una cámara reconectándose no congela ni hace lentos a los demás recuadros.

---

## 🔍 US-07 · Búsqueda automática de cámaras (WS-Discovery)
🏁 **Versión:** v1.0 · 🟡 **Prioridad:** P2

**Como** usuario, **quiero** que la app encuentre sola las cámaras de mi red, **para** no tener que buscar la IP ni el puerto ONVIF de cada una.

✅ **Criterios de aceptación**
- [ ] Un botón "Buscar cámaras" envía una búsqueda WS-Discovery en la red local.
- [ ] Las cámaras encontradas se muestran en una lista con su IP y modelo (si está disponible).
- [ ] Al elegir una, se abre el formulario de "Agregar cámara" (US-01) con la IP y el puerto ONVIF ya escritos; solo escribo el usuario y la contraseña.
- [ ] Las cámaras que ya están agregadas aparecen marcadas en la lista.

---

## ⚡ US-08 · Inicio automático al encender
🏁 **Versión:** v1.0 · 🟢 **Prioridad:** P3

**Como** usuario, **quiero** que la app se abra sola al encender el Fire TV, **para que** la tele funcione como un monitor de cámaras dedicado.

✅ **Criterios de aceptación**
- [ ] Una opción en ajustes activa o desactiva el inicio automático (desactivado por defecto).
- [ ] Cuando está activado, la app abre el mosaico después de que el Fire TV arranca.
- [ ] La pantalla no se apaga ni muestra el protector de pantalla mientras el mosaico está visible.

---

## 🔐 US-09 · PIN para ajustes
🏁 **Versión:** Backlog (después de v1.0) · 🟢 **Prioridad:** P3

**Como** usuario, **quiero** proteger los ajustes con un PIN, **para que** nadie borre ni cambie las cámaras sin querer.

✅ **Criterios de aceptación**
- [ ] Una opción en ajustes activa o desactiva el PIN (desactivado por defecto).
- [ ] Cuando está activado, agregar, editar o eliminar cámaras y cambiar ajustes pide el PIN.
- [ ] Ver el mosaico y la pantalla completa nunca pide el PIN.
- [ ] El PIN se escribe con el control remoto y se guarda de forma segura en el dispositivo.

---

## 📤 US-10 · Exportar / importar configuración
🏁 **Versión:** Backlog (después de v1.0) · 🟢 **Prioridad:** P3

**Como** usuario, **quiero** exportar la configuración de las cámaras e importarla en otra tele, **para** instalar varias teles rápido.

✅ **Criterios de aceptación**
- [ ] Puedo exportar la lista de cámaras a un archivo.
- [ ] Puedo importar ese archivo en otro dispositivo, y las cámaras aparecen listas para usarse.
- [ ] Las contraseñas nunca se exportan en texto plano (se omiten o van protegidas).
- [ ] Al importar se muestra cuántas cámaras se agregaron y no se duplican las que ya existen.

---

## ℹ️ US-11 · Pantalla "Acerca de / Soporte"
🏁 **Versión:** Backlog (después de v1.0) · 🟢 **Prioridad:** P3

**Como** usuario, **quiero** una pantalla "Acerca de / Soporte" con datos de contacto, **para** saber a quién pedir ayuda.

✅ **Criterios de aceptación**
- [ ] La pantalla muestra el nombre y la versión de la app.
- [ ] Muestra los datos de contacto de soporte.
- [ ] Se puede abrir y cerrar con el control remoto.

---

⬆️ [Back to top / Volver arriba](#en)
