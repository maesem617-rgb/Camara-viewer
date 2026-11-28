# 📋 User Stories / Historias de usuario

🌐 [🇺🇸 English](#en) | [🇲🇽 Español](#es)

---

<a id="en"></a>
# 🇺🇸 English

Each story maps to one GitHub Issue. Copy the title as the issue title and the rest as the body.

🏷️ Suggested labels: `user-story`, plus a priority:
- 🔴 `P1` — must-have
- 🟡 `P2` — important
- 🟢 `P3` — nice-to-have

| # | Story | Milestone | Priority |
|---|---|---|---|
| US-01 | ➕ Add a camera | v0.2 | 🔴 P1 |
| US-02 | 📹 View a single camera | v0.1 | 🔴 P1 |
| US-03 | 🔳 Multi-camera grid | v0.2 | 🔴 P1 |
| US-04 | 🎮 Full screen with the remote | v0.3 | 🔴 P1 |
| US-05 | 💾 Save the configuration | v0.2 | 🔴 P1 |
| US-06 | 🔄 Automatic reconnection | v0.3 | 🟡 P2 |
| US-07 | 🔍 ONVIF auto-discovery | v1.0 | 🟡 P2 |
| US-08 | ⚡ Auto-start on boot | v1.0 | 🟢 P3 |

---

## ➕ US-01 · Add a camera
🏁 **Milestone:** v0.2 · 🔴 **Priority:** P1

**As a** user, **I want** to add a camera by entering its name, IP address, username and password, **so that** the app knows which cameras to show.

✅ **Acceptance criteria**
- [ ] A form with fields: name, IP address, port (default 554), username, password.
- [ ] All fields can be filled using the TV remote and on-screen keyboard.
- [ ] The IP address format is validated before saving.
- [ ] A "Test connection" button tries to open the stream and shows success or the error.
- [ ] I can edit and delete an existing camera.

---

## 📹 US-02 · View a single camera
🏁 **Milestone:** v0.1 · 🔴 **Priority:** P1

**As a** user, **I want** to see the live video of one camera on the TV, **so that** I can check what is happening in that area.

✅ **Acceptance criteria**
- [ ] The app plays the camera's RTSP stream.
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
- [ ] Each tile uses the camera's low-resolution sub stream.
- [ ] Each tile shows the camera name.
- [ ] A camera that fails shows "No connection" without affecting the others.

---

## 🎮 US-04 · Full screen with the remote
🏁 **Milestone:** v0.3 · 🔴 **Priority:** P1

**As a** user, **I want** to move between cameras with the remote and open one in full screen, **so that** I can see details without a phone or computer.

✅ **Acceptance criteria**
- [ ] The D-pad moves the focus between grid tiles, and the focused tile is clearly highlighted.
- [ ] Pressing OK/Select opens that camera in full screen using the high-resolution main stream.
- [ ] Pressing Back returns to the grid.
- [ ] Left/Right in full screen switches to the previous/next camera.

---

## 💾 US-05 · Save the configuration
🏁 **Milestone:** v0.2 · 🔴 **Priority:** P1

**As a** user, **I want** the app to remember my cameras, **so that** I don't have to enter them again every time I open it.

✅ **Acceptance criteria**
- [ ] Cameras are stored locally on the device (Room database).
- [ ] Passwords are stored encrypted (Android Keystore), never in plain text.
- [ ] The configuration persists after closing the app and restarting the Fire TV.
- [ ] I can change the order in which cameras appear in the grid.

---

## 🔄 US-06 · Automatic reconnection
🏁 **Milestone:** v0.3 · 🟡 **Priority:** P2

**As a** user, **I want** a camera that loses connection to reconnect by itself, **so that** the monitor keeps working without anyone touching it.

✅ **Acceptance criteria**
- [ ] When a stream drops, the tile shows "Reconnecting…".
- [ ] The app retries with increasing wait times (e.g. 2 s, 5 s, 10 s, then every 30 s).
- [ ] When the camera is back, the video resumes automatically.
- [ ] A camera reconnecting doesn't freeze or slow down the other tiles.

---

## 🔍 US-07 · ONVIF auto-discovery
🏁 **Milestone:** v1.0 · 🟡 **Priority:** P2

**As a** user, **I want** the app to find the cameras on my network automatically, **so that** I don't have to look up each IP address.

✅ **Acceptance criteria**
- [ ] A "Search cameras" button sends a WS-Discovery probe on the local network.
- [ ] Found cameras are listed with their IP and model (if available).
- [ ] Selecting one opens the "Add camera" form with the IP already filled in.
- [ ] After entering the credentials, the app gets the stream URLs via ONVIF (GetProfiles / GetStreamUri).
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
---

<a id="es"></a>
# 🇲🇽 Español

Cada historia corresponde a un Issue de GitHub. Copia el título como título del issue y el resto como el cuerpo.

🏷️ Etiquetas sugeridas: `user-story`, más una prioridad:
- 🔴 `P1`: indispensable
- 🟡 `P2`: importante
- 🟢 `P3`: deseable

| # | Historia | Versión | Prioridad |
|---|---|---|---|
| US-01 | ➕ Agregar una cámara | v0.2 | 🔴 P1 |
| US-02 | 📹 Ver una cámara | v0.1 | 🔴 P1 |
| US-03 | 🔳 Mosaico de cámaras | v0.2 | 🔴 P1 |
| US-04 | 🎮 Pantalla completa con el control | v0.3 | 🔴 P1 |
| US-05 | 💾 Guardar la configuración | v0.2 | 🔴 P1 |
| US-06 | 🔄 Reconexión automática | v0.3 | 🟡 P2 |
| US-07 | 🔍 Detección automática ONVIF | v1.0 | 🟡 P2 |
| US-08 | ⚡ Inicio automático al encender | v1.0 | 🟢 P3 |

---

## ➕ US-01 · Agregar una cámara
🏁 **Versión:** v0.2 · 🔴 **Prioridad:** P1

**Como** usuario, **quiero** agregar una cámara escribiendo su nombre, dirección IP, usuario y contraseña, **para que** la app sepa qué cámaras mostrar.

✅ **Criterios de aceptación**
- [ ] Un formulario con los campos: nombre, dirección IP, puerto (554 por defecto), usuario y contraseña.
- [ ] Todos los campos se pueden llenar con el control remoto y el teclado en pantalla.
- [ ] El formato de la IP se valida antes de guardar.
- [ ] Un botón "Probar conexión" intenta abrir el stream y muestra si funcionó o cuál fue el error.
- [ ] Puedo editar y eliminar una cámara ya agregada.

---

## 📹 US-02 · Ver una cámara
🏁 **Versión:** v0.1 · 🔴 **Prioridad:** P1

**Como** usuario, **quiero** ver el video en vivo de una cámara en la tele, **para** revisar qué está pasando en esa zona.

✅ **Criterios de aceptación**
- [ ] La app reproduce el stream RTSP de la cámara.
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
- [ ] Cada recuadro usa el sub stream de baja resolución de la cámara.
- [ ] Cada recuadro muestra el nombre de la cámara.
- [ ] Una cámara que falla muestra "Sin conexión" sin afectar a las demás.

---

## 🎮 US-04 · Pantalla completa con el control
🏁 **Versión:** v0.3 · 🔴 **Prioridad:** P1

**Como** usuario, **quiero** moverme entre las cámaras con el control remoto y abrir una en pantalla completa, **para** ver detalles sin usar un celular ni una computadora.

✅ **Criterios de aceptación**
- [ ] Las flechas del control mueven el foco entre los recuadros, y el recuadro seleccionado se resalta claramente.
- [ ] Al presionar OK/Seleccionar, esa cámara se abre en pantalla completa con el main stream de alta resolución.
- [ ] Al presionar Atrás, se regresa al mosaico.
- [ ] En pantalla completa, Izquierda/Derecha cambia a la cámara anterior/siguiente.

---

## 💾 US-05 · Guardar la configuración
🏁 **Versión:** v0.2 · 🔴 **Prioridad:** P1

**Como** usuario, **quiero** que la app recuerde mis cámaras, **para** no tener que volver a escribirlas cada vez que la abro.

✅ **Criterios de aceptación**
- [ ] Las cámaras se guardan localmente en el dispositivo (base de datos Room).
- [ ] Las contraseñas se guardan cifradas (Android Keystore), nunca en texto plano.
- [ ] La configuración se mantiene después de cerrar la app y de reiniciar el Fire TV.
- [ ] Puedo cambiar el orden en que aparecen las cámaras en el mosaico.

---

## 🔄 US-06 · Reconexión automática
🏁 **Versión:** v0.3 · 🟡 **Prioridad:** P2

**Como** usuario, **quiero** que una cámara que pierde la conexión se reconecte sola, **para que** el monitor siga funcionando sin que nadie lo toque.

✅ **Criterios de aceptación**
- [ ] Cuando un stream se cae, el recuadro muestra "Reconectando…".
- [ ] La app reintenta con esperas cada vez más largas (por ejemplo 2 s, 5 s, 10 s y luego cada 30 s).
- [ ] Cuando la cámara vuelve, el video se reanuda automáticamente.
- [ ] Una cámara reconectándose no congela ni hace lentos a los demás recuadros.

---

## 🔍 US-07 · Detección automática ONVIF
🏁 **Versión:** v1.0 · 🟡 **Prioridad:** P2

**Como** usuario, **quiero** que la app encuentre sola las cámaras de mi red, **para** no tener que buscar la IP de cada una.

✅ **Criterios de aceptación**
- [ ] Un botón "Buscar cámaras" envía una búsqueda WS-Discovery en la red local.
- [ ] Las cámaras encontradas se muestran en una lista con su IP y modelo (si está disponible).
- [ ] Al elegir una, se abre el formulario de "Agregar cámara" con la IP ya escrita.
- [ ] Después de escribir las credenciales, la app obtiene las URLs del stream por ONVIF (GetProfiles / GetStreamUri).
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

⬆️ [Back to top / Volver arriba](#en)
