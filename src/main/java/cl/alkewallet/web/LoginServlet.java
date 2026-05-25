package cl.alkewallet.web;

import cl.alkewallet.model.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

public class LoginServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (currentUserId(request) != null) {
            response.sendRedirect(request.getContextPath() + "/wallet");
            return;
        }
        forward(request, response, "login");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String correo = request.getParameter("correo");
        String password = request.getParameter("password");
        Optional<Usuario> usuario = walletService.autenticar(correo, password);

        if (usuario.isEmpty()) {
            setFlash(request, "error", "Correo o password incorrectos.");
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.getSession(true).setAttribute("usuarioId", usuario.get().getId());
        response.sendRedirect(request.getContextPath() + "/wallet");
    }
}
