package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import model.Anorganik;
import model.Organik;
import model.Sampah;
import service.SampahService;
import service.ServiceException;
import service.TPSUService;
import service.TrukService;
import util.Constants;

/**
 * Controller for waste input and movement.
 *
 * <p>Supported POST actions: {@code create} (record waste, optionally loading
 * it onto a truck), {@code delete}, and {@code sendTruck} (deliver a truck's
 * load to a TPSU).</p>
 */
@WebServlet(name = "SampahController", urlPatterns = {"/sampah"})
public class SampahController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST_VIEW = "/views/sampah/list.jsp";
    private static final String FORM_VIEW = "/views/sampah/form.jsp";

    private final transient SampahService sampahService = new SampahService();
    private final transient TrukService trukService = new TrukService();
    private final transient TPSUService tpsuService = new TPSUService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("form".equals(action)) {
                request.setAttribute("daftarTruk", trukService.getAll());
                request.setAttribute("daftarTpsu", tpsuService.getAll());
                request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                return;
            }
            request.setAttribute("daftarSampah", sampahService.getAll());
            request.setAttribute("daftarTruk", trukService.getAll());
            request.setAttribute("daftarTpsu", tpsuService.getAll());
            request.getRequestDispatcher(LIST_VIEW).forward(request, response);
        } catch (ServiceException ex) {
            request.setAttribute(Constants.ATTR_ERROR, ex.getMessage());
            request.getRequestDispatcher(LIST_VIEW).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        try {
            switch (action == null ? "" : action) {
                case "delete" -> {
                    sampahService.hapusSampah(Integer.parseInt(request.getParameter("idSampah")));
                    flash(session, Constants.ATTR_SUCCESS, "Sampah berhasil dihapus.");
                }
                case "sendTruck" -> {
                    int idTruk = Integer.parseInt(request.getParameter("idTruk"));
                    int idTpsu = Integer.parseInt(request.getParameter("idTpsu"));
                    String status = sampahService.kirimTrukKeTpsu(idTruk, idTpsu);
                    flash(session, Constants.ATTR_SUCCESS,
                            "Muatan truk berhasil dikirim ke TPSU. " + status);
                }
                default -> {
                    Sampah sampah = bindForm(request);
                    String idTrukParam = request.getParameter("idTruk");
                    if (idTrukParam != null && !idTrukParam.isBlank()) {
                        sampahService.inputSampahKeTruk(sampah, Integer.parseInt(idTrukParam));
                        flash(session, Constants.ATTR_SUCCESS,
                                "Sampah berhasil diinput dan dimuat ke truk.");
                    } else {
                        sampahService.inputSampah(sampah);
                        flash(session, Constants.ATTR_SUCCESS, "Sampah berhasil diinput.");
                    }
                }
            }
            response.sendRedirect(request.getContextPath() + "/sampah");
        } catch (NumberFormatException ex) {
            handleError(request, response, "Input angka tidak valid.");
        } catch (ServiceException ex) {
            handleError(request, response, ex.getMessage());
        }
    }

    private Sampah bindForm(HttpServletRequest request) {
        String kategori = request.getParameter("kategori");
        double berat = parseDouble(request.getParameter("berat"));
        String asal = trim(request.getParameter("asal"));

        if (Constants.CATEGORY_ANORGANIK.equalsIgnoreCase(kategori)) {
            Anorganik anorganik = new Anorganik();
            anorganik.setBerat(berat);
            anorganik.setAsal(asal);
            anorganik.setJenis(trim(request.getParameter("jenis")));
            return anorganik;
        }
        // default to organik
        Organik organik = new Organik();
        organik.setBerat(berat);
        organik.setAsal(asal);
        String kadar = request.getParameter("kadarAir");
        organik.setKadarAir(kadar == null || kadar.isBlank() ? 0 : parseDouble(kadar));
        return organik;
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

    private void flash(HttpSession session, String key, String message) {
        session.setAttribute(key, message);
    }

    private void handleError(HttpServletRequest request, HttpServletResponse response,
                             String message) throws ServletException, IOException {
        request.setAttribute(Constants.ATTR_ERROR, message);
        try {
            request.setAttribute("daftarSampah", sampahService.getAll());
            request.setAttribute("daftarTruk", trukService.getAll());
            request.setAttribute("daftarTpsu", tpsuService.getAll());
        } catch (ServiceException ignored) {
            // leave lists empty on secondary failure
        }
        request.getRequestDispatcher(LIST_VIEW).forward(request, response);
    }
}
