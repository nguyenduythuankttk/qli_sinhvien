package web;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.catalina.Context;
import org.apache.catalina.startup.ExpandWar;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.junit.jupiter.api.BeforeAll;

import csdl.CsdlThu;

abstract class WebThu extends CsdlThu {

    private static final Logger LOG = Logger.getLogger("org.apache");
    private static Tomcat tomcat;

    @BeforeAll
    static void batTomcat() throws Exception {
        if (tomcat != null) {
            return;
        }
        LOG.setLevel(Level.SEVERE);
        File thuMuc = new File("target/tomcat-thu").getAbsoluteFile();
        ExpandWar.delete(thuMuc);
        tomcat = new Tomcat();
        tomcat.setBaseDir(thuMuc.getPath());
        tomcat.setPort(0);
        tomcat.getConnector();
        Context ctx = tomcat.addWebapp("/dt", new File("src/main/webapp").getAbsolutePath());
        StandardRoot goc = new StandardRoot(ctx);
        goc.addPreResources(new DirResourceSet(goc, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        ctx.setResources(goc);
        tomcat.start();
    }

    protected static TrinhDuyet moTrinhDuyet() {
        return new TrinhDuyet("http://localhost:" + tomcat.getConnector().getLocalPort() + "/dt");
    }

    protected static TrinhDuyet dangNhap(String ten) {
        TrinhDuyet td = moTrinhDuyet();
        td.mo("/dang-nhap");
        td.gui("/dang-nhap", "tenDangNhap", ten, "matKhau", "123456");
        return td;
    }
}
