package pasteleriamicecy.pruebas;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;
import pasteleriamicecy.consola.MenuConsola;
import pasteleriamicecy.modelo.Pedido;
import pasteleriamicecy.modelo.Postre;
import pasteleriamicecy.patrones.builder.TortaPersonalizada;
import pasteleriamicecy.patrones.factory.Alfajor;
import pasteleriamicecy.patrones.factory.FabricaBocaditos;
import pasteleriamicecy.patrones.factory.FabricaPostres;
import pasteleriamicecy.patrones.factory.FabricaTortas;
import pasteleriamicecy.patrones.factory.TortaChocolate;
import pasteleriamicecy.patrones.factory.TortaZanahoria;
import pasteleriamicecy.patrones.singleton.CajaPasteleria;
import pasteleriamicecy.servicio.ServicioPedidos;

/** Comprobaciones automáticas. Ejecutar este archivo: debe terminar con "TODO OK". */
public class Verificaciones {
    private static int total = 0;

    private static void comprobar(boolean condicion, String nombre) {
        total++;
        if (!condicion) throw new AssertionError("FALLO: " + nombre);
    }

    private static boolean falla(Runnable r) {
        try { r.run(); return false; } catch (RuntimeException e) { return true; }
    }

    private static boolean igual(double a, double b) { return Math.abs(a - b) < 0.0001; }

