package inventario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/bienes")
public class BienServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        String ok = "";
        if ("1".equals(req.getParameter("ok"))) {
            ok = "Donación guardada correctamente en el inventario.";
        }

        String aviso = "";
        if ("1".equals(req.getParameter("minimo"))) {
            aviso = "Aviso de bodega: Se registró con stock mínimo (1 unidad).";
        }

        armarPagina(resp, new ArrayList<>(), ok, aviso, "", "", "Alimentos", "");
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        String cod = ValidadorBien.limpiar(req.getParameter("codigoBien")).toUpperCase();
        String nom = ValidadorBien.limpiar(req.getParameter("nombreBien"));
        String cat = ValidadorBien.limpiar(req.getParameter("categoria"));
        String cantStr = ValidadorBien.limpiar(req.getParameter("cantidad"));

        List<String> errores = new ArrayList<>();
        int cant = 0;

        try {
            cant = Integer.parseInt(cantStr);
        } catch (NumberFormatException e) {
            errores.add("La cantidad tiene que ser un número entero.");
        }

        Bien nuevo = new Bien(cod, nom, cat, cant);
        if (errores.isEmpty()) {
            errores.addAll(ValidadorBien.validar(nuevo));
        } else {
            if (cod.isEmpty() || !cod.matches("INV-[0-9-]+")) {
                errores.add(0, "El código debe empezar con INV- seguido de números (ej. INV-2026-01).");
            }
            if (nom.isEmpty()) {
                errores.add(1, "La descripción del bien es obligatoria.");
            }
        }

        if (!errores.isEmpty()) {
            resp.setStatus(400);
            armarPagina(resp, errores, "", "", cod, nom, cat, cantStr);
            return;
        }

        if (!RepositorioBienes.agregar(nuevo)) {
            errores.add("Ese código (" + ValidadorBien.escaparHtml(nuevo.getCodigo()) + ") ya existe en bodega.");
            resp.setStatus(409);
            armarPagina(resp, errores, "", "", cod, nom, cat, cantStr);
            return;
        }

        // redireccion para que al dar F5 no se vuelva a guardar repetido
        String ruta = req.getContextPath() + "/bienes?ok=1";
        if (cant == 1) {
            ruta = ruta + "&minimo=1";
        }
        resp.setStatus(303);
        resp.setHeader("Location", ruta);
    }


    private void armarPagina(HttpServletResponse resp, List<String> errores, String exito, String aviso,
                             String cod, String nom, String cat, String cant) throws IOException {

        PrintWriter out = resp.getWriter();

        out.println("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>");
        out.println("<title>Registro de Donaciones - Fundación Familia de Familias</title>");
        out.println("<link rel='stylesheet' href='estilos.css'></head><body><main>");

        out.println("<header><h1>Fundación Familia de Familias</h1>");
        out.println("<p>Sistema de Gestión de Inventarios — Ingreso de Donaciones</p></header>");

        out.println("<nav><a href='index.html'>Inicio</a> | ");
        out.println("<a href='bienvenida?usuario=Victor'>Bienvenida</a> | ");
        out.println("<a href='ciclo'>Actividad</a></nav>");

        if (!errores.isEmpty()) {
            out.println("<section class='caja-error'><p><strong>Revisa los siguientes datos:</strong></p><ul>");
            for (String e : errores) {
                out.println("<li>" + ValidadorBien.escaparHtml(e) + "</li>");
            }
            out.println("</ul></section>");
        }

        if (!exito.isEmpty()) {
            out.println("<p class='caja-exito'><strong>" + ValidadorBien.escaparHtml(exito) + "</strong></p>");
        }
        if (!aviso.isEmpty()) {
            out.println("<p class='aviso'><strong>" + ValidadorBien.escaparHtml(aviso) + "</strong></p>");
        }

        out.println("<form action='/inventario/bienes' method='post'>");
        out.println("<label for='codigoBien'>Código del bien:</label>");
        out.println("<input type='text' id='codigoBien' name='codigoBien' placeholder='Ej. INV-2026-03' value='" + ValidadorBien.escaparHtml(cod) + "'>");

        out.println("<label for='nombreBien'>Descripción del bien:</label>");
        out.println("<input type='text' id='nombreBien' name='nombreBien' placeholder='Ej. Arroz quintal 45kg' value='" + ValidadorBien.escaparHtml(nom) + "'>");

        out.println("<label for='categoria'>Categoría:</label>");
        out.println("<select id='categoria' name='categoria'>");
        out.println("<option value='Alimentos'" + ("Alimentos".equals(cat) ? " selected" : "") + ">Alimentos no perecibles</option>");
        out.println("<option value='Higiene'" + ("Higiene".equals(cat) ? " selected" : "") + ">Insumos de higiene</option>");
        out.println("<option value='Vestimenta'" + ("Vestimenta".equals(cat) ? " selected" : "") + ">Vestimenta y abrigo</option>");
        out.println("</select>");

        out.println("<label for='cantidad'>Cantidad recibida (unidades):</label>");
        out.println("<input type='text' id='cantidad' name='cantidad' placeholder='Ej. 15' value='" + ValidadorBien.escaparHtml(cant) + "'>");

        out.println("<button type='submit'>Guardar en inventario</button>");
        out.println("</form>");

        out.println("<section class='lista'><h2>Bienes registrados en bodega</h2>");
        out.println("<table><thead><tr><th>Código</th><th>Descripción</th><th>Categoría</th><th>Cantidad</th></tr></thead><tbody>");
        for (Bien b : RepositorioBienes.listar()) {
            out.println("<tr><td>" + ValidadorBien.escaparHtml(b.getCodigo()) + "</td>");
            out.println("<td>" + ValidadorBien.escaparHtml(b.getNombre()) + "</td>");
            out.println("<td>" + ValidadorBien.escaparHtml(b.getCategoria()) + "</td>");
            out.println("<td>" + b.getCantidad() + "</td></tr>");
        }
        out.println("</tbody></table></section></main></body></html>");
    }
}
