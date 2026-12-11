package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.TaiKhoanService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;
@WebServlet({"/tai-khoan/sua", "/tai-khoan/vai-tro", "/tai-khoan/mat-khau", "/tai-khoan/trang-thai"})
public class SuaTaiKhoanServlet extends TrangServlet {

    private final TaiKhoanService taiKhoanService = new TaiKhoanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        long taiKhoanId = ThamSo.id(req, "taiKhoanId");
        req.setAttribute("tk", taiKhoanService.lay(nguoiThucHienId, taiKhoanId));
        req.setAttribute("laMinh", taiKhoanId == nguoiThucHienId);
        req.setAttribute("vaiTro", taiKhoanService.vaiTroChonDuoc(nguoiThucHienId));
        hien(req, resp, "tai-khoan/sua");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        long taiKhoanId = ThamSo.id(req, "taiKhoanId");
        switch (req.getServletPath()) {
            case "/tai-khoan/vai-tro" ->
                    taiKhoanService.doiVaiTro(nguoiThucHienId, taiKhoanId, ThamSo.chuoi(req, "vaiTroId"));
            case "/tai-khoan/mat-khau" ->
                    taiKhoanService.datLaiMatKhau(nguoiThucHienId, taiKhoanId, ThamSo.matKhau(req, "matKhau"));
            case "/tai-khoan/trang-thai" ->
                    taiKhoanService.doiTrangThai(nguoiThucHienId, taiKhoanId, ThamSo.luaChon(req, "khoa", "true", "false"));
            default -> throw new ThamSoSaiException();
        }
        return "/tai-khoan/sua?taiKhoanId=" + taiKhoanId + "&tb=luu";
    }
}
