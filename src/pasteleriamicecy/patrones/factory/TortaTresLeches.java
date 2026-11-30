package pasteleriamicecy.patrones.factory;

import pasteleriamicecy.modelo.Postre;

/** FACTORY METHOD - rol: CONCRETE PRODUCT. */
public class TortaTresLeches implements Postre {
    @Override public String getNombre() { return "Torta Tres Leches"; }
    @Override public double getPrecioBase() { return 52.0; }
}
