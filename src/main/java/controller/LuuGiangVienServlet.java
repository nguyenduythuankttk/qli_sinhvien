package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.GiangVienForm;
import service.GiangVienService;
import util.Phien;
import util.ThamSo;

@WebServlet({"/giang-vien/them", "/giang-vien/sua", "/giang-vien/xoa"})
public class LuuGiangVienServlet extends TrangServlet {

    private final GiangVienService giangVienService = new GiangVienService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (!req.getServletPath().equals("/giang-vien/them")) {
            long giangVienId = ThamSo.id(req, "giangVienId");
            GiangVienForm hienTai = GiangVienForm.tu(giangVienService.lay(nguoiThucHienId, giangVienId));
            req.setAttribute("giangVienId", giangVienId);
            macDinh(req, "form", hienTai);
        }
        req.setAttribute("khoa", giangVienService.khoa(nguoiThucHienId));
        hien(req, resp, "giang-vien/luu");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/giang-vien/xoa")) {
            giangVienService.xoa(nguoiThucHienId, ThamSo.id(req, "giangVienId"));
            return "/giang-vien?tb=xoa";
        }
        GiangVienForm form = GiangVienForm.tu(req);
        req.setAttribute("form", form);
        if (req.getServletPath().equals("/giang-vien/them")) {
            giangVienService.them(nguoiThucHienId, form);
        } else {
            giangVienService.capNhat(nguoiThucHienId, ThamSo.id(req, "giangVienId"), form);
        }
        return "/giang-vien?tb=luu";
    }
}
