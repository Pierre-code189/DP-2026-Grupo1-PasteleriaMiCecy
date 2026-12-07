# Pastelería Mi Cecy – Sistema de pedidos y ventas

## 1. Integrantes
| Nombre | Código | Usuario de GitHub |
|---|---|---|
| Juan Valentin Godos Periche | U24306622 | juanv-detalles |
| Eswin Jesus Guevara Carhuapoma | U24310183 | eswining |
| Felipe Parra Oliva | U24234000 | FelipeParraOliva |
| Gian Pierre Sernaqué Wong | U23200677 | Pierre-code189 |

Curso: Diseño de Patrones – UTP.

## 2. Problema que resuelve
Una pastelería atiende pedidos con productos de distintas áreas (tortas y bocaditos) y tortas
hechas a pedido con muchos datos opcionales. Necesita registrar cada pedido, cobrarlo una sola
vez y saber cuánto vendió en el día. El sistema es una aplicación de consola con un menú:
ver carta, nuevo pedido, ver pedidos, cobrar pedido y cierre de caja.
Los precios son valores de ejemplo.

## 3. Patrones aplicados
Son los patrones presentados en el primer avance: Singleton, Factory Method y Builder.

### 3.0 Singleton (creacional)
- **Problema:** el total de ventas del día debe vivir en un solo lugar; si hubiera varias cajas, las ventas se duplicarían o se perderían.
- **Solución:** `CajaPasteleria` tiene constructor privado, una instancia estática y se obtiene con `getInstancia()`; sus métodos están sincronizados.
- **Participantes:**

| Rol | Clase |
|---|---|
| Singleton | `CajaPasteleria` |

- **Ventajas:** un único estado de caja, acceso global controlado.
- **Desventajas:** estado global que dificulta las pruebas; por eso `ServicioPedidos` recibe un `RegistradorVentas` (interfaz) y no depende de la clase concreta.

### 3.1 Factory Method (creacional)
- **Problema:** cada área de la cocina prepara productos distintos y el resto del sistema no debe
  depender de las clases concretas ni cambiar cuando aparece un producto o área nueva.
- **Solución:** `FabricaPostres` declara el método de fábrica `crearPostre(variante)`; cada
  fábrica concreta decide qué `Postre` instancia.
- **Participantes:**

| Rol | Clase |
|---|---|
| Creator | `FabricaPostres` |
| ConcreteCreator | `FabricaTortas`, `FabricaBocaditos` |
| Product | `Postre` |
| ConcreteProduct | `TortaChocolate`, `TortaTresLeches`, `TortaZanahoria`, `EmpanadaManjar`, `Alfajor` |

- **Ventajas:** agregar un área nueva es crear una fábrica; agregar un producto nuevo es una
  clase y una línea en su fábrica, y el menú y los pedidos no cambian (así se agregó
  `TortaZanahoria` a `FabricaTortas`, con su comprobación en las pruebas).
- **Desventajas:** más clases; cada producto nuevo exige una clase y una línea en su fábrica.

### 3.2 Builder (creacional)
- **Problema:** la torta personalizada tiene cinco datos (bizcocho, relleno, cobertura, mensaje,
  precio), casi todos opcionales. Un constructor con cinco parámetros es confuso y propenso a errores.
- **Solución:** `TortaPersonalizada.Builder` arma la torta paso a paso, aplica valores por defecto y
  valida cada dato; `build()` entrega el objeto inmutable.
- **Participantes:**

| Rol | Clase |
|---|---|
| Builder | `TortaPersonalizada.Builder` |
| Product | `TortaPersonalizada` |

- **Ventajas:** código legible, valores por defecto, validación en un solo lugar.
- **Nota del menú:** el precio de la torta personalizada se acuerda con el cliente; si se deja
  vacío, el menú lo vuelve a preguntar. La caja nunca asume una cifra que nadie acordó.
- **Desventajas:** código adicional para la clase interna.

### Antes y después (Builder)
```java
// Sin patrón: ¿qué es cada argumento?
new TortaPersonalizada("Red Velvet", "Manjar de la casa", "Buttercream suave", "¡Feliz día!", 68.0);

// Con Builder: solo se indica lo que cambia
new TortaPersonalizada.Builder().conBizcocho("Red Velvet").conPrecio(68.0).build();
```

## 4. Principios SOLID
- **S:** `CajaPasteleria` solo acumula ventas; `ServicioPedidos` gestiona pedidos; `MenuConsola` solo interactúa con el usuario.
- **O:** una nueva cocina se agrega extendiendo `FabricaPostres`, sin modificar las existentes.
- **L:** cualquier `Postre` (incluida `TortaPersonalizada`) se puede agregar a un pedido.
- **I:** `Postre` y `RegistradorVentas` son interfaces pequeñas.
- **D:** `ServicioPedidos` depende de `RegistradorVentas`, no de `CajaPasteleria`.

## 5. Diagrama de clases
![Diagrama de clases](docs/diagrama-clases.png)

Naranja: Factory Method. Azul: Builder. Verde: Singleton. Lila: resto del sistema.

## 6. Cómo compilar y ejecutar
**NetBeans (JDK 21):** abrir el proyecto y ejecutar `pasteleriamicecy.Main`.
Para las comprobaciones automáticas, ejecutar `pasteleriamicecy.pruebas.Verificaciones` (debe decir `TODO OK`).

**Terminal:**
```bash
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes $(find src -name '*.java')
java -cp build/classes pasteleriamicecy.Main
java -cp build/classes pasteleriamicecy.pruebas.Verificaciones
```

## 7. Capturas de pantalla
Ejecución del sistema desde la terminal (`pasteleriamicecy.Main`).

**Carta con el catálogo de ambas cocinas:**
![Carta del sistema](docs/captura-carta.png)

**Nuevo pedido con una torta personalizada armada con Builder y listado de pedidos del día:**
![Nuevo pedido](docs/captura-pedido.png)

**Cobro del pedido y cierre de caja con el total acumulado:**
![Cobro y cierre de caja](docs/captura-cobro.png)
