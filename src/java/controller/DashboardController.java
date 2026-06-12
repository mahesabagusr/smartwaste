package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import service.DashboardService;
import service.DashboardStats;
import service.ServiceException;
import util.Constants;

/**
 * Renders the dashboard with aggregated statistics. Accessible to any
 * authenticated user.
 */
@WebServlet(name = "DashboardController", urlPatterns = {"/dashboard"})
public class DashboardController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            DashboardStats stats = dashboardService.getStatistik();
            request.setAttribute("stats", stats);
        } catch (ServiceException ex) {
            request.setAttribute(Constants.ATTR_ERROR, ex.getMessage());
        }
        request.getRequestDispatcher(Constants.VIEW_DASHBOARD).forward(request, response);
    }
}
