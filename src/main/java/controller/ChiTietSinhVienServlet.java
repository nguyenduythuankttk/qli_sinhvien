package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.SinhVienService;
import util.Phien;
import util.ThamSo;
@WebServlet("/sinh-vien/chi-tiet")
public class ChiTietSinhVienServlet extends TrangServlet {

    private final SinhVienService sinhVienService = new SinhVienService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("sv", sinhVienService.lay(Phien.taiKhoanId(req), ThamSo.id(req, "sinhVienId")));
        req.setAttribute("suaDuoc", true);
        hien(req, resp, "sinh-vien/chi-tiet");
    }
}
