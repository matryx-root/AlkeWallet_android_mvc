package cl.alkewallet.web;

import cl.alkewallet.model.DashboardData;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class DashboardServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireLogin(request, response)) {
            return;
        }
        DashboardData dashboard = walletService.obtenerDashboard(currentUserId(request));
        request.setAttribute("dashboard", dashboard);
        forward(request, response, "dashboard");
    }
}
