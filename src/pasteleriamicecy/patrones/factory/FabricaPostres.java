package pasteleriamicecy.patrones.factory;

import java.util.List;
import java.util.Locale;
import pasteleriamicecy.modelo.Postre;

/**
 * PATRÓN FACTORY METHOD (creacional) - rol: CREATOR.
 * Declara el método de fábrica {@link #crearPostre(String)}; cada fábrica concreta
 * decide qué clase de Postre (Product) instancia. {@link #prepararPostre(String)}
 * es la operación común que usa el método de fábrica sin conocer la clase concreta.
 */
public abstract class FabricaPostres {
    /** FACTORY METHOD: lo implementan los ConcreteCreator. */
    protected abstract Postre crearPostre(String variante);

    /** Variantes que esta cocina sabe preparar (en minúsculas). */
    public abstract List<String> variantes();

    /** Nombre del área, para mostrar en el menú. */
    public abstract String area();

    public final Postre prepararPostre(String variante) {
        String clave = variante == null ? "" : variante.trim().toLowerCase(Locale.ROOT);
        if (!variantes().contains(clave)) {
            throw new IllegalArgumentException("No disponible en " + area() + ": " + variante);
        }
        return crearPostre(clave);
    }
}
