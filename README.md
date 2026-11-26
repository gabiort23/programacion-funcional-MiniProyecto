# programacion-funcional-MiniProyecto

# Mini Proyecto: Higher Order Functions en Criptografía

**Asignatura:** Programación Funcional y Reactiva  
**Lenguaje:** Scala 3  
**Materia:** Programación Funcional (Semana 8)

**Estudiante:** Gabriela Ortega

**Carrera:** Computación – UTPL (Tercer Ciclo)

---

## 1. Descripción y Objetivos
Este proyecto implementa un motor de cifrado modular aplicando los principios de la programación funcional en Scala:
- **Funciones de Orden Superior (Higher Order Functions):** La función `procesarMensaje` recibe dinámicamente la estrategia de cifrado como parámetro (`(Char, Int) => Char`).
- **Inmutabilidad y Transformación Declarativa:** Uso de `map` sobre cadenas de texto (`String`) sin mutar estado externo.
- **Manejo Seguro de Errores:** Uso de la mónada `Try` (`Success` / `Failure`) para capturar entradas nulas, vacías, claves inválidas o caracteres no soportados sin detener abruptamente la ejecución.

---

## 2. Métodos Implementados

### A. Cifrado César (Desplazamiento)
Desplaza cada letra del alfabeto un número fijo de posiciones $k$ bajo aritmética modular:
$$E(x, k) = (\text{pos}(x) + k) \bmod 26$$
- Soporta letras mayúsculas (`A-Z`) y minúsculas (`a-z`).
- Para descifrar, se reutiliza la misma función pasando la clave negativa (`-k`).

### B. Cifrado XOR (Operación Bit a Bit)
Aplica la operación lógica *Exclusive OR* (`^`) entre el valor ASCII de cada carácter y una clave numérica $k$:
$$E(x, k) = \text{ASCII}(x) \oplus k$$
- Gracias a la propiedad involutiva del operador XOR, aplicar nuevamente la operación con la misma clave $k$ restaura el carácter original.

---

## 3. Resultados de las Pruebas Ejecutadas

Al ejecutar el programa se obtienen las siguientes salidas verificadas:

| Caso de Prueba | Entrada | Clave ($k$) | Resultado Obtenido | Estado |
| :--- | :--- | :---: | :--- | :--- |
| **César - Cifrado** | `"FUNCIONAL"` | `3` | `"IXQFLRQDO"` | Éxito |
| **César - Descifrado** | `"IXQFLRQDO"` | `-3` | `"FUNCIONAL"` | Éxito |
| **XOR - Cifrado** | `"scala"` | `5` | `"vfdid"` | Éxito |
| **XOR - Descifrado** | `"vfdid"` | `5` | `"scala"` | Éxito |
| **Error - Cadena vacía** | `""` | `3` | `IllegalArgumentException: El mensaje no puede ser nulo ni estar vacío.` | Controlado (`Failure`) |
| **Error - Carácter inválido** | `"HOLA@2026"` | `3` | `IllegalArgumentException: Carácter no soportado por el cifrado César...` | Controlado (`Failure`) |
| **Error - Clave excesiva XOR** | `"scala"` | `9999` | `IllegalArgumentException: Clave XOR inválida (9999)...` | Controlado (`Failure`) |

---

## 4. Preguntas para Reflexionar

### 1. ¿Por qué el método XOR es su propia función inversa utilizando el mismo operador `^`, mientras que el César requiere invertir el signo de la clave?
El operador bit a bit **XOR** cumple con las propiedades de **asociatividad**, **identidad** ($A \oplus 0 = A$) y **auto-inversión** ($K \oplus K = 0$). Al cifrar un carácter $X$ con clave $K$ se obtiene $C = X \oplus K$; si se vuelve a aplicar XOR con la misma clave $K$:
$$(X \oplus K) \oplus K = X \oplus (K \oplus K) = X \oplus 0 = X$$
Por el contrario, el **cifrado César** se basa en una traslación aditiva en aritmética modular ($(\text{pos}(x) + k) \bmod 26$). La operación inversa de sumar $k$ es restar $k$, por lo que para regresar a la posición original del alfabeto es necesario aplicar el inverso aditivo de la clave ($-k$).

### 2. ¿Qué ventajas ofrece el uso de `map` sobre un bucle `for` tradicional en este contexto?
- **Inmutabilidad y ausencia de efectos secundarios:** `map` transforma cada carácter y construye directamente una nueva cadena resultante sin necesidad de declarar variables mutables (`var`) ni acumuladores externos (`StringBuilder`), evitando errores de estado compartido.
- **Código declarativo y expresivo:** Describe *qué* transformación se aplica a cada elemento en lugar de gestionar manualmente índices, contadores o condiciones de parada.
- **Composabilidad:** Al ser una expresión pura, `map` se integra de forma natural dentro de contextos funcionales como `Try { mensaje.map(...) }` o encadenamientos con `flatMap`.

### 3. ¿Cómo ayuda el tipado estático a prevenir errores al pasar funciones como argumentos?
El sistema de tipos estático de Scala verifica en **tiempo de compilación** que cualquier función o expresión lambda enviada a `procesarMensaje` respete exactamente la firma `(Char, Int) => Char`. Si se intenta pasar una función con parámetros incompatibles (por ejemplo, `(String, Int) => String` o `(Char) => Int`), el compilador detiene la compilación inmediatamente antes de ejecutar el programa, eliminando fallos de tipo en tiempo de ejecución y garantizando contratos claros entre el motor de cifrado y sus estrategias.
