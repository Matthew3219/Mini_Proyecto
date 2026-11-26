package utpl.edu.ec
package Proyecto

import scala.util.{Failure, Success, Try}

object CifradoSimple {

  // Cifrado César
  val cesar: (Char, Int) => Char = (c, k) => {
    if (c >= 'A' && c <= 'Z') {
      val pos = c - 'A'
      val nuevaPos = ((pos + k) % 26 + 26) % 26
      ('A' + nuevaPos).toChar
    } else {
      throw new IllegalArgumentException("Carácter no soportado: '" + c + "'")
    }
  }

  // Cifrado XOR
  val xor: (Char, Int) => Char = (c, k) => {
    if (c > 127) {
      throw new IllegalArgumentException("Carácter no soportado: '" + c + "'")
    } else if (k < 0 || k > 127) {
      throw new IllegalArgumentException("Clave inválida para XOR: " + k)
    } else {
      (c ^ k).toChar
    }
  }

  // Función de orden superior
  def procesarMensaje(mensaje: String, clave: Int, cifrado: (Char, Int) => Char): Try[String] = {
    if (mensaje == null || mensaje.isEmpty) {
      Failure(new IllegalArgumentException("El mensaje no puede ser nulo ni vacío"))
    } else if (clave < -1000 || clave > 1000) {
      Failure(new IllegalArgumentException("Clave inválida: " + clave))
    } else {
      Try(mensaje.map(c => cifrado(c, clave)))
    }
  }

  def mostrar(titulo: String, resultado: Try[String]): Unit = {
    resultado match {
      case Success(texto) => println(titulo + " -> " + texto)
      case Failure(error) => println(titulo + " -> ERROR: " + error.getMessage)
    }
  }

  def main(args: Array[String]): Unit = {
    println("--- Caso César ---")
    mostrar("Cifrar FUNCIONAL k=3", procesarMensaje("FUNCIONAL", 3, cesar))
    mostrar("Descifrar IXQFLRQDO k=-3", procesarMensaje("IXQFLRQDO", -3, cesar))
    mostrar("Ejemplo AD k=1", procesarMensaje("AD", 1, cesar))

    println("--- Caso XOR ---")
    mostrar("Cifrar scala k=5", procesarMensaje("scala", 5, xor))
    mostrar("Aplicar de nuevo vfdid k=5", procesarMensaje("vfdid", 5, xor))

    println("--- Manejo de errores ---")
    mostrar("Mensaje vacío", procesarMensaje("", 3, cesar))
    mostrar("Mensaje nulo", procesarMensaje(null, 3, cesar))
    mostrar("Clave muy grande", procesarMensaje("HOLA", 99999, cesar))
    mostrar("Carácter especial", procesarMensaje("HOLA MUNDO!", 3, cesar))
    mostrar("Clave inválida XOR", procesarMensaje("scala", 200, xor))
  }
}