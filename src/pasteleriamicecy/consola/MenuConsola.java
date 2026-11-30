package pasteleriamicecy.consola;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import pasteleriamicecy.modelo.Pedido;
import pasteleriamicecy.modelo.Postre;
import pasteleriamicecy.patrones.builder.TortaPersonalizada;
import pasteleriamicecy.patrones.factory.FabricaPostres;
import pasteleriamicecy.patrones.singleton.CajaPasteleria;
import pasteleriamicecy.servicio.ServicioPedidos;

/** Interfaz de consola del sistema de pedidos y ventas de Pastelería Mi Cecy. */
public class MenuConsola {
    private final Scanner in;
    private final PrintStream out;
    private final List<FabricaPostres> cocinas;
    private final ServicioPedidos servicio;
    private final CajaPasteleria caja;

    public MenuConsola(Scanner in, PrintStream out, List<FabricaPostres> cocinas,
                       ServicioPedidos servicio, CajaPasteleria caja) {
        this.in = in;
        this.out = out;
        this.cocinas = cocinas;
        this.servicio = servicio;
        this.caja = caja;
    }

    public void ejecutar() {
        out.println("=== Sistema de pedidos - Pastelería Mi Cecy ===");
        while (true) {
            out.println();
            out.println("1. Ver carta");
            out.println("2. Nuevo pedido");
            out.println("3. Ver pedidos del día");
            out.println("4. Cobrar un pedido");
            out.println("5. Cierre de caja");
            out.println("0. Salir");
            String opcion = leer("Elija una opción: ");
            if (opcion == null || opcion.equals("0")) {
                out.println("Hasta luego.");
                return;
            }
            try {
                switch (opcion) {
                    case "1": verCarta(); break;
                    case "2": nuevoPedido(); break;
                    case "3": verPedidos(); break;
                    case "4": cobrar(); break;
                    case "5": cierreDeCaja(); break;
                    default: out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                out.println("No se pudo completar: " + e.getMessage());
            }
        }
    }

    private void verCarta() {
        out.println("-- Carta --");
        for (FabricaPostres cocina : cocinas) {
            out.println(cocina.area() + ":");
            for (String v : cocina.variantes()) {
                Postre p = cocina.prepararPostre(v);
                out.println(String.format(Locale.US, "  - %-28s S/ %6.2f", p.getNombre(), p.getPrecioBase()));
            }
        }
        out.println("Torta personalizada (a pedido): precio acordado con el cliente.");
    }

    private void nuevoPedido() {
        String cliente = leer("Nombre del cliente: ");
        Pedido pedido = servicio.crearPedido(cliente);
        out.println("Pedido " + pedido.getId() + " creado para " + pedido.getCliente() + ".");
        while (true) {
            out.println("Agregar al pedido:");
            for (int i = 0; i < cocinas.size(); i++) {
                out.println("  " + (i + 1) + ". " + cocinas.get(i).area());
            }
            int personalizada = cocinas.size() + 1;
            out.println("  " + personalizada + ". Torta personalizada");
            out.println("  0. Terminar pedido");
            String op = leer("Opción: ");
            if (op == null || op.equals("0")) break;
            try {
                int n = Integer.parseInt(op.trim());
                if (n >= 1 && n <= cocinas.size()) {
                    agregarDeCocina(pedido, cocinas.get(n - 1));
                } else if (n == personalizada) {
                    pedido.agregar(armarTortaPersonalizada());
                    out.println("Torta personalizada agregada.");
                } else {
                    out.println("Opción no válida.");
                }
            } catch (NumberFormatException e) {
                out.println("Escriba un número.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                out.println("No se pudo agregar: " + e.getMessage());
            }
        }
        out.println(String.format(Locale.US, "Pedido %d: %d producto(s), total S/ %.2f (pendiente de cobro).",
                pedido.getId(), pedido.getItems().size(), pedido.total()));
    }

    private void agregarDeCocina(Pedido pedido, FabricaPostres cocina) {
        List<String> variantes = cocina.variantes();
        for (int i = 0; i < variantes.size(); i++) {
            out.println("    " + (i + 1) + ". " + variantes.get(i));
        }
        int v = Integer.parseInt(leer("Variante: ").trim());
        if (v < 1 || v > variantes.size()) {
            throw new IllegalArgumentException("Variante no válida.");
        }
        int cantidad = Integer.parseInt(leer("Cantidad: ").trim());
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1.");
        }
        for (int i = 0; i < cantidad; i++) {
            pedido.agregar(cocina.prepararPostre(variantes.get(v - 1)));
        }
        out.println(cantidad + " x " + variantes.get(v - 1) + " agregado(s).");
    }

    private Postre armarTortaPersonalizada() {
        out.println("(deje vacío un dato para usar el valor por defecto)");
        TortaPersonalizada.Builder b = new TortaPersonalizada.Builder();
        String bizcocho = leer("Bizcocho: ");
        if (!bizcocho.isBlank()) b.conBizcocho(bizcocho);
        String relleno = leer("Relleno: ");
        if (!relleno.isBlank()) b.conRelleno(relleno);
        String cobertura = leer("Cobertura: ");
        if (!cobertura.isBlank()) b.conCobertura(cobertura);
        String mensaje = leer("Mensaje: ");
        if (!mensaje.isBlank()) b.conMensaje(mensaje);
        fijarPrecioAcordado(b);
        return b.build();
    }

    /** El precio de una torta a pedido se acuerda con el cliente: se pregunta hasta tener una cifra válida. */
    private void fijarPrecioAcordado(TortaPersonalizada.Builder b) {
        while (true) {
            String entrada = leer("Precio acordado (S/): ");
            if (entrada == null || entrada.isBlank()) {
                out.println("El precio es obligatorio: la torta a pedido no tiene precio fijo. Escriba la cifra acordada.");
                continue;
            }
            try {
                b.conPrecio(Double.parseDouble(entrada.trim()));
                return;
            } catch (NumberFormatException e) {
                out.println("Escriba un número, por ejemplo 68 o 68.50.");
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }

    private void verPedidos() {
        if (servicio.listar().isEmpty()) {
            out.println("Aún no hay pedidos.");
            return;
        }
        for (Pedido p : servicio.listar()) {
            out.println(String.format(Locale.US, "Pedido %d | %s | %s | %d producto(s) | S/ %.2f",
                    p.getId(), p.getCliente(), p.getEstado(), p.getItems().size(), p.total()));
            for (Postre item : p.getItems()) {
                out.println("    - " + item.getNombre());
            }
        }
    }

    private void cobrar() {
        int id = Integer.parseInt(leer("Número de pedido: ").trim());
        double monto = servicio.cobrar(id);
        out.println(String.format(Locale.US, "Pedido %d cobrado: S/ %.2f", id, monto));
    }

    private void cierreDeCaja() {
        out.println(String.format(Locale.US, "Ventas cobradas: %d | Total acumulado en caja hoy: S/ %.2f",
                caja.getNumeroVentas(), caja.getTotalVentasDia()));
    }

    private String leer(String mensaje) {
        out.print(mensaje);
        out.flush();
        if (!in.hasNextLine()) return null;
        return in.nextLine();
    }
}
