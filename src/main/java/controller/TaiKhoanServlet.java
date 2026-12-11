package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.TaiKhoanService;
import util.Phien;
import util.ThamSo;

@WebServlet("/tai-khoan")
public class TaiKhoanServlet extends TrangServlet {

    private final TaiKhoanService taiKhoanService = new TaiKhoanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("ds", taiKhoanService.danhSach(
                Phien.taiKhoanId(req), ThamSo.chuoi(req, "q"), ThamSo.trang(req)));
        hien(req, resp, "tai-khoan/danh-sach");
    }
}
