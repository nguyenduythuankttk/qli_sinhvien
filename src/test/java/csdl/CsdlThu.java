package csdl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

import org.junit.jupiter.api.BeforeEach;

import util.Db;
import util.LoiCsdlException;
import util.NghiepVuException;

public abstract class CsdlThu {

    private static final String TEN_THAT = "quanly_daotao";
    private static final String TEN_THU = "quanly_daotao_test";
    private static final Properties CAU_HINH = docCauHinh();
    private static final String URL_MAY_CHU;

    static {
        String url = System.getProperty("db.url", CAU_HINH.getProperty("db.url"));
        if (!url.contains("/" + TEN_THAT + "?")) {
            throw new IllegalStateException("db.url phải trỏ tới " + TEN_THAT);
        }
        URL_MAY_CHU = url.replace("/" + TEN_THAT + "?", "/?allowMultiQueries=true&");
        System.setProperty("db.url", url.replace("/" + TEN_THAT + "?", "/" + TEN_THU + "?"));
    }

    @BeforeEach
    void napLaiCsdl() throws SQLException, IOException {
        try (Connection conn = DriverManager.getConnection(
                URL_MAY_CHU, CAU_HINH.getProperty("db.user"), CAU_HINH.getProperty("db.password"));
             Statement st = conn.createStatement()) {
            chayHet(st, "DROP DATABASE IF EXISTS " + TEN_THU);
            chayHet(st, docTep("schema.sql"));
            chayHet(st, docTep("seed.sql"));
        }
    }

    protected static String giaTri(String sql) {
        return Db.doc(conn -> {
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                return rs.next() ? rs.getString(1) : null;
            }
        });
    }

    protected static int ghi(String sql) {
        return Db.giaoDichTraVe(conn -> {
            try (Statement st = conn.createStatement()) {
                return st.executeUpdate(sql);
            }
        });
    }

    protected static String loi(Runnable viec) {
        try {
            viec.run();
        } catch (NghiepVuException e) {
            return e.getMessage();
        } catch (LoiCsdlException e) {
            return e.loiNhapLieu();
        }
        return "Không có lỗi";
    }

    private static void chayHet(Statement st, String sql) throws SQLException {
        st.execute(sql);
        while (st.getMoreResults() || st.getUpdateCount() != -1) {
            continue;
        }
    }

    private static String docTep(String ten) throws IOException {
        return Files.readString(Path.of("database", ten)).replace(TEN_THAT, TEN_THU);
    }

    private static Properties docCauHinh() {
        try (InputStream tep = CsdlThu.class.getResourceAsStream("/db.properties")) {
            Properties p = new Properties();
            p.load(tep);
            return p;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
