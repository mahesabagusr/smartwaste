package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import model.TrukSampah;
import service.ServiceException;
import service.TrukService;
import util.Constants;

/**
 * CRUD controller for waste trucks. Restricted to administrators by
 * {@code AuthorizationFilter}.
 */
@WebServlet(name = "TrukController", urlPatterns = {"/truk"})
public class TrukController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST_VIEW = "/views/truk/list.jsp";
    private static final String FORM_VIEW = "/views/truk/form.jsp";

    private final transient TrukService trukService = new TrukService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("form".equals(action)) {
                String idParam = request.getParameter("id");
                if (idParam != null && !idParam.isBlank()) {
                    request.setAttribute("truk", trukService.getById(Integer.parseInt(idParam)));
                }
                request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                return;
            }
            request.setAttribute("daftarTruk", trukService.getAll());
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
                trukService.hapusTruk(Integer.parseInt(request.getParameter("idTruk")));
            } else {
                TrukSampah truk = bindForm(request);
                if (truk.getIdTruk() > 0) {
                    trukService.updateTruk(truk);
                } else {
                    trukService.tambahTruk(truk);
                }
            }
            response.sendRedirect(request.getContextPath() + "/truk");
        } catch (NumberFormatException ex) {
            handleError(request, response, "Input angka tidak valid.");
        } catch (ServiceException ex) {
            handleError(request, response, ex.getMessage());
        }
    }

    private TrukSampah bindForm(HttpServletRequest request) {
        TrukSampah truk = new TrukSampah();
        String idParam = request.getParameter("idTruk");
        if (idParam != null && !idParam.isBlank()) {
            truk.setIdTruk(Integer.parseInt(idParam));
        }
        truk.setPlatNomor(trim(request.getParameter("platNomor")));
        truk.setBebanMaks(parseDouble(request.getParameter("bebanMaks")));
        String muatan = request.getParameter("muatanSekarang");
        truk.setMuatanSekarang(muatan == null || muatan.isBlank() ? 0 : parseDouble(muatan));
        return truk;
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
            request.setAttribute("daftarTruk", trukService.getAll());
        } catch (ServiceException ignored) {
            // leave list empty on secondary failure
        }
        request.getRequestDispatcher(LIST_VIEW).forward(request, response);
    }
}
