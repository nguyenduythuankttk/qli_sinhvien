package model;

import java.util.List;
import java.util.Set;

public record NguoiDung(long taiKhoanId, String ten, String vaiTro, Set<String> quyen, long thongBaoChuaDoc) {

    public boolean co(Quyen can) {
        return quyen.contains(can.name());
    }

    public boolean coHoSo() {
        return co(Quyen.HO_SO_XEM);
    }

    public boolean coTheBaoNghi() {
        return co(Quyen.BAO_NGHI_GUI);
    }

    public List<MucMenu> menu() {
        return MucMenu.cua(this);
    }
}