    public static void main(String[] args) {
        // Factory Method
        FabricaPostres tortas = new FabricaTortas();
        FabricaPostres bocaditos = new FabricaBocaditos();
        comprobar(tortas.prepararPostre("chocolate") instanceof TortaChocolate, "la fábrica de tortas crea tortas");
        comprobar(bocaditos.prepararPostre("Alfajor") instanceof Alfajor, "la fábrica de bocaditos crea bocaditos");
        comprobar(falla(() -> tortas.prepararPostre("alfajor")), "una fábrica rechaza lo que no prepara");
        FabricaPostres bebidas = new FabricaPostres() {
            @Override protected Postre crearPostre(String v) { return new Alfajor(); }
            @Override public List<String> variantes() { return List.of("x"); }
            @Override public String area() { return "Nueva"; }
        };
        comprobar(bebidas.prepararPostre("x") != null, "se agrega una fábrica nueva sin tocar las existentes");
        comprobar(tortas.prepararPostre("zanahoria") instanceof TortaZanahoria, "se agrega una torta nueva a la fábrica de tortas");

        // Builder
        TortaPersonalizada porDefecto = new TortaPersonalizada.Builder().build();
        comprobar(porDefecto.toString().contains("Vainilla clásico") && igual(porDefecto.getPrecioBase(), 50), "valores por defecto");
        TortaPersonalizada elegida = new TortaPersonalizada.Builder().conBizcocho(" Red Velvet ").conPrecio(68).build();
        comprobar(elegida.getNombre().contains("Red Velvet") && igual(elegida.getPrecioBase(), 68), "valores elegidos");
        comprobar(falla(() -> new TortaPersonalizada.Builder().conPrecio(0)), "el Builder rechaza precio inválido");
        comprobar(falla(() -> new TortaPersonalizada.Builder().conRelleno("  ")), "el Builder rechaza texto vacío");

        // Pedidos y caja
        // Singleton
        comprobar(CajaPasteleria.getInstancia() == CajaPasteleria.getInstancia(), "la caja es única");
        CajaPasteleria caja = CajaPasteleria.getInstancia();
        caja.reiniciar();
        comprobar(falla(() -> caja.registrarVenta(-1)), "la caja rechaza montos negativos");
        ServicioPedidos servicio = new ServicioPedidos(caja);
        Pedido p = servicio.crearPedido("Ana");
        p.agregar(tortas.prepararPostre("tres leches"));
        p.agregar(bocaditos.prepararPostre("empanada"));
        p.agregar(elegida);
        comprobar(igual(p.total(), 52 + 4.5 + 68), "el pedido suma sus productos");
        comprobar(igual(servicio.cobrar(p.getId()), 124.5) && igual(caja.getTotalVentasDia(), 124.5), "cobrar anota en caja");
        comprobar(falla(() -> servicio.cobrar(p.getId())), "no se cobra dos veces");
        Pedido vacio = servicio.crearPedido("Luis");
        comprobar(falla(() -> servicio.cobrar(vacio.getId())), "no se cobra un pedido vacío");
        comprobar(falla(() -> servicio.cobrar(99)), "no se cobra un pedido inexistente");
        comprobar(falla(() -> p.agregar(new Alfajor())), "no se agrega a un pedido cobrado");
        final double[] acumulado = {0};
        ServicioPedidos conOtraCaja = new ServicioPedidos(m -> acumulado[0] += m);
        Pedido q = conOtraCaja.crearPedido("Rosa");
        q.agregar(new Alfajor());
        conOtraCaja.cobrar(q.getId());
        comprobar(igual(acumulado[0], 3.5), "el servicio funciona con cualquier registrador de ventas");

        // Menú completo (flujo de un cliente)
        String entrada = String.join("\n",
                "2", "Marta",
                "1", "1", "2",           // tortas, chocolate, 2 unidades
                "2", "2", "1",           // bocaditos, alfajor, 1 unidad
                "3", "Red Velvet", "", "", "", "68",   // personalizada
                "0",
                "4", "1",
                "5", "0") + "\n";
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        CajaPasteleria caja2 = CajaPasteleria.getInstancia();
        caja2.reiniciar();
        new MenuConsola(new Scanner(entrada), new PrintStream(buffer, true, java.nio.charset.StandardCharsets.UTF_8),
                List.of(new FabricaTortas(), new FabricaBocaditos()), new ServicioPedidos(caja2), caja2).ejecutar();
        String salida = buffer.toString(java.nio.charset.StandardCharsets.UTF_8);
        comprobar(salida.contains("Pedido 1 cobrado: S/ 161.50"), "el menú cobra el pedido (2x45 + 3.5 + 68)");
        comprobar(salida.contains("Total acumulado en caja hoy: S/ 161.50"), "el cierre de caja suma lo cobrado");

        // Acuerdo del precio de la torta a pedido en el menú
        // (escenario 1: precio con letras -> avisa y vuelve a preguntar)
        String entradaPrecio1 = String.join("\n",
                "2", "Beto",
                "3", "Vainilla", "", "", "", "abc", "68.5",
                "0",
                "0") + "\n";
        ByteArrayOutputStream bufferPrecio1 = new ByteArrayOutputStream();
        CajaPasteleria caja3 = CajaPasteleria.getInstancia();
        caja3.reiniciar();
        new MenuConsola(new Scanner(entradaPrecio1), new PrintStream(bufferPrecio1, true, java.nio.charset.StandardCharsets.UTF_8),
                List.of(new FabricaTortas(), new FabricaBocaditos()), new ServicioPedidos(caja3), caja3).ejecutar();
        String salidaPrecio1 = bufferPrecio1.toString(java.nio.charset.StandardCharsets.UTF_8);
        comprobar(salidaPrecio1.contains("Escriba un número"), "el menú avisa cuando el precio no es un número");
        comprobar(salidaPrecio1.contains("Pedido 1: 1 producto(s), total S/ 68.50"), "el menú acepta el precio acordado corregido");

        // (escenario 2: dejar el precio vacío -> es obligatorio, lo vuelve a pedir)
        String entradaPrecio2 = String.join("\n",
                "2", "Carmen",
                "3", "", "", "", "", "", "68",
                "0",
                "0") + "\n";
        ByteArrayOutputStream bufferPrecio2 = new ByteArrayOutputStream();
        caja3.reiniciar();
        new MenuConsola(new Scanner(entradaPrecio2), new PrintStream(bufferPrecio2, true, java.nio.charset.StandardCharsets.UTF_8),
                List.of(new FabricaTortas(), new FabricaBocaditos()), new ServicioPedidos(caja3), caja3).ejecutar();
        String salidaPrecio2 = bufferPrecio2.toString(java.nio.charset.StandardCharsets.UTF_8);
        comprobar(salidaPrecio2.contains("El precio es obligatorio"), "el precio de la torta a pedido es obligatorio");

        // (escenario 3: precio cero o negativo -> lo rechaza y vuelve a preguntar)
        String entradaPrecio3 = String.join("\n",
                "2", "Dora",
                "3", "", "", "", "", "0", "60",
                "0",
                "0") + "\n";
        ByteArrayOutputStream bufferPrecio3 = new ByteArrayOutputStream();
        caja3.reiniciar();
        new MenuConsola(new Scanner(entradaPrecio3), new PrintStream(bufferPrecio3, true, java.nio.charset.StandardCharsets.UTF_8),
                List.of(new FabricaTortas(), new FabricaBocaditos()), new ServicioPedidos(caja3), caja3).ejecutar();
        String salidaPrecio3 = bufferPrecio3.toString(java.nio.charset.StandardCharsets.UTF_8);
        comprobar(salidaPrecio3.contains("El precio debe ser mayor que cero"), "el menú rechaza un precio menor o igual a cero");
        comprobar(salidaPrecio3.contains("Pedido 1: 1 producto(s), total S/ 60.00"), "el menú acepta la cifra corregida");

        System.out.println("TODO OK (" + total + " comprobaciones)");
    }
}
