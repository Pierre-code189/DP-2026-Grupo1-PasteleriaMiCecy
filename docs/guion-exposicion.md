# Guión de exposición — Pastelería Mi Cecy

Curso: Diseño de Patrones (100000SI47) · Grupo 1 · Ciclo 2 – Agosto 2026
Presentación: lunes 07/12/2026, 13:30–15:00 · Bloque grupal 10 min + defensa individual 5 min

> Versión corregida: todos los nombres corresponden al código real (`src/pasteleriamicecy/`),
> se restituye el Singleton (`CajaPasteleria` SÍ es Singleton en esta versión) y las cifras
> coinciden con `Verificaciones` (25 comprobaciones).

---

## Parte grupal (10 minutos)

### 1. Problema y solución (2 min)

> «La pastelería Mi Cecy vende dos líneas de producto: tortas y bocaditos. Cada día atiende
> pedidos normales y también encargos de tortas personalizadas, donde el cliente elige
> bizcocho, relleno, cobertura y mensaje, y se acuerda un precio. El sistema tiene que vender
> cualquiera de esos productos por igual y registrar el dinero en caja.
>
> El problema de diseño es triple: si el código del cobro conoce las clases concretas de cada
> producto, cada producto nuevo obliga a modificar el cobro; armar una torta con cinco datos,
> varios opcionales, termina en un constructor donde no se entiende cuál es cuál; y el total
> del día no puede repartirse en varias cajas.
>
> La solución es una aplicación de consola en Java: los productos se crean con **Factory
> Method**, el encargo se arma con **Builder**, y la caja del día es un **Singleton** que el
> servicio ve a través de la abstracción `RegistradorVentas`.»

### 2. Patrones aplicados (3 min)

Decir en este orden, y señalar cada clase en el diagrama:

1. **Factory Method (creacional).** `FabricaPostres` es el *Creator*: declara el método
   abstracto `crearPostre(variante)` y el esqueleto final `prepararPostre(variante)`, que
   valida la variante contra `variantes()`. `FabricaTortas` y `FabricaBocaditos` son los
   *ConcreteCreator*: cada uno decide qué `Postre` instanciar. `Postre` es el *Product*;
   `TortaChocolate`, `TortaTresLeches`, `TortaZanahoria`, `EmpanadaManjar` y `Alfajor` son los
   *ConcreteProduct*. `Main` es el *Client*.
   - Problema que resuelve: crear el producto sin que el cliente conozca la clase concreta.
   - Por qué es mejor que sin patrón: sin él, `Main` tendría `if`/`switch` por tipo y quedaría
     acoplado a cada clase nueva. Con el patrón, agregar un producto es una clase y una línea
     en su fábrica, sin tocar el cobro.
   - Prueba real: así se agregó `TortaZanahoria` a `FabricaTortas` — una clase nueva y una
     línea; el menú y los pedidos no cambiaron.

2. **Builder (creacional).** `TortaPersonalizada.Builder` es el *Builder*;
   `TortaPersonalizada` es el *Product*; `MenuConsola` actúa como *Director* porque arma el
   encargo paso a paso.
   - Problema que resuelve: construir un objeto de cinco atributos, varios opcionales, que
     además debe quedar inmutable.
   - Por qué es mejor que sin patrón: evita el constructor telescópico; se indica solo lo que
     el cliente pidió; cada dato se valida al fijarlo; el resultado queda inmutable.
   - Detalle del menú: los cuatro campos de texto tienen valores por defecto, pero el precio
     se acuerda con el cliente y el menú lo vuelve a pedir hasta tener una cifra válida; la
     caja nunca asume una cifra que nadie acordó.

