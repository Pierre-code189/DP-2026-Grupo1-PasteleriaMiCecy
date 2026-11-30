package pasteleriamicecy.patrones.factory;

import pasteleriamicecy.modelo.Postre;

/** FACTORY METHOD - rol: CONCRETE PRODUCT. */
public class TortaChocolate implements Postre {
    @Override public String getNombre() { return "Torta de Chocolate Casera"; }
    @Override public double getPrecioBase() { return 45.0; }
}
