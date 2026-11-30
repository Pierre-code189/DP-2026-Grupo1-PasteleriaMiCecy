package pasteleriamicecy.patrones.factory;

import pasteleriamicecy.modelo.Postre;

/** FACTORY METHOD - rol: CONCRETE PRODUCT. */
public class Alfajor implements Postre {
    @Override public String getNombre() { return "Alfajor de Maicena"; }
    @Override public double getPrecioBase() { return 3.5; }
}
