package pasteleriamicecy.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pedido de un cliente: lista de postres y su estado. */
public class Pedido {
    private final int id;
    private final String cliente;
    private final List<Postre> items = new ArrayList<>();
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    public Pedido(int id, String cliente) {
        if (cliente == null || cliente.isBlank()) {
            throw new IllegalArgumentException("El cliente no puede estar vacío.");
        }
        this.id = id;
        this.cliente = cliente.trim();
    }

    public int getId() { return id; }
    public String getCliente() { return cliente; }
    public EstadoPedido getEstado() { return estado; }
    public List<Postre> getItems() { return Collections.unmodifiableList(items); }

    public void agregar(Postre postre) {
        if (estado == EstadoPedido.COBRADO) {
            throw new IllegalStateException("El pedido ya fue cobrado.");
        }
        items.add(postre);
    }

    public double total() {
        double suma = 0;
        for (Postre p : items) suma += p.getPrecioBase();
        return Math.round(suma * 100.0) / 100.0;
    }

    public void marcarCobrado() {
        if (estado == EstadoPedido.COBRADO) {
            throw new IllegalStateException("El pedido ya fue cobrado.");
        }
        estado = EstadoPedido.COBRADO;
    }
}
