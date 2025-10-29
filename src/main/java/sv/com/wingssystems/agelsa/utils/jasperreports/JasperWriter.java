package sv.com.wingssystems.agelsa.utils.jasperreports;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class JasperWriter {
    public static void write(HttpServletResponse response, ByteArrayOutputStream baos) {
        try {
            log.debug("Writing report to the stream");
            ServletOutputStream outputStream = response.getOutputStream();
            baos.writeTo(outputStream);
            outputStream.flush();
        } catch (Exception e) {
            log.error("Unable to write report to the output stream", e);
        }
    }
}
