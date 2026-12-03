# 🎨 Design system / Sistema de diseño — "Graphite & Amber" / "Grafito y ámbar"

🌐 [🇺🇸 English](#en) | [🇲🇽 Español](#es)

---

<a id="en"></a>
# 🇺🇸 English

> 🖼️ Mockups: [Graphite & Amber mockups](https://claude.ai/artifact/NofGaj1tTFUP59GrQY8qaF)

> 📺 The app is used from the couch with a TV remote. Every screen must be readable from **3 m** away and it must **always** be obvious where the focus is.

## 🌑 Theme

**Dark theme only.** There is no light theme: a dark UI keeps the camera video as the brightest thing on screen and does not dazzle in a dark room.

## 🎨 Colors

| Token | Hex | Use |
|---|---|---|
| `Background` | `#0B0E13` | App background |
| `Panel` | `#10141B` | Panels, cards, top bar |
| `Field` | `#141922` | Text fields and secondary buttons |
| `CameraTile` | `#181D25` | Camera tile background (before the video arrives) |
| `BorderSubtle` | `#1E242E` | Dividers, tile outline |
| `Border` | `#262D38` | Chips, icon buttons |
| `BorderStrong` | `#2C3440` | Text fields, secondary buttons |
| `TextPrimary` | `#E8ECF2` | Main text |
| `TextSecondary` | `#9AA4B2` | Secondary text, hints |
| `Accent` | `#F2A93B` | Accent and **focus** (amber) |
| `Live` | `#FF5A5F` | "LIVE" dot |
| `Connected` | `#3DD68C` | Connected / OK |
| `OverlayBackground` | `rgba(8,10,14,0.72)` | Labels over video |
| `OverlayText` | `#F3F5F8` | Text of labels over video |

## 🔤 Typography

| Font | Weights | Use |
|---|---|---|
| **Space Grotesk** | 600–700 | Titles and headings |
| **Inter** | 400–700 | Body text and buttons |
| **JetBrains Mono** | 400–500 | IP addresses and times |

- The fonts are bundled in `app/src/main/res/font` (no internet needed). Their licenses (SIL OFL 1.1) are in [`docs/licenses/`](licenses/).
- **Minimum text size: 16sp.** Nothing smaller, not even hints or labels.

## 🎯 Focus

- The focused element gets a **3dp amber ring** (`#F2A93B`) plus a **soft amber glow** around it.
- A **focused button** has an **amber background with `#0B0E13` text**.
- The focus must **always** be visible: no screen may open without an element focused, and no element may hide its focus state.
- In code: `Modifier.amberFocusRing(...)` / `Modifier.focusRing(...)` in `ui/components/FocusRing.kt`.

## 📏 Readable at 3 m

- Text: **16sp minimum**.
- Buttons and any focusable element: **at least 44dp high** (our buttons use 56dp).
- Leave a safe margin around the screen edges (TV overscan): 48dp horizontally, 24dp vertically.

## 🧩 Components

| Component | File | Look |
|---|---|---|
| Primary button | `ui/components/Buttons.kt` → `PrimaryButton` | Amber background, `#0B0E13` text; amber ring + glow when focused |
| Secondary button | `ui/components/Buttons.kt` → `SecondaryButton` | `#141922` background, `#2C3440` border; amber background + ring when focused |
| Focus ring | `ui/components/FocusRing.kt` | 3dp amber ring + soft glow |
| Link button | `ui/components/Buttons.kt` → `LinkButton` | Amber text; amber background + ring when focused |
| Text field | `ui/components/AppTextField.kt` → `AppTextField` | `#141922` field, `#2C3440` border (red `#FF5A5F` with an error), 56dp high, amber ring when focused. Up/down move between fields; OK opens the on-screen keyboard (moving the focus does not) |

---
---

<a id="es"></a>
# 🇲🇽 Español

> 🖼️ Maquetas: [Maquetas Grafito y ámbar](https://claude.ai/artifact/NofGaj1tTFUP59GrQY8qaF)

> 📺 La app se usa desde el sillón con el control remoto. Cada pantalla debe leerse a **3 m** de distancia y **siempre** debe verse dónde está el foco.

## 🌑 Tema

**Solo tema oscuro.** No hay tema claro: una interfaz oscura deja el video de las cámaras como lo más brillante de la pantalla y no deslumbra en un cuarto a oscuras.

## 🎨 Colores

| Token | Hex | Uso |
|---|---|---|
| `Background` | `#0B0E13` | Fondo de la app |
| `Panel` | `#10141B` | Paneles, tarjetas, barra superior |
| `Field` | `#141922` | Campos de texto y botones secundarios |
| `CameraTile` | `#181D25` | Fondo del cuadro de cámara (antes de que llegue el video) |
| `BorderSubtle` | `#1E242E` | Divisores, contorno del cuadro de cámara |
| `Border` | `#262D38` | Etiquetas, botones de icono |
| `BorderStrong` | `#2C3440` | Campos de texto, botones secundarios |
| `TextPrimary` | `#E8ECF2` | Texto principal |
| `TextSecondary` | `#9AA4B2` | Texto secundario, ayudas |
| `Accent` | `#F2A93B` | Acento y **foco** (ámbar) |
| `Live` | `#FF5A5F` | Punto de "EN VIVO" |
| `Connected` | `#3DD68C` | Conectado / OK |
| `OverlayBackground` | `rgba(8,10,14,0.72)` | Etiquetas sobre el video |
| `OverlayText` | `#F3F5F8` | Texto de las etiquetas sobre el video |

## 🔤 Tipografía

| Fuente | Pesos | Uso |
|---|---|---|
| **Space Grotesk** | 600–700 | Títulos y encabezados |
| **Inter** | 400–700 | Textos y botones |
| **JetBrains Mono** | 400–500 | Direcciones IP y horas |

- Las fuentes vienen dentro de la app en `app/src/main/res/font` (no hace falta internet). Sus licencias (SIL OFL 1.1) están en [`docs/licenses/`](licenses/).
- **Tamaño mínimo de texto: 16sp.** Nada más pequeño, ni siquiera ayudas o etiquetas.

## 🎯 Foco

- El elemento con foco lleva un **borde ámbar de 3dp** (`#F2A93B`) más un **brillo ámbar suave** alrededor.
- Un **botón con foco** tiene **fondo ámbar con texto `#0B0E13`**.
- **Siempre** debe verse dónde está el foco: ninguna pantalla se abre sin un elemento con foco y ningún elemento oculta su estado de foco.
- En el código: `Modifier.amberFocusRing(...)` / `Modifier.focusRing(...)` en `ui/components/FocusRing.kt`.

## 📏 Legible a 3 m

- Texto: **mínimo 16sp**.
- Botones y cualquier elemento que reciba el foco: **al menos 44dp de alto** (nuestros botones miden 56dp).
- Deja un margen seguro en los bordes de la pantalla (overscan de la TV): 48dp a los lados, 24dp arriba y abajo.

## 🧩 Componentes

| Componente | Archivo | Aspecto |
|---|---|---|
| Botón primario | `ui/components/Buttons.kt` → `PrimaryButton` | Fondo ámbar, texto `#0B0E13`; borde ámbar + brillo con foco |
| Botón secundario | `ui/components/Buttons.kt` → `SecondaryButton` | Fondo `#141922`, borde `#2C3440`; fondo ámbar + borde con foco |
| Anillo de foco | `ui/components/FocusRing.kt` | Borde ámbar de 3dp + brillo suave |
| Botón enlace | `ui/components/Buttons.kt` → `LinkButton` | Texto ámbar; fondo ámbar + borde con foco |
| Campo de texto | `ui/components/AppTextField.kt` → `AppTextField` | Campo `#141922`, borde `#2C3440` (rojo `#FF5A5F` si hay error), 56dp de alto, borde ámbar con foco. Arriba/abajo se mueven entre campos; OK abre el teclado en pantalla (mover el foco no lo abre) |

---

⬆️ [Back to top / Volver arriba](#en)
