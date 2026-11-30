package pasteleriamicecy.patrones.factory;

import java.util.List;
import pasteleriamicecy.modelo.Postre;

/** FACTORY METHOD - rol: CONCRETE CREATOR de bocaditos. */
public class FabricaBocaditos extends FabricaPostres {
    @Override
    protected Postre crearPostre(String variante) {
        switch (variante) {
            case "empanada": return new EmpanadaManjar();
            case "alfajor": return new Alfajor();
            default: throw new IllegalArgumentException("Variante desconocida: " + variante);
        }
    }

    @Override public List<String> variantes() { return List.of("empanada", "alfajor"); }
    @Override public String area() { return "Bocaditos"; }
}
