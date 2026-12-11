package util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import csdl.CsdlThu;

class DbIT extends CsdlThu {

    @BeforeEach
    void taoBang() {
        ghi("CREATE TABLE kiem_thu_db (id BIGINT PRIMARY KEY, ten VARCHAR(50)) ENGINE=InnoDB");
    }

    @Test
    void giaoDichThanhCongThiLuu() {
        Db.giaoDich(conn -> them(conn, 1, "An"));

        assertEquals(1, demDong());
    }

    @Test
    void giaoDichLoiThiHoanTacVaNemLaiDungLoiGoc() {
        IllegalStateException loiGoc = new IllegalStateException("Hết chỗ");

        IllegalStateException loi = assertThrows(IllegalStateException.class, () -> Db.giaoDich(conn -> {
            them(conn, 1, "An");
            throw loiGoc;
        }));

        assertSame(loiGoc, loi);
        assertEquals(0, demDong());
    }

    @Test
    void giaoDichTraVeKetQuaVaLuu() {
        long id = Db.giaoDichTraVe(conn -> {
            them(conn, 7, "An");
            return 7L;
        });

        assertEquals(7L, id);
        assertEquals(1, demDong());
    }

    @Test
    void loiSqlDuocBocThanhLoiCsdl() {
        LoiCsdlException loi = assertThrows(LoiCsdlException.class,
                () -> Db.doc(conn -> conn.createStatement().executeQuery("SELECT * FROM bang_khong_co")));

        assertInstanceOf(SQLException.class, loi.getCause());
    }

    @Test
    void trongGiaoDichThayDuLieuNguoiKhacVuaLuu() {
        Db.giaoDich(conn -> {
            assertEquals(0, demDong(conn));
            Db.giaoDich(connKhac -> them(connKhac, 1, "An"));
            assertEquals(1, demDong(conn));
        });
    }

    @Test
    void capNhatCungGiaTriVanTinhLaMotDong() {
        Db.giaoDich(conn -> them(conn, 1, "An"));

        int soDong = Db.giaoDichTraVe(conn -> {
            try (Statement st = conn.createStatement()) {
                return st.executeUpdate("UPDATE kiem_thu_db SET ten = 'An' WHERE id = 1");
            }
        });

        assertEquals(1, soDong);
    }

    @Test
    void giuNguyenTiengViet() {
        Db.giaoDich(conn -> them(conn, 1, "Nguyễn Thị Ánh Tuyết"));

        String ten = Db.doc(conn -> {
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT ten FROM kiem_thu_db WHERE id = 1")) {
                rs.next();
                return rs.getString("ten");
            }
        });

        assertEquals("Nguyễn Thị Ánh Tuyết", ten);
    }

    private static void them(Connection conn, long id, String ten) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO kiem_thu_db VALUES (?, ?)")) {
            ps.setLong(1, id);
            ps.setString(2, ten);
            ps.executeUpdate();
        }
    }

    private static int demDong() {
        return Db.doc(DbIT::demDong);
    }

    private static int demDong(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM kiem_thu_db")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
