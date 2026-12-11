package util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Db {

    private static Properties cauHinh;

    private Db() {
    }

    @FunctionalInterface
    public interface ThaoTac {
        void chay(Connection conn) throws SQLException;
    }

    @FunctionalInterface
    public interface TruyVan<T> {
        T chay(Connection conn) throws SQLException;
    }

    public static <T> T doc(TruyVan<T> truyVan) {
        try (Connection conn = ketNoi()) {
            return truyVan.chay(conn);
        } catch (SQLException e) {
            throw new LoiCsdlException(e);
        }
    }

    public static void giaoDich(ThaoTac thaoTac) {
        giaoDichTraVe(conn -> {
            thaoTac.chay(conn);
            return null;
        });
    }

    public static <T> T giaoDichTraVe(TruyVan<T> truyVan) {
        try (Connection conn = ketNoi()) {
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conn.setAutoCommit(false);
            try {
                T ketQua = truyVan.chay(conn);
                conn.commit();
                return ketQua;
            } catch (Throwable loi) {
                hoanTac(conn, loi);
                throw loi;
            }
        } catch (SQLException e) {
            throw new LoiCsdlException(e);
        }
    }

    private static void hoanTac(Connection conn, Throwable loiGoc) {
        try {
            conn.rollback();
        } catch (SQLException e) {
            loiGoc.addSuppressed(e);
        }
    }

    private static Connection ketNoi() throws SQLException {
        Properties p = cauHinh();
        return DriverManager.getConnection(
                System.getProperty("db.url", p.getProperty("db.url")), p.getProperty("db.user"), p.getProperty("db.password"));
    }

    private static synchronized Properties cauHinh() {
        if (cauHinh == null) {
            cauHinh = docCauHinh();
        }
        return cauHinh;
    }

    private static Properties docCauHinh() {
        try (InputStream tep = Db.class.getResourceAsStream("/db.properties")) {
            if (tep == null) {
                throw new IllegalStateException("Thiếu db.properties, hãy sao chép từ db.properties.example");
            }
            Properties p = new Properties();
            p.load(tep);
            Class.forName("com.mysql.cj.jdbc.Driver");
            return p;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }
}
