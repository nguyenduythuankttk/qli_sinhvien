package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.Phien;
import util.ThamSo;
import service.ThongKeService;

@WebServlet("/thong-ke")
public class ThongKeServlet extends TrangServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long hocKyId = req.getParameter("hocKyId") == null ? null : ThamSo.id(req, "hocKyId");
        req.setAttribute("ds", new ThongKeService().xem(Phien.taiKhoanId(req), hocKyId));
        hien(req, resp, "thong-ke/hoc-ky");
    }
}
