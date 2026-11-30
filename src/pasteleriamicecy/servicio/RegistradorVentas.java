package pasteleriamicecy.servicio;

/** Abstracción para registrar ventas sin acoplar el servicio a una caja concreta (principio D de SOLID). */
public interface RegistradorVentas {
    void registrarVenta(double monto);
}