3. **Singleton (creacional).** `CajaPasteleria` es el *Singleton*: constructor privado, única
   instancia estática y acceso por `getInstancia()`; sus métodos son `synchronized`.
   - Problema que resuelve: el total de ventas del día debe existir en un solo lugar.
   - Matices que conviene mencionar: como un Singleton es estado global y complica las
     pruebas, `ServicioPedidos` depende de la interfaz `RegistradorVentas`, que
     `CajaPasteleria` implementa; en las comprobaciones el servicio funciona igual con un
     registrador propio, y `reiniciar()` permite empezar el día en cero al probar.

### 3. Recorrido del código (3 min)

Abrir el repositorio y el IDE, y seguir el flujo con el cursor:

```
Main.main()
  ├─ CajaPasteleria.getInstancia()                       (Singleton)
  ├─ new ServicioPedidos(caja)                           (inyección vía RegistradorVentas)
  ├─ new MenuConsola(..., List.of(new FabricaTortas(),   (ConcreteCreator)
  │        new FabricaBocaditos()), ...)
  ├─ opcion 1: fabrica.prepararPostre(variante)
  │     └─ crearPostre(variante) → new TortaChocolate()  (Factory Method)
  ├─ opcion 2: menu.armarTortaPersonalizada()
  │     └─ new TortaPersonalizada.Builder()...build()    (Builder)
  ├─ pedido.finalizarCobro(monto)
  │     └─ caja.registrarVenta(monto)                    (validación y acumulación)
  └─ opcion 5: caja.getTotalVentasDia()                  (cierre de caja)
```

### 4. Demostración en vivo (2 min)

1. Compilar y ejecutar `pasteleriamicecy.Main`: mostrar la carta, un pedido con torta
   personalizada y el cierre de caja.
2. Ejecutar `pasteleriamicecy.pruebas.Verificaciones` y mostrar `TODO OK (25 comprobaciones)`.
3. Si hay tiempo, agregar un producto en vivo (ver «Cambios en vivo»).

---

## Defensa individual (5 min)

El docente puede preguntar sobre **cualquier** clase. Respuestas breves y precisas:

**¿Qué hace esta clase y qué rol cumple?**

| Clase | Respuesta |
| --- | --- |
| `Postre` | Interfaz *Product* del Factory Method: nombre y precio base de todo lo que se vende. |
| `TortaChocolate`, `TortaTresLeches`, `TortaZanahoria`, `EmpanadaManjar`, `Alfajor` | *ConcreteProduct*: implementan `Postre` con su nombre y precio. |
| `FabricaPostres` | *Creator*: declara `crearPostre(variante)` y el esqueleto `prepararPostre(variante)`. No crea productos por sí sola. |
| `FabricaTortas`, `FabricaBocaditos` | *ConcreteCreator*: deciden el tipo concreto que devuelven. |
| `TortaPersonalizada.Builder` | *Builder*: acumula valores, conserva defaults, valida y construye. |
| `TortaPersonalizada` | *Product* del Builder y también *ConcreteProduct* del Factory Method. Es inmutable. |
| `Pedido` | Cliente del cobro: delega en `RegistradorVentas`, no conoce la caja concreta. |
| `CajaPasteleria` / `RegistradorVentas` | *Singleton* y su abstracción: acumulan y consultan el total del día. |
| `MenuConsola` | Interacción con el usuario y *Director* del Builder. |
| `ServicioPedidos` | Crea, lista y cobra pedidos; depende de `RegistradorVentas`. |

**¿Qué pasaría si se elimina esta interfaz o clase abstracta?**

- **Sin `Postre`:** las fábricas devolverían tipos concretos, `Main` se acoplaría a cada clase
  y perderíamos la sustitución de Liskov y la extensión sin modificar.
- **Sin `FabricaPostres`:** habría que elegir el producto con `if`/`switch` en `Main`; el
  patrón desaparecería y el cliente quedaría acoplado a las clases concretas.
- **Sin `TortaPersonalizada.Builder`:** vuelve el constructor de cinco parámetros, sin
  defaults claros ni validación por campo.
- **Sin `RegistradorVentas`:** `ServicioPedidos` dependería de la clase concreta
  `CajaPasteleria` y no habría forma de probarlo con un registrador propio.

