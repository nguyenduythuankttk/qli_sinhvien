package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.SinhVienForm;
import service.SinhVienService;
import util.Phien;
import util.ThamSo;

@WebServlet({"/sinh-vien/them", "/sinh-vien/sua", "/sinh-vien/xoa"})
public class LuuSinhVienServlet extends TrangServlet {

    private final SinhVienService sinhVienService = new SinhVienService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (!req.getServletPath().equals("/sinh-vien/them")) {
            long sinhVienId = ThamSo.id(req, "sinhVienId");
            SinhVienForm hienTai = SinhVienForm.tu(sinhVienService.lay(nguoiThucHienId, sinhVienId));
            req.setAttribute("sinhVienId", sinhVienId);
            macDinh(req, "form", hienTai);
        }
        req.setAttribute("lop", sinhVienService.lop(nguoiThucHienId));
        hien(req, resp, "sinh-vien/luu");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/sinh-vien/xoa")) {
            sinhVienService.xoa(nguoiThucHienId, ThamSo.id(req, "sinhVienId"));
            return "/sinh-vien?tb=xoa";
        }
        SinhVienForm form = SinhVienForm.tu(req);
        req.setAttribute("form", form);
        long sinhVienId;
        if (req.getServletPath().equals("/sinh-vien/them")) {
            sinhVienId = sinhVienService.them(nguoiThucHienId, form);
        } else {
            sinhVienId = ThamSo.id(req, "sinhVienId");
            sinhVienService.capNhat(nguoiThucHienId, sinhVienId, form);
        }
        return "/sinh-vien/chi-tiet?sinhVienId=" + sinhVienId + "&tb=luu";
    }
}
