package inventario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.atomic.AtomicInteger;

@WebServlet("/ciclo")
public class CicloServlet extends HttpServlet {

    private AtomicInteger contador = new AtomicInteger(0);

    @Override
    public void init() throws ServletException {
        System.out.println("[CicloServlet] init ejecutado - servlet cargado");
        getServletContext().log("[CicloServlet] init ejecutado");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int num = contador.incrementAndGet();
        System.out.println("[CicloServlet] doGet ejecutado - visita #" + num);
        getServletContext().log("[CicloServlet] doGet visita #" + num);

        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>");
        out.println("<title>Actividad - Fundación Familia de Familias</title>");
        out.println("<link rel='stylesheet' href='estilos.css'></head><body><main>");
        out.println("<header><h1>Fundación Familia de Familias</h1>");
        out.println("<p>Control de actividad en bodega</p></header>");
        out.println("<nav><a href='index.html'>Inicio</a> | <a href='bienes'>Registro de Donaciones</a> | <a href='ciclo'>Recargar</a></nav>");

        out.println("<section>");
        out.println("<p>Consultas realizadas en esta sesión: <strong>" + num + "</strong></p>");
        out.println("</section></main></body></html>");
    }


    @Override
    public void destroy() {
        System.out.println("[CicloServlet] destroy ejecutado - cerrando servlet");
        getServletContext().log("[CicloServlet] destroy ejecutado");
    }
}
