<div align="center">

# NOT ON RECORD

**Versión 1.2** · Simulación · Investigación · Suspense — todo por consola

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)
![Plataforma](https://img.shields.io/badge/Plataforma-Consola-black?logo=windowsterminal&logoColor=white)
![Proyecto](https://img.shields.io/badge/Proyecto-1.%C2%BA%20DAW-blue)
![Versión](https://img.shields.io/badge/Versi%C3%B3n-1.2-informational)

*Inspirado en **That's Not My Neighbor** y **Papers, Please***

</div>

---

## Descripción del juego

**Not On Record** es un videojuego de texto que se juega en la consola, escrito en **Java** como proyecto de Programación de 1.º de DAW (Desarrollo de Aplicaciones Web). No tiene gráficos ni ventanas: se juega leyendo mensajes y escribiendo opciones con el teclado.

Eres el **portero** de un edificio residencial. Durante una jornada van llegando visitantes que dicen vivir allí y te piden que les abras. Tienes un **registro** con los 5 residentes reales (nombre, piso, DNI y teléfono) y tu trabajo es **investigar quién es quién**: algunos visitantes son **impostores** que se hacen pasar por un residente.

> No todo lo que parece sospechoso es culpable: el visitante puede no entregar el documento y la persona que vive con él puede no estar en casa.

La documentación completa (requisitos, casos de uso, módulos, diseño de la interfaz, diagrama de clases UML, plan de pruebas e incidencias) está en la carpeta `docs/`.

---

## Reglas y objetivo

**Objetivo:** terminar los 5 turnos de la jornada decidiendo bien a quién dejas pasar, sin llegar a 3 errores y con la mayor puntuación posible.

Al arrancar aparece el **menú principal**: `1. Empezar partida` · `2. Cómo jugar` · `3. Salir del juego`. Una partida son **5 turnos**, uno por visitante. En cada turno se elige un residente del registro **al azar** (puede repetirse) y el visitante es impostor con un **50 %** de probabilidad.

### Menú de cada turno

| Opción | Acción |
|:-:|---|
| **1** | Consultar el registro de residentes |
| **2** | Pedir el documento (el visitante lo entrega por su cuenta el 50 % de las veces) |
| **3** | Llamar al apartamento (una llamada por turno) |
| **4** | Tomar decisión: `A` dejar pasar · `B` rechazar |
| **0** | Abandonar la jornada |

### Las pistas

| Tipo de impostor | Cómo lo descubres |
|---|---|
| Nombre alterado (por ejemplo, `Fron Pardo`) | Comparando el documento con el registro |
| Piso incorrecto (puede salir el piso 0, que no existe) | Comparando el documento con el registro |
| DNI con una letra de más delante | Comparando el documento con el registro |
| Documento **perfecto** | Llamando al apartamento: el conviviente dice que el residente **sí** está en casa |

El impostor perfecto solo aparece si el residente suplantado **vive con alguien**. El teléfono es **del piso**, no de la persona: al llamar contesta el conviviente, y solo si está en casa (50 %). Si el teléfono no es el del piso, nadie contesta.

| Piso | Residentes | Teléfono |
|:-:|---|:-:|
| 3 | Julián Ramírez y Karla Real | 3030 |
| 2 | Sonia Doñoro y Fran Pardo | 2020 |
| 1 | Cristina Casado (vive sola) | 1010 |

### Decisiones

| Decisión | Visitante | Resultado |
|---|---|---|
| **A.** Dejar pasar | Residente | ✅ Acierto |
| **A.** Dejar pasar | Impostor | ❌ Error |
| **B.** Rechazar | Residente | ❌ Error |
| **B.** Rechazar | Impostor | ✅ Acierto: huye (50 %) o te ataca (50 %) y hay **duelo** |

### El duelo

Los dos empiezan con **100 de salud**. La tuya se mantiene entre duelos de la misma partida; la del impostor es nueva en cada duelo.

| Acción | Efecto |
|:-:|---|
| **1. Atacar** | Daño aleatorio entre 1 y 30 |
| **2. Bloquear ataque y contraatacar** | No recibes el golpe de esa ronda y golpeas al impostor. **No se puede bloquear dos rondas seguidas** |
| **3. Pedir refuerzos** | Reducen al impostor al instante. Solo hay **1** por partida |

Si ganas el duelo, cuenta como acierto. Si lo pierdes, cuenta como error y **termina la partida** (GAME OVER).

### Puntuación y fin de partida

| Resultado | Efecto |
|---|---|
| ✅ Acierto | **+100** puntos |
| ❌ Error | **+1 error** y penalización creciente: **−50 × nº de errores** (−50, −100, −150) |

La partida termina al completar los 5 turnos, al abandonar, al cometer **3 errores** («HAS COMETIDO DEMASIADOS ERRORES») o al perder un duelo. Valoración final:

| Puntos | Valoración |
|:-:|---|
| 400 o más | **EXPERTO** |
| 200 o más | **PROFESIONAL** |
| menos de 200 | **NOVATO** |

---

## Estructura de paquetes

```text
NotOnRecord/
├── src/
│   ├── NotOnRecord.java      # Clase principal: main y los métodos del juego
│   ├── model/                # Paquete de las clases del modelo
│   └── util/                 # Paquete de utilidades
│       ├── Colores.java      # Códigos de color ANSI
│       ├── Ctes.java         # Constantes del juego
│       └── Lector.java       # Lectura y validación del teclado
├── docs/                     # Documentación del proyecto
├── .vscode/settings.json
├── .gitignore                # Evita subir archivos generados (*.class, bin/…)
└── README.md                 # Este documento
```

No se usan librerías externas. La carpeta `bin/` aparece al compilar y no se sube al repositorio.

---

## Cómo compilar y ejecutar

**Requisitos:** JDK 17 o superior (el código usa `"\s"`, que necesita Java 15 o más) y un terminal con colores ANSI (el de VS Code, Linux, macOS, o Windows Terminal en Windows). Para comprobar la versión: `java -version`.

```bash
# 1. Clonar el repositorio
git clone https://github.com/BiancaAMD/NotOnRecord.git
cd NotOnRecord

# 2. Compilar (crea la carpeta bin/)
javac -d bin -sourcepath src src/NotOnRecord.java

# 3. Ejecutar
java -cp bin NotOnRecord
```

Con VS Code también puedes abrir la carpeta y pulsar **▶ Run** sobre la clase `NotOnRecord`.

---

## Cambios respecto a la versión 1.0

| Versión | Fecha | Autor | Cambios |
|:-:|:-:|---|---|
| 1.0 | 05/11/2026 | Bianca Ana María Domozina | Versión de la 1.ª evaluación: juego completo en un único método `main`, con memoria en PDF y README. |
| **1.2** | 19/12/2026 | Bianca Ana María Domozina | Versión actual, con los cambios que se detallan abajo. |

- **Modularización:** el juego pasa de un único `main` a **métodos** (menús, generación del visitante, documento, llamada, decisión y duelo).
- **Registro:** de cuatro arrays paralelos (`nombres`, `pisos`, `dnis`, `telefonos`) a un **array bidimensional** `String[][]`.
- **Sin variables globales:** el estado de la partida viaja por parámetros y `return`; en `main` solo quedan las variables imprescindibles.
- **Nuevos paquetes:** `util` (`Ctes`, `Colores`, `Lector`) y `model`.
- **`Lector`:** centraliza la lectura del teclado y valida las opciones de los menús (vacío, no numérico y fuera de rango).
- **Duelo:** bloquear ahora **contraataca** y el daño máximo baja de 50 a 30.
- **Documentación nueva** en `docs/`, que sustituye a la memoria de la 1.ª evaluación.

---

<div align="center">

*Proyecto de 1.º de DAW · Bianca Ana María Domozina*

</div>