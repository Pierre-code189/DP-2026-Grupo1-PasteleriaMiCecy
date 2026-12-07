# Fichas de patrones – Pastelería Mi Cecy

Tres fichas, una por patrón aplicado. Los nombres de clase corresponden al código del
repositorio (`src/pasteleriamicecy/`) y las comprobaciones a la clase
`pasteleriamicecy.pruebas.Verificaciones` (25 comprobaciones, `TODO OK`).

---

## Ficha 1 — Singleton

| Campo | Contenido |
|---|---|
| Patrón | Singleton (creacional) |
| Problema | El total de ventas del día debe existir en un solo lugar; con varias cajas sueltas las ventas se duplicarían o se perderían. |
| Solución | `CajaPasteleria` es una clase `final` con constructor privado y una única instancia estática creada al cargar la clase; el acceso es por `CajaPasteleria.getInstancia()`. Todos sus métodos son `synchronized` para que el total no se corrompa. |
| Participantes | **Singleton:** `CajaPasteleria` |
| Dónde en el código | `patrones/singleton/CajaPasteleria.java` |
| Cómo se conecta | `ServicioPedidos` la recibe como su registrador de ventas en `Main`; además implementa la interfaz `RegistradorVentas`. |
| Comprobación | «la caja es única» (compara dos llamadas a `getInstancia()`), «la caja rechaza montos negativos», «cobrar anota en caja». |
| Ventajas | Un único estado de caja; acceso global controlado. |
| Desventajas | Estado global difícil de aislar en pruebas; por eso el servicio depende de la interfaz `RegistradorVentas` y no de la clase concreta. |

---

## Ficha 2 — Factory Method

| Campo | Contenido |
|---|---|
| Patrón | Factory Method (creacional) |
| Problema | Cada área de la cocina prepara productos distintos; el menú y los pedidos no deben depender de clases concretas ni cambiar cuando aparece un producto o área nueva. |
| Solución | `FabricaPostres` (clase abstracta) declara el método de fábrica protegido `crearPostre(variante)` y una operación común `final prepararPostre(variante)` que valida la variante contra `variantes()` y delega en el método de fábrica. Cada fábrica concreta decide qué producto instanciar. |
| Participantes | **Creator:** `FabricaPostres` · **ConcreteCreator:** `FabricaTortas`, `FabricaBocaditos` · **Product:** `Postre` (interfaz) · **ConcreteProduct:** `TortaChocolate`, `TortaTresLeches`, `TortaZanahoria`, `EmpanadaManjar`, `Alfajor` |
| Dónde en el código | `patrones/factory/` (una clase por rol) |
| Cómo se conecta | `Main` arma la lista de cocinas `List.of(new FabricaTortas(), new FabricaBocaditos())`; `MenuConsola` solo conoce `FabricaPostres` y `Postre`. |
| Comprobación | «la fábrica de tortas crea tortas», «la fábrica de bocaditos crea bocaditos», «una fábrica rechaza lo que no prepara», «se agrega una fábrica nueva sin tocar las existentes» (fábrica anónima), «se agrega una torta nueva a la fábrica de tortas» (`TortaZanahoria`). |
| Ventajas | Agregar un área es crear una fábrica; agregar un producto es una clase y una línea en su fábrica; el menú no cambia. |
| Desventajas | Más clases; cada producto nuevo exige su clase y su línea en el `switch` de la fábrica. |

---

## Ficha 3 — Builder

| Campo | Contenido |
|---|---|
| Patrón | Builder (creacional) |
| Problema | La torta personalizada tiene cinco datos (bizcocho, relleno, cobertura, mensaje, precio), casi todos opcionales; un constructor de cinco parámetros es confuso y propenso a errores. |
| Solución | `TortaPersonalizada.Builder` arma la torta paso a paso con métodos `conBizcocho`, `conRelleno`, `conCobertura`, `conMensaje` y `conPrecio` (encadenables); aplica valores por defecto (bizcocho «Vainilla clásico», relleno «Manjar de la casa», cobertura «Buttercream suave», mensaje «¡Feliz día!»), valida cada dato y `build()` entrega el objeto inmutable. |
| Participantes | **Builder:** `TortaPersonalizada.Builder` · **Product:** `TortaPersonalizada` |
| Dónde en el código | `patrones/builder/TortaPersonalizada.java` (el Builder es clase interna estática) |
| Cómo se conecta | `MenuConsola.armarTortaPersonalizada()` lo usa: los campos de texto que el usuario deja vacíos toman el valor por defecto, y el precio — que no tiene valor por defecto en el menú — se acuerda con el cliente y se vuelve a pedir hasta tener una cifra válida. |
| Comprobación | «valores por defecto», «valores elegidos» (bizcocho «Red Velvet» y precio 68), «el Builder rechaza precio inválido» (0), «el Builder rechaza texto vacío». |
| Ventajas | Código legible; valores por defecto; validación concentrada en un solo lugar. |
| Desventajas | Código adicional por la clase interna. |
