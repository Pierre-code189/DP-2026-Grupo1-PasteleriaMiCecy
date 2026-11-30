package pasteleriamicecy.patrones.factory;

import pasteleriamicecy.modelo.Postre;

/** FACTORY METHOD - rol: CONCRETE PRODUCT. */
public class EmpanadaManjar implements Postre {
    @Override public String getNombre() { return "Empanada de Manjarblanco"; }
    @Override public double getPrecioBase() { return 4.5; }
}
