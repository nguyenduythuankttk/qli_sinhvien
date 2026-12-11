package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.LoiCsdlException;
import util.NghiepVuException;
import util.ThamSoSaiException;

public abstract class TrangServlet extends HttpServlet {

    protected String xuLy(HttpServletRequest req) {
        throw new ThamSoSaiException();
    }

    @Override
    protected final void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            resp.sendRedirect(req.getContextPath() + xuLy(req));
        } catch (NghiepVuException e) {
            hienLai(req, resp, e.getMessage());
        } catch (LoiCsdlException e) {
            hienLai(req, resp, e.loiNhapLieu());
        }
    }

    protected static void hien(HttpServletRequest req, HttpServletResponse resp, String trang)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + trang + ".jsp").forward(req, resp);
    }

    protected static void macDinh(HttpServletRequest req, String ten, Object giaTri) {
        if (req.getAttribute(ten) == null) {
            req.setAttribute(ten, giaTri);
        }
    }

    private void hienLai(HttpServletRequest req, HttpServletResponse resp, String loi)
            throws ServletException, IOException {
        req.setAttribute("loi", loi);
        resp.setStatus(HttpServletResponse.SC_UNPROCESSABLE_CONTENT);
        doGet(req, resp);
    }
}
