import scala.util.{Try, Success, Failure}

/**
 * Mini Proyecto: Higher Order Functions en Criptografía
 * Asignatura: Programación Funcional y Reactiva
 */
object CifradoHOF {

  /**
   * 1. Función de orden superior que procesa un mensaje aplicando una estrategia
   * de cifrado sobre cada carácter de forma inmutable mediante `map`.
   *
   * @param mensaje Texto de entrada a transformar.
   * @param clave   Valor entero utilizado por la estrategia de cifrado.
   * @param cifrado Función de transformación (Char, Int) => Char.
   * @return        Try[String] con el resultado cifrado o la excepción capturada.
   */
  def procesarMensaje(
      mensaje: String,
      clave: Int,
      cifrado: (Char, Int) => Char
  ): Try[String] = Try {
    if (mensaje == null || mensaje.trim.isEmpty) {
      throw new IllegalArgumentException("Error: El mensaje no puede ser nulo ni estar vacío.")
    }
    // Transformación funcional e inmutable carácter por carácter
    mensaje.map(caracter => cifrado(caracter, clave))
  }

  /**
   * Estrategia 1: Cifrado César (Desplazamiento).
   * Fórmula: E(x, k) = (pos(x) + k) mod 26
   * Soporta letras del alfabeto inglés (A-Z, a-z) y claves positivas o negativas.
   */
  val cifradoCesar: (Char, Int) => Char = (caracter, clave) => {
    if (clave < -1000 || clave > 1000) {
      throw new IllegalArgumentException(s"Clave César fuera de rango permitido (-1000 a 1000): $clave")
    }
    // Normaliza desplazamientos negativos o mayores a 26 al rango [0, 25]
    val desplazamiento = ((clave % 26) + 26) % 26

    if (caracter >= 'A' && caracter <= 'Z') {
      val pos = caracter - 'A'
      ('A' + ((pos + desplazamiento) % 26)).toChar
    } else if (caracter >= 'a' && caracter <= 'z') {
      val pos = caracter - 'a'
      ('a' + ((pos + desplazamiento) % 26)).toChar
    } else {
      throw new IllegalArgumentException(
        s"Carácter no soportado por el cifrado César: '$caracter' (solo se permiten letras A-Z / a-z)."
      )
    }
  }

  /**
   * Estrategia 2: Cifrado XOR (Lógico a nivel de bits).
   * Fórmula: E(x, k) = ASCII(x) ^ k
   * Es su propia inversa al aplicar exactamente la misma clave k.
   */
  val cifradoXOR: (Char, Int) => Char = (caracter, clave) => {
    if (clave < 1 || clave > 255) {
      throw new IllegalArgumentException(
        s"Clave XOR inválida ($clave). Debe ser un entero entre 1 y 255."
      )
    }
    if (caracter.toInt > 127) {
      throw new IllegalArgumentException(
        s"Carácter '$caracter' fuera del rango ASCII estándar (0-127)."
      )
    }
    (caracter.toInt ^ clave).toChar
  }

  /**
   * Función auxiliar para imprimir resultados de Try[String] de forma clara.
   */
  def imprimirResultado(descripcion: String, resultado: Try[String]): Unit = {
    resultado match {
      case Success(texto) =>
        println(s"[ÉXITO] $descripcion -> \"$texto\"")
      case Failure(error) =>
        println(s"[ERROR CONTROLADO] $descripcion -> ${error.getMessage}")
    }
  }

  @main def ejecutarProyecto(): Unit = {
    println("==========================================================")
    println("   MOTOR DE CIFRADO CON HIGHER ORDER FUNCTIONS EN SCALA   ")
    println("==========================================================\n")

    // ----------------------------------------------------------
    // CASO 1: Cifrado y Descifrado César
    // ----------------------------------------------------------
    println("--- 1. PRUEBA CIFRADO CÉSAR ---")
    val mensajeOriginalCesar = "FUNCIONAL"
    val claveCesar = 3

    val cifradoCesarRes = procesarMensaje(mensajeOriginalCesar, claveCesar, cifradoCesar)
    imprimirResultado(s"Cifrar '$mensajeOriginalCesar' con k=$claveCesar", cifradoCesarRes)

    // Descifrado usando clave -3
    val descifradoCesarRes = cifradoCesarRes.flatMap { textoCifrado =>
      procesarMensaje(textoCifrado, -claveCesar, cifradoCesar)
    }
    imprimirResultado(s"Descifrar con clave -$claveCesar", descifradoCesarRes)

    // ----------------------------------------------------------
    // CASO 2: Cifrado y Descifrado XOR
    // ----------------------------------------------------------
    println("\n--- 2. PRUEBA CIFRADO XOR ---")
    val mensajeOriginalXOR = "scala"
    val claveXOR = 5

    val cifradoXORRes = procesarMensaje(mensajeOriginalXOR, claveXOR, cifradoXOR)
    imprimirResultado(s"Cifrar '$mensajeOriginalXOR' con k=$claveXOR", cifradoXORRes)

    // Aplicar nuevamente XOR con la misma clave k=5 recupera el texto original
    val descifradoXORRes = cifradoXORRes.flatMap { textoCifrado =>
      procesarMensaje(textoCifrado, claveXOR, cifradoXOR)
    }
    imprimirResultado(s"Aplicar XOR nuevamente con k=$claveXOR", descifradoXORRes)

    // ----------------------------------------------------------
    // CASO 3: Manejo de Errores (Pruebas forzadas)
    // ----------------------------------------------------------
    println("\n--- 3. PRUEBAS DE MANEJO DE EXCEPCIONES ---")
    imprimirResultado(
      "Mensaje vacío",
      procesarMensaje("", 3, cifradoCesar)
    )
    imprimirResultado(
      "Mensaje nulo",
      procesarMensaje(null, 5, cifradoXOR)
    )
    imprimirResultado(
      "Carácter especial no soportado en César ('HOLA@2026')",
      procesarMensaje("HOLA@2026", 3, cifradoCesar)
    )
    imprimirResultado(
      "Clave excesivamente grande en XOR (k=9999)",
      procesarMensaje("scala", 9999, cifradoXOR)
    )
    imprimirResultado(
      "Clave fuera de rango en César (k=5000)",
      procesarMensaje("FUNCIONAL", 5000, cifradoCesar)
    )
  }
}
