package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.SinhVienService;
import util.Phien;
import util.ThamSo;

@WebServlet("/sinh-vien")
public class SinhVienServlet extends TrangServlet {

    private final SinhVienService sinhVienService = new SinhVienService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("ds", sinhVienService.danhSach(
                Phien.taiKhoanId(req), ThamSo.chuoi(req, "q"), ThamSo.trang(req)));
        hien(req, resp, "sinh-vien/danh-sach");
    }
}
