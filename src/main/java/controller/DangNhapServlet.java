package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.TaiKhoanService;
import util.Phien;
import util.ThamSo;

@WebServlet("/dang-nhap")
public class DangNhapServlet extends TrangServlet {

    private final TaiKhoanService taiKhoanService = new TaiKhoanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        hien(req, resp, "tai-khoan/dang-nhap");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long taiKhoanId = taiKhoanService.dangNhap(ThamSo.chuoi(req, "tenDangNhap"), ThamSo.matKhau(req, "matKhau"));
        Phien.mo(req, taiKhoanId);
        return "/trang-chu";
    }
}
