package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import model.Pengguna;
import service.AuthService;
import service.ServiceException;
import util.Constants;

/**
 * Handles login and logout. Manages session lifecycle only; all credential
 * logic is delegated to {@link AuthService}.
 */
@WebServlet(name = "AuthController", urlPatterns = {"/login", "/logout"})
public class AuthController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/logout".equals(path)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // /login (GET): if already authenticated, go to dashboard.
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(Constants.SESSION_USER) != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.getRequestDispatcher(Constants.VIEW_LOGIN).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            Pengguna pengguna = authService.login(username, password);

            // Prevent session fixation: start a fresh session on login.
            HttpSession old = request.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = request.getSession(true);
            session.setAttribute(Constants.SESSION_USER, pengguna);
            session.setAttribute(Constants.SESSION_ROLE, pengguna.getRole());

            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (ServiceException ex) {
            request.setAttribute(Constants.ATTR_ERROR, ex.getMessage());
            request.setAttribute("username", username);
            request.getRequestDispatcher(Constants.VIEW_LOGIN).forward(request, response);
        }
    }
}