**¿Cómo agregarías un nuevo tipo de producto sin modificar el código existente?**

> «Creo una clase que implementa `Postre` con su nombre y precio, y una línea en el `switch`
> de su fábrica. Así agregamos `TortaZanahoria`: `Postre`, `Pedido`, `CajaPasteleria` y el
> menú no se tocaron, y la comprobación nueva lo demuestra.»

**¿Qué principio SOLID se cumple en esta parte?**

- **S:** cada clase tiene una responsabilidad (`CajaPasteleria` total, `Pedido` cobro,
  fábricas creación, builder construcción, `MenuConsola` interacción).
- **O:** se añaden productos y fábricas sin modificar las existentes.
- **L:** cualquier `Postre`, incluida `TortaPersonalizada`, se usa donde se espera un `Postre`.
- **I:** `Postre` y `RegistradorVentas` son contratos mínimos.
- **D:** `ServicioPedidos` depende de `RegistradorVentas`, una abstracción que se le inyecta.

**Traza el flujo desde `Main` hasta que se ejecuta el método del patrón.**

> «`Main` crea `FabricaTortas`, llama `prepararPostre()`, que valida la variante contra
> `variantes()` e invoca `crearPostre()`; esa llamada polimórfica ejecuta el
> `new TortaChocolate()` de la subclase. Con el `Postre` devuelto, `Pedido.finalizarCobro()`
> llama `registrarVenta()` de `CajaPasteleria`, que acumula el total del día.»

### Cambios en vivo probables

**A. Agregar un producto nuevo** (el más pedido — ya está hecho, mostrarlo):

```java
// src/pasteleriamicecy/patrones/factory/TortaZanahoria.java
public class TortaZanahoria implements Postre {
    @Override public String getNombre() { return "Torta de Zanahoria"; }
    @Override public double getPrecioBase() { return 48.0; }
}
```

y en `FabricaTortas`: `case "zanahoria": return new TortaZanahoria();` más la variante en
`variantes()`.

**B. Agregar un campo al Builder:** agregar el atributo en `TortaPersonalizada`, su valor por
defecto y su método `conX` en el `Builder`, y actualizar `toString()`.

**C. ¿Por qué no Abstract Factory?** No hay familias de productos relacionados: cada fábrica
produce un solo tipo, así que Factory Method es suficiente.

### Frases que conviene evitar

- Decir que `FabricaPostres` «crea» los postres: ella solo **declara** el método; quienes
  crean son las subclases.
- Negar el Singleton: en ESTA versión `CajaPasteleria` sí es Singleton (`getInstancia()`).
- Llamar `Abstract Factory` a `FabricaPostres`: no hay familias de productos.
- Decir que el precio de la torta a pedido tiene valor por defecto: se acuerda con el cliente
  y el menú lo vuelve a pedir hasta tener una cifra válida.
- Citar «24» o «19» comprobaciones: hoy son **25** (`TODO OK (25 comprobaciones)`).

---

## Reparto de la parte grupal (4 integrantes)

- **Juan:** problema y solución (2 min).
- **Eswin:** Factory Method + el acuerdo del precio en el menú (3 min).
- **Felipe:** Builder + Singleton (3 min).
- **Pierre:** recorrido del código + demostración en vivo (2 min).

Cada integrante debe poder responder de **todas** las clases, no solo de las que expuso.

## Lista de verificación final

- [ ] Enlace enviado al docente (`c31105@utep.edu.pe`) antes del 06/12/2026, 23:59.
- [ ] Release `v1.0` creado sobre `main` (tag antiguo borrado).
- [ ] Integrantes cargados en el README con nombre, código y usuario de GitHub.
- [ ] Cada integrante con commits propios y mensajes descriptivos en el repo.
- [ ] `TODO OK (25 comprobaciones)` verificado en la computadora donde se va a exponer.
