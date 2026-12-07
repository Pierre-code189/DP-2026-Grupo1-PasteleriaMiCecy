package pasteleriamicecy.patrones.factory;

import pasteleriamicecy.modelo.Postre;

/** FACTORY METHOD - rol: CONCRETE PRODUCT. */
public class TortaZanahoria implements Postre {
    @Override public String getNombre() { return "Torta de Zanahoria"; }
    @Override public double getPrecioBase() { return 48.0; }
}
