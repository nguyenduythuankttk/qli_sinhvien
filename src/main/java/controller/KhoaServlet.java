package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.KhoaService;
import util.Phien;
import util.ThamSo;

@WebServlet("/khoa")
public class KhoaServlet extends TrangServlet {

    private final KhoaService khoaService = new KhoaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("ds", khoaService.danhSach(Phien.taiKhoanId(req), ThamSo.chuoi(req, "q")));
        hien(req, resp, "khoa/danh-sach");
    }
}
