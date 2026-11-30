package pasteleriamicecy.patrones.singleton;

import pasteleriamicecy.servicio.RegistradorVentas;

/**
 * PATRÓN SINGLETON (creacional) - rol: SINGLETON.
 * Caja única de la pastelería: hay una sola instancia en todo el programa, así el
 * total de ventas del día no se duplica ni se pierde. El constructor es privado y
 * el acceso es mediante {@link #getInstancia()}.
 */
public final class CajaPasteleria implements RegistradorVentas {
    private static final CajaPasteleria INSTANCIA = new CajaPasteleria();
    private double totalVentasDia;
    private int numeroVentas;

    private CajaPasteleria() { }

    public static CajaPasteleria getInstancia() {
        return INSTANCIA;
    }

    @Override
    public synchronized void registrarVenta(double monto) {
        if (monto < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo.");
        }
        totalVentasDia += monto;
        numeroVentas++;
    }

    public synchronized double getTotalVentasDia() { return Math.round(totalVentasDia * 100.0) / 100.0; }
    public synchronized int getNumeroVentas() { return numeroVentas; }

    /** Pone la caja en cero (inicio de un nuevo día). */
    public synchronized void reiniciar() {
        totalVentasDia = 0.0;
        numeroVentas = 0;
    }
}
