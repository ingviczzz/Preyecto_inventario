package inventario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@WebServlet("/bienvenida")
public class BienvenidaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        String usuario = ValidadorBien.limpiar(req.getParameter("usuario"));
        if (usuario.isEmpty()) {
            usuario = "Voluntario";
        }

        String nombreLimpio = ValidadorBien.escaparHtml(usuario);
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>");
        out.println("<title>Bienvenida - Fundación Familia de Familias</title>");
        out.println("<link rel='stylesheet' href='estilos.css'></head><body><main>");

        out.println("<header><h1>Fundación Familia de Familias</h1>");
        out.println("<p>Sistema de Inventarios de Bodega</p></header>");

        out.println("<nav><a href='index.html'>Inicio</a> | <a href='bienes'>Registro de Donaciones</a> | <a href='ciclo'>Actividad</a></nav>");

        out.println("<section class='caja-exito'>");
        out.println("<h2>Hola, " + nombreLimpio + "</h2>");
        out.println("<p>Fecha y hora actual: <strong>" + fecha + "</strong></p>");
        out.println("</section>");

        out.println("</main></body></html>");
    }
}
