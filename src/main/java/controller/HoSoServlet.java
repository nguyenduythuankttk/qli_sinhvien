package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.SinhVienService;
import util.Phien;
@WebServlet("/ho-so")
public class HoSoServlet extends TrangServlet {

    private final SinhVienService sinhVienService = new SinhVienService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("sv", sinhVienService.hoSo(Phien.taiKhoanId(req)));
        hien(req, resp, "sinh-vien/chi-tiet");
    }
}
