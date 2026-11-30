package pasteleriamicecy.modelo;

/** Contrato común de todo lo que se vende en la pastelería (Product del Factory Method). */
public interface Postre {
    String getNombre();
    double getPrecioBase();
}
