package inventario;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/bienes/*")
public class BienApiServlet extends HttpServlet {

    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        String path = req.getPathInfo();

        if (path == null || "/".equals(path)) {
            resp.setStatus(200);
            resp.getWriter().write(gson.toJson(RepositorioBienes.listar()));
            return;
        }

        String codigo = path.substring(1).trim();
        Bien encontrado = RepositorioBienes.buscarPorCodigo(codigo);

        if (encontrado == null) {
            mandarError(resp, 404, "No se encontró un bien con código " + codigo);
            return;
        }

        resp.setStatus(200);
        resp.getWriter().write(gson.toJson(encontrado));
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");

        Bien recibido;
        try {
            recibido = gson.fromJson(req.getReader(), Bien.class);
        } catch (JsonSyntaxException e) {
            mandarError(resp, 400, "Los datos enviados no tienen un formato válido.");
            return;
        }

        if (recibido == null) {
            mandarError(resp, 400, "No se enviaron datos.");
            return;
        }

        List<String> errores = ValidadorBien.validar(recibido);
        if (!errores.isEmpty()) {
            resp.setStatus(400);
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("estado", 400);
            res.put("errores", errores);
            resp.getWriter().write(gson.toJson(res));
            return;
        }

        if (!RepositorioBienes.agregar(recibido)) {
            mandarError(resp, 409, "El código " + recibido.getCodigo() + " ya existe.");
            return;
        }

        resp.setStatus(201);
        resp.getWriter().write(gson.toJson(recibido));
    }

    private void mandarError(HttpServletResponse resp, int codHttp, String msg) throws IOException {
        resp.setStatus(codHttp);
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("estado", codHttp);
        err.put("error", msg);
        resp.getWriter().write(gson.toJson(err));
    }
}
