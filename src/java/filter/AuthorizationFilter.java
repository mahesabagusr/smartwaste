package filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import util.Constants;

/**
 * Restricts TPSU and truck management to administrators (business rule 10).
 *
 * <p>Runs after {@link AuthenticationFilter}; it also re-checks the session
 * defensively in case filter ordering differs across containers.</p>
 */
@WebFilter(filterName = "AuthorizationFilter", urlPatterns = {"/tpsu", "/truk"})
public class AuthorizationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String contextPath = req.getContextPath();

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(Constants.SESSION_USER) == null) {
            res.sendRedirect(contextPath + "/login");
            return;
        }

        Object role = session.getAttribute(Constants.SESSION_ROLE);
        if (Constants.ROLE_ADMIN.equals(role)) {
            chain.doFilter(request, response);
        } else {
            res.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Hanya administrator yang dapat mengakses halaman ini.");
        }
    }
}
