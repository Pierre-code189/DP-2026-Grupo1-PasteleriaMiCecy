package pasteleriamicecy.patrones.factory;

import java.util.List;
import pasteleriamicecy.modelo.Postre;

/** FACTORY METHOD - rol: CONCRETE CREATOR de tortas. */
public class FabricaTortas extends FabricaPostres {
    @Override
    protected Postre crearPostre(String variante) {
        switch (variante) {
            case "chocolate": return new TortaChocolate();
            case "tres leches": return new TortaTresLeches();
            case "zanahoria": return new TortaZanahoria();
            default: throw new IllegalArgumentException("Variante desconocida: " + variante);
        }
    }

    @Override public List<String> variantes() { return List.of("chocolate", "tres leches", "zanahoria"); }
    @Override public String area() { return "Tortas"; }
}
