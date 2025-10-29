package sv.com.wingssystems.agelsa.utils;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.beans.FeatureDescriptor;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Constants {
    public static final String SERVICE_RESPONSE_NAME = "serviceResponse";
    public static final String DATE_FORMAT = "dd/MM/yyyy";

    public static final String DATABASE_DATE_FORMAT = "yyyy/MM/dd";
    public static final String TIME_FORMAT = "HH:mm:ss";
    public static final String DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm:ss";
    public static final String S2_TEXT_SEPARATOR = "-";
    public static final String APPLICATION_VND_MS_EXCEL = "application/vnd.ms-excel";
    public static final String APPLICATION_VND_WORD_DOCUMENT = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    public static final String APPLICATION_PDF = "application/pdf";
    public static final String EXTENSION_XLS = "xls";
    public static final String EXTENSION_PDF = "pdf";
    public static final String EXTENSION_DOCX = "docx";
    public static final String MSG_NOT_FOUND = "msjNotFound";

    public static final String MSG_FOUND_NIT ="Se encontro un Nit repetido";

    public static final String MSG_FOUND_DUI ="Se encontro un Dui repetido";

    public static final String MSG_FOUND_NOMBRE ="Se encontro un Nombre repetido repetido";

    public static final String MSG_FOUND_REGISTRO ="Se encontro un Registro repetido";

    private Constants() {
        throw new IllegalStateException("Constants class must not be instantiated!");
    }

    public static String[] getNullPropertyNames(Object source) {
        final BeanWrapper wrappedSource = new BeanWrapperImpl(source);
        return Stream.of(wrappedSource.getPropertyDescriptors()).map(FeatureDescriptor::getName)
                .filter(propertyName -> wrappedSource.getPropertyValue(propertyName) == null).toArray(String[]::new);
    }

    public static String convertBindingResultErrorsToString(BindingResult bindingResult){
        List<String> errors = new ArrayList<>();
        for(FieldError error: bindingResult.getFieldErrors()){
            errors.add(error.getDefaultMessage());
        }
        return String.join("@", errors);
    }
}
