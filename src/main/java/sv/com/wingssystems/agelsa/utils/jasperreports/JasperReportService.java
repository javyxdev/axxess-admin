package sv.com.wingssystems.agelsa.utils.jasperreports;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Map;

public interface JasperReportService {
    public void exportToResponseAndWrite(String title, String type, JasperPrint jasperPrint, HttpServletResponse response, ByteArrayOutputStream baos) throws JRException;

    public JasperPrint generateReport(String path, Map<String, Object> reportParams, Locale locale) throws JRException, SQLException;
}
