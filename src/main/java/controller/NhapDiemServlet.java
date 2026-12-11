package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.DiemService;
import util.Phien;
@WebServlet("/nhap-diem")
public class NhapDiemServlet extends TrangServlet {

    private final DiemService diemService = new DiemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("ds", diemService.lopDay(Phien.taiKhoanId(req)));
        hien(req, resp, "diem/lop-day");
    }
}
