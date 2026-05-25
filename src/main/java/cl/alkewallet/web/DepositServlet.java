package cl.alkewallet.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class DepositServlet extends BaseServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!requireLogin(request, response)) {
            return;
        }
        try {
            walletService.depositar(currentUserId(request), request.getParameter("monto"));
            setFlash(request, "success", "Deposito realizado correctamente.");
        } catch (IllegalArgumentException error) {
            setFlash(request, "error", error.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/wallet");
    }
}
