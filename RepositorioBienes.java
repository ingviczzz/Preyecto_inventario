package inventario;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RepositorioBienes {

    // lista sincronizada en memoria mientras aun no conectamos mysql
    private static final List<Bien> bienes = Collections.synchronizedList(new ArrayList<>());

    static {
        bienes.add(new Bien("INV-2026-01", "Arroz quintal 45kg", "Alimentos", 15));
        bienes.add(new Bien("INV-2026-02", "Pañales infantiles talla M", "Higiene", 10));
    }


    public static List<Bien> listar() {
        synchronized (bienes) {
            return new ArrayList<>(bienes);
        }
    }

    public static Bien buscarPorCodigo(String codigo) {
        if (codigo == null) return null;

        synchronized (bienes) {
            for (Bien item : bienes) {
                if (item.getCodigo().equalsIgnoreCase(codigo.trim())) {
                    return item;
                }
            }
        }
        return null;
    }

    public static boolean agregar(Bien nuevo) {
        synchronized (bienes) {
            if (buscarPorCodigo(nuevo.getCodigo()) != null) {
                return false;
            }
            bienes.add(nuevo);
            return true;
        }
    }


    public static int totalUnidades() {
        int total = 0;
        synchronized (bienes) {
            for (Bien item : bienes) {
                total = total + item.getCantidad();
            }
        }
        return total;
    }

}
