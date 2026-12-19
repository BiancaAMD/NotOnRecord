<div align="center">

# NOT ON RECORD

**Simulación · Investigación · Suspense — todo por consola**

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)
![Plataforma](https://img.shields.io/badge/Plataforma-Consola-black?logo=windowsterminal&logoColor=white)
![Proyecto](https://img.shields.io/badge/Proyecto-1.%C2%BA%20DAW-blue)
![Estado](https://img.shields.io/badge/Estado-2.%C2%AA%20evaluaci%C3%B3n%20en%20curso-yellow)

*Inspirado en **That's Not My Neighbor** y **Papers, Please***

</div>

---

## Qué es este proyecto

**Not On Record** es un videojuego de texto que se juega en la consola, escrito en **Java** como proyecto de la asignatura de Programación de 1.º de DAW (Desarrollo de Aplicaciones Web). No tiene gráficos ni ventanas: se juega leyendo mensajes y escribiendo opciones con el teclado.

El código está dividido en **métodos** dentro de `src/NotOnRecord.java`, con las constantes, los colores y la lectura del teclado en el paquete `util`. No hay variables globales: el estado de la partida viaja entre los métodos como parámetros. El diseño de las clases del modelo (Residente, Visitante, Portero y Duelo) está en la documentación y se programará en la siguiente entrega.

El repositorio incluye en `docs/` la **documentación del proyecto**: requisitos, casos de uso, módulos, diseño de la interfaz, diagrama de clases UML, plan de pruebas e incidencias.

---

## De qué va el juego

Eres el **portero** de un edificio residencial. Durante una jornada van llegando visitantes que dicen vivir allí y te piden que les abras.

Tienes un **registro** con los 5 residentes reales (nombre, piso, DNI y teléfono). Tu trabajo es **investigar quién es quién** y decidir si dejas pasar al visitante o lo rechazas. Algunos visitantes son **impostores** que se hacen pasar por un residente. Si rechazas a un impostor, puede huir o atacarte.

>  No todo lo que parece sospechoso es culpable: el visitante puede no entregar el documento y la persona que vive con él puede no estar en casa.

---

## Cómo se juega

Al arrancar aparece un **menú principal**: `1. Empezar partida` · `2. Cómo jugar` · `3. Salir del juego`. La opción 2 explica las reglas dentro del propio juego.

Una partida son **5 turnos**, uno por visitante. En cada turno se elige un residente del registro **al azar**, así que el mismo residente puede aparecer en más de un turno.

```mermaid
flowchart LR
    A["Llega un visitante"] --> B{"Investigas"}
    B -->|"1 Registro"| B
    B -->|"2 Pedir documento"| B
    B -->|"3 Llamar al apartamento"| B
    B -->|"4 Decidir"| D{"Decisión"}
    B -->|"0 Abandonar"| Z["Resumen final"]
    D -->|"A Dejar pasar"| E["Acierto o error"]
    D -->|"B Rechazar"| F{"¿Es impostor?"}
    F -->|"No"| G["Error"]
    F -->|"Sí"| H{"Azar 50 %"}
    H -->|"Huye"| E
    H -->|"Ataca"| I["Duelo"]
    I --> E
    E --> J["Siguiente turno"]
    G --> J
```

1. **Llega un visitante.** Con un 50 % de probabilidad entrega su documento por su cuenta y se muestra en un recuadro con aspecto de DNI.
2. **Investigas** con el menú de cada turno.
3. **Decides**: `A` dejar pasar o `B` rechazar la entrada.
4. El programa **compara tu decisión con la verdad** y actualiza puntos, aciertos y errores.

### Menú de cada turno

| Opción | Acción |
|:-:|---|
| **1** | Consultar el registro de residentes (nombre, piso, DNI y teléfono) |
| **2** | Pedir el documento (solo una vez por turno; si ya lo entregó, te lo recuerda) |
| **3** | Llamar al apartamento (una llamada por turno) |
| **4** | Tomar decisión |
| **0** | Abandonar la jornada |

### Las pistas

El impostor suplanta a un residente del registro y **algo no cuadra**. Hay cuatro tipos:

| Tipo de impostor | Cómo lo descubres |
|---|---|
| Nombre alterado (por ejemplo, `Fron Pardo`) | Comparando el documento con el registro |
| Piso incorrecto (puede salir el piso 0, que no existe en el edificio) | Comparando el documento con el registro |
| DNI con una letra de más delante | Comparando el documento con el registro |
| Documento **perfecto** | Llamando al apartamento: el conviviente dice que el residente **sí** está en casa, cuando un residente real estaría llamando a tu puerta |

El impostor perfecto solo puede aparecer si el residente suplantado **vive con alguien**, porque si vive solo nadie contestaría a la llamada. En ese caso el programa elige otro tipo de pista.

> ¡OJO! Hay pisos con varios residentes (pareja, compañeros de piso…). El teléfono es **del piso**, no de la persona: al llamar contesta el conviviente, y solo si está en casa. Si escribes un teléfono que no es el del piso, nadie contesta.

### Decisiones

| Decisión | Visitante | Resultado |
|---|---|---|
| **A.** Dejar pasar | Residente | ✅ Acierto |
| **A.** Dejar pasar | Impostor | ❌ Error |
| **B.** Rechazar | Residente | ❌ Error |
| **B.** Rechazar | Impostor | ✅ Acierto: huye (50 %) o te ataca (50 %) y hay **duelo** |

### El duelo

Si un impostor rechazado te ataca, hay un combate por turnos. Los dos empiezan con **100 de salud**. La tuya **se mantiene entre duelos** de la misma partida; la del impostor es nueva en cada duelo. Ninguna salud baja de 0.

| Acción | Efecto |
|:-:|---|
| **1. Atacar** | Daño aleatorio entre 1 y 30 |
| **2. Bloquear ataque y contraatacar** | Bloqueas el golpe del impostor (no te hace daño) y le devuelves un golpe. **No se puede bloquear dos rondas seguidas** |
| **3. Pedir refuerzos** | Reducen al impostor al instante. Solo hay **1** por partida |

Si ganas el duelo, cuenta como acierto. Si pierdes, cuenta como error y **termina la partida**.

### Cómo se gana y se pierde

| | Condición |
|:-:|---|
| **Ganas** | Terminas los 5 turnos sin llegar a 3 errores, con la mayor puntuación posible |
| **Pierdes por errores** | Cometes **3 errores**: aparece «HAS COMETIDO DEMASIADOS ERRORES» |
| **Pierdes en un duelo** | El impostor te derrota: aparece «El impostor te ha derrotado» |
| **GAME OVER** | Se muestra al perder por cualquiera de las dos vías |

---

## Puntuación

| Resultado | Efecto |
|---|---|
| ✅ Acierto | **+100** puntos |
| ❌ Error | **+1 error** y penalización creciente: **-50 x nº de errores** (-50, -100, -150…) |

Al final de la jornada se muestran puntos, errores y aciertos, junto con una valoración:

| Puntos | Valoración |
|:-:|---|
| 400 o más |  **EXPERTO** |
| 200 o más |  **PROFESIONAL** |
| menos de 200 |  **NOVATO** |

---

## Cómo ejecutarlo

### Requisitos

- **JDK 17 o superior.** El código usa `"\s"` (espacio en un texto), que necesita Java 15 o más.
- Un terminal que muestre colores ANSI (el de VS Code, Linux o macOS lo hacen; en Windows, Windows Terminal o PowerShell actual).
- Opcional: **VS Code** con el *Extension Pack for Java*.

Para comprobar tu versión de Java:

```bash
java -version
```

### Pasos

1. Descarga o clona el repositorio:

```bash
git clone https://github.com/BiancaAMD/NotOnRecord.git
cd NotOnRecord
```

2. Compila el código. Se crea la carpeta `bin/` con el resultado:

```bash
javac -d bin -sourcepath src src/NotOnRecord.java
```

3. Ejecuta el juego:

```bash
java -cp bin NotOnRecord
```

Si usas VS Code, también puedes abrir la carpeta y pulsar **▶ Run** sobre la clase `NotOnRecord`.

---

## Estructura del proyecto

```text
NotOnRecord/
├── src/
│   ├── NotOnRecord.java      # Clase principal: main y los métodos del juego
│   ├── model/                # Carpeta de las clases del modelo
│   └── util/
│       ├── Colores.java      # Códigos de color ANSI
│       ├── Ctes.java         # Constantes del juego
│       └── Lector.java       # Lectura y validación del teclado
├── docs/                     # Documentación del proyecto
├── .vscode/settings.json
├── .gitignore                # Evita subir archivos generados (*.class, bin/…)
└── README.md                 # Este documento
```

La carpeta `bin/` aparece al compilar. No se usan librerías externas.

---

## Conceptos aplicados

- Variables, constantes (`final`, en MAYÚSCULAS, en `util.Ctes`) y operadores aritméticos, relacionales y lógicos.
- Entrada con `BufferedReader` y salida con `println` / `printf`.
- Estructuras de control: `if`, `switch`, `for`, `while` y `do-while`.
- Arrays: el registro es un `String[][]` (5 residentes × nombre, piso, DNI y teléfono) y el estado de la partida un `int[]`.
- Métodos con parámetros y valor de retorno. Los arrays se pasan por referencia y los `int` y `boolean` por copia, por eso se devuelven con `return`.
- Paquetes (`util`, `model`) y clases de utilidad: `Ctes`, `Colores` y `Lector`.
- Números aleatorios con `Math.random()` para elegir residente, tipo de impostor, daño y probabilidades.

---

## Cambios de esta versión (2.0)

- El juego se ha dividido en métodos: menús, generación del visitante, documento, llamada, decisión y duelo.
- El registro pasa de cuatro arrays paralelos a un array bidimensional.
- Se eliminan las variables globales: el estado del jugador viaja por parámetros.
- Nuevos paquetes `util` (`Ctes`, `Colores`, `Lector`) y `model`.
- `Lector` centraliza la lectura del teclado y valida las opciones de los menús.
- El bloqueo del duelo ahora **contraataca**, y el daño máximo baja de 50 a 30.
- Documentación nueva en `docs/`.

---

## Plan de desarrollo

| Evaluación | Contenido | Estado |
|:-:|---|:-:|
| **1.ª** | Versión por consola: variables, constantes, operadores, entrada/salida, estructuras de control y arrays unidimensionales | ✅ Completa |
| **2.ª** | Modularización en métodos y clases (`Residente`, `Visitante`, `Portero` y `Duelo`), y después herencia, polimorfismo y excepciones | 🔧 En curso |
| **3.ª** | Colecciones, ficheros, base de datos y, si hay tiempo, interfaz gráfica | ⏳ Pendiente |

### Hoja de ruta de la 2.ª evaluación

- [x] Registro en array bidimensional
- [x] Dividir el juego en métodos
- [x] Eliminar las variables globales
- [x] Paquete `util` con `Ctes`, `Colores` y `Lector`
- [x] El bloqueo del duelo contraataca
- [x] Documentación y diseño de clases (UML)
- [ ] Programar las clases del modelo
- [ ] Sacar el bucle de turnos de `main`

---

<div align="center">

*Proyecto de 1.º de DAW · Bianca Ana María Domozina*

</div>