package sv.com.wingssystems.agelsa.utils.jasperreports;

import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Service;
import sv.com.wingssystems.agelsa.utils.Constants;

import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
public class JasperReportServiceImpl implements JasperReportService {


    private final DataSource dataSource;

    public JasperReportServiceImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void exportToResponseAndWrite(String title, String type, JasperPrint jasperPrint, HttpServletResponse response, ByteArrayOutputStream baos) throws JRException {
        this.exportToResponse(title, type, jasperPrint, response, baos);
        JasperWriter.write(response, baos);
    }

    @Override
    public JasperPrint generateReport(String path, Map<String, Object> reportParams, Locale locale) throws JRException, SQLException {
        InputStream stream = this.getClass().getResourceAsStream(path);
        reportParams.put(JRParameter.REPORT_LOCALE, locale);
        JasperPrint jasperPrint = null;
        try (Connection c = DataSourceUtils.getConnection(dataSource)) {
            jasperPrint = JasperFillManager.fillReport(stream, reportParams, c);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return jasperPrint;
    }

    private HttpServletResponse exportToResponse(String title, String type, JasperPrint jasperPrint, HttpServletResponse response, ByteArrayOutputStream baos) throws JRException {
        String fileName = title;
        String fileExtension = ".";
        String contentType;
        if (type.equalsIgnoreCase(Constants.EXTENSION_XLS)) {
            JasperExporter.exportToXLS(jasperPrint, baos);
            fileExtension += Constants.EXTENSION_XLS;
            contentType = Constants.APPLICATION_VND_MS_EXCEL;
        } else {
            if (type.equalsIgnoreCase(Constants.EXTENSION_PDF)) {
                JasperExporter.exportToPdf(jasperPrint, baos);
                fileExtension += Constants.EXTENSION_PDF;
                contentType = Constants.APPLICATION_PDF;
            } else {
                if (type.equalsIgnoreCase(Constants.EXTENSION_DOCX)) {
                    JasperExporter.exportToWord(jasperPrint, baos);
                    fileExtension += Constants.EXTENSION_DOCX;
                    contentType = Constants.APPLICATION_VND_WORD_DOCUMENT;
                } else {
                    throw new JRException("No logic set for type " + type);
                }
            }
        }
        fileName += fileExtension;
        response.setHeader("Content-Disposition", "inline; filename=" + fileName);
        response.setContentType(contentType);
        response.setContentLength(baos.size());
        return response;
    }
}
