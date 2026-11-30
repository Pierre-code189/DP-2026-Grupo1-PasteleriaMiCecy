package pasteleriamicecy.servicio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import pasteleriamicecy.modelo.EstadoPedido;
import pasteleriamicecy.modelo.Pedido;

/** Gestiona los pedidos del día: los crea, los lista y los cobra. */
public class ServicioPedidos {
    private final RegistradorVentas registrador;
    private final List<Pedido> pedidos = new ArrayList<>();
    private int siguienteId = 1;

    public ServicioPedidos(RegistradorVentas registrador) {
        if (registrador == null) {
            throw new IllegalArgumentException("Se requiere un registrador de ventas.");
        }
        this.registrador = registrador;
    }

    public Pedido crearPedido(String cliente) {
        Pedido pedido = new Pedido(siguienteId++, cliente);
        pedidos.add(pedido);
        return pedido;
    }

    public List<Pedido> listar() { return Collections.unmodifiableList(pedidos); }

    public Optional<Pedido> buscar(int id) {
        return pedidos.stream().filter(p -> p.getId() == id).findFirst();
    }

    /** Cobra el pedido: lo anota en caja y lo marca como cobrado. Devuelve el monto cobrado. */
    public double cobrar(int id) {
        Pedido pedido = buscar(id).orElseThrow(() -> new IllegalArgumentException("No existe el pedido " + id));
        if (pedido.getEstado() == EstadoPedido.COBRADO) {
            throw new IllegalStateException("El pedido " + id + " ya fue cobrado.");
        }
        if (pedido.getItems().isEmpty()) {
            throw new IllegalStateException("El pedido " + id + " no tiene productos.");
        }
        double total = pedido.total();
        registrador.registrarVenta(total);
        pedido.marcarCobrado();
        return total;
    }
}
