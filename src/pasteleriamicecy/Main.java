package pasteleriamicecy;

import java.util.List;
import java.util.Scanner;
import pasteleriamicecy.consola.MenuConsola;
import pasteleriamicecy.patrones.factory.FabricaBocaditos;
import pasteleriamicecy.patrones.factory.FabricaPostres;
import pasteleriamicecy.patrones.factory.FabricaTortas;
import pasteleriamicecy.patrones.singleton.CajaPasteleria;
import pasteleriamicecy.servicio.ServicioPedidos;

/** Punto de entrada: arma las piezas del sistema y abre el menú. */
public class Main {
    public static void main(String[] args) {
        CajaPasteleria caja = CajaPasteleria.getInstancia();
        ServicioPedidos servicio = new ServicioPedidos(caja);
        List<FabricaPostres> cocinas = List.of(new FabricaTortas(), new FabricaBocaditos());
        new MenuConsola(new Scanner(System.in), System.out, cocinas, servicio, caja).ejecutar();
    }
}
