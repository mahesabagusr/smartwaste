package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import model.TPSU;
import service.ServiceException;
import service.TPSUService;
import util.Constants;

/**
 * CRUD controller for TPSU. Restricted to administrators by
 * {@code AuthorizationFilter}.
 */
@WebServlet(name = "TPSUController", urlPatterns = {"/tpsu"})
public class TPSUController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST_VIEW = "/views/tpsu/list.jsp";
    private static final String FORM_VIEW = "/views/tpsu/form.jsp";

    private final transient TPSUService tpsuService = new TPSUService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("form".equals(action)) {
                String idParam = request.getParameter("id");
                if (idParam != null && !idParam.isBlank()) {
                    request.setAttribute("tpsu", tpsuService.getById(Integer.parseInt(idParam)));
                }
                request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                return;
            }
            request.setAttribute("daftarTpsu", tpsuService.getAll());
            request.getRequestDispatcher(LIST_VIEW).forward(request, response);
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID tidak valid.");
        } catch (ServiceException ex) {
            request.setAttribute(Constants.ATTR_ERROR, ex.getMessage());
            request.getRequestDispatcher(LIST_VIEW).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("delete".equals(action)) {
                tpsuService.hapusTPSU(parseId(request));
            } else {
                TPSU tpsu = bindForm(request);
                if (tpsu.getIdTpsu() > 0) {
                    tpsuService.updateTPSU(tpsu);
                } else {
                    tpsuService.tambahTPSU(tpsu);
                }
            }
            response.sendRedirect(request.getContextPath() + "/tpsu");
        } catch (NumberFormatException ex) {
            handleError(request, response, "Input angka tidak valid.");
        } catch (ServiceException ex) {
            handleError(request, response, ex.getMessage());
        }
    }

    private TPSU bindForm(HttpServletRequest request) {
        TPSU tpsu = new TPSU();
        String idParam = request.getParameter("idTpsu");
        if (idParam != null && !idParam.isBlank()) {
            tpsu.setIdTpsu(Integer.parseInt(idParam));
        }
        tpsu.setNama(trim(request.getParameter("nama")));
        tpsu.setLokasi(trim(request.getParameter("lokasi")));
        tpsu.setKapasitasMaks(parseDouble(request.getParameter("kapasitasMaks")));
        String volume = request.getParameter("volumeSekarang");
        tpsu.setVolumeSekarang(volume == null || volume.isBlank() ? 0 : parseDouble(volume));
        return tpsu;
    }

    private int parseId(HttpServletRequest request) {
        return Integer.parseInt(request.getParameter("idTpsu"));
    }

    private double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            throw new NumberFormatException("kosong");
        }
        return Double.parseDouble(value.trim());
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private void handleError(HttpServletRequest request, HttpServletResponse response,
                             String message) throws ServletException, IOException {
        request.setAttribute(Constants.ATTR_ERROR, message);
        try {
            request.setAttribute("daftarTpsu", tpsuService.getAll());
        } catch (ServiceException ignored) {
            // leave list empty on secondary failure
        }
        request.getRequestDispatcher(LIST_VIEW).forward(request, response);
    }
}
