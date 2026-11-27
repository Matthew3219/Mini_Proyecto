# Mini Proyecto: Higher Order Functions en Criptografía

**Asignatura:** Programación Funcional y Reactiva — UTPL
**Lenguaje:** Scala 3
**Autor:** Matthew Castillo

## Descripción

Motor de cifrado cuya estrategia de transformación se recibe como **parámetro** (función de orden superior). Se implementan dos estrategias:

 Método    Fórmula 
 
 César      `E(x, k) = (pos(x) + k) mod 26` |
 XOR        `E(x, k) = ASCII(x) ⊕ k` (operador `^`) |

## Estructura

```
cifrado-hof/
├── build.sbt
├── README.md
└── src/main/scala/CifradoHOF.scala
```

## Ejecución

Con sbt:

```bash
sbt run
```

O con scala-cli:

```bash
scala-cli run src/main/scala/CifradoHOF.scala
```

## Desarrollo

### Tipo de la estrategia

```scala
type Cifrador = (Char, Int) => Char
```

### Función de orden superior

```scala
def procesarMensaje(mensaje: String, clave: Int, cifrador: Cifrador): Try[String] =
  Try {
    require(mensaje != null && mensaje.nonEmpty, "El mensaje no puede ser nulo ni vacío")
    require(clave >= ClaveMin && clave <= ClaveMax, s"Clave inválida: $clave ...")
    mensaje.map(c => cifrador(c, clave))
  }
```

Aplica la transformación a cada carácter con `map` y encapsula errores con `Try` (`Success` / `Failure`).

### Estrategias (lambdas)

```scala
val cesar: Cifrador = (c, k) =>
  if (c >= 'A' && c <= 'Z') ('A' + Math.floorMod(c - 'A' + k, 26)).toChar
  else if (c >= 'a' && c <= 'z') ('a' + Math.floorMod(c - 'a' + k, 26)).toChar
  else throw new IllegalArgumentException(s"Carácter no soportado en César: '$c'")

val xor: Cifrador = (c, k) => {
  if (c > 127) throw new IllegalArgumentException(...)
  if (k < 0 || k > 127) throw new IllegalArgumentException(...)
  (c ^ k).toChar
}
```


### Manejo de excepciones

- Mensaje nulo o vacío
- Clave fuera de rango (`-1000` a `1000`) y, para XOR, fuera de `0..127`
- Caracteres no soportados (César: no letras; XOR: no ASCII)

## Resultados

### Caso César

| Operación | Entrada | Clave | Salida |

| Cifrar | `FUNCIONAL` | 3 | `IXQFLRQDO` |
| Descifrar | `IXQFLRQDO` | -3 | `FUNCIONAL` |
| Ejemplo del enunciado | `AD` | 1 | `BE` |

### Caso XOR

| Operación | Entrada | Clave | Salida |

| Cifrar    | `scala` | 5     | `vfdid` |
| Aplicar de nuevo | `vfdid` | 5 | `scala` |

| ------- Resultado de la Ejecucion -------|

![Ejecución del programa](img/Prueba.png)

### Pruebas de error

| Caso | Resultado |

| Mensaje vacío | `Failure(IllegalArgumentException)` |
| Mensaje nulo | `Failure(IllegalArgumentException)` |
| César con k = 99999 | `Failure`: clave fuera de rango |
| César con `"HOLA MUNDO!"` | `Failure`: carácter no soportado `' '` |
| XOR con k = 200 | `Failure`: clave inválida para XOR |
| XOR con `"canción"` | `Failure`: carácter no ASCII `'ó'` |

## Preguntas para reflexionar

**1. ¿Por qué XOR es su propia inversa y César requiere invertir el signo?**
XOR cumple `(a ⊕ k) ⊕ k = a`, porque `k ⊕ k = 0` y `a ⊕ 0 = a`. Aplicar la misma clave dos veces cancela la operación. César es una suma modular: para deshacer `+k` hay que sumar `-k`.

**2. ¿Qué ventajas ofrece `map` sobre un `for` tradicional?**
Es declarativo (expresa *qué* transformar, no *cómo* iterar), no usa variables mutables ni índices, produce una colección nueva (inmutabilidad) y es más corto y menos propenso a errores.

**3. ¿Cómo ayuda el tipado estático al pasar funciones como argumentos?**
El compilador verifica que la función tenga la firma `(Char, Int) => Char`. Si se pasa una con tipos distintos, el error aparece en compilación y no en ejecución.
