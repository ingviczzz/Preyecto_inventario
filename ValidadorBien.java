package inventario;

import java.util.ArrayList;
import java.util.List;

public class ValidadorBien {

    // valida que los campos no vengan vacios
    public static List<String> validar(Bien b) {
        List<String> errores = new ArrayList<>();

        if (b == null) {
            errores.add("No llegaron datos del formulario.");
            return errores;
        }

        String cod = limpiar(b.getCodigo()).toUpperCase();
        String nom = limpiar(b.getNombre());
        String cat = limpiar(b.getCategoria());

        b.setCodigo(cod);
        b.setNombre(nom);
        if (cat.isEmpty()) {
            b.setCategoria("Alimentos");
        } else {
            b.setCategoria(cat);
        }


        if (cod.isEmpty()) {
            errores.add("El código del bien es obligatorio.");
        } else if (!cod.matches("INV-[0-9-]+")) {
            errores.add("El código debe empezar con INV- seguido de números (ej. INV-2026-01).");
        }

        if (nom.isEmpty()) {
            errores.add("La descripción del bien es obligatoria.");
        } else if (nom.length() > 80) {
            errores.add("La descripción es muy larga (máximo 80 caracteres).");
        }

        if (b.getCantidad() < 1) {
            errores.add("La cantidad debe ser mínimo 1.");
        } else if (b.getCantidad() > 5000) {
            errores.add("La cantidad máxima permitida es 5000.");
        }

        return errores;
    }


    public static String limpiar(String txt) {
        if (txt == null) return "";
        return txt.trim();
    }

    // escapamos simbolos para que no metan scripts en los textos
    public static String escaparHtml(String txt) {
        if (txt == null) {
            return "";
        }
        String comilla = String.valueOf((char) 34);
        return txt.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace(comilla, "&quot;")
                  .replace("'", "&#x27;");
    }
}
