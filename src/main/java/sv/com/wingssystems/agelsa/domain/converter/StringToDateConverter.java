package sv.com.wingssystems.agelsa.domain.converter;


import sv.com.wingssystems.agelsa.utils.Constants;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Converter
public class StringToDateConverter implements AttributeConverter<LocalDate, String> {

    @Override
    public String convertToDatabaseColumn(LocalDate localDate) {
        return localDate.format(DateTimeFormatter.ofPattern(Constants.DATABASE_DATE_FORMAT));
    }

    @Override
    public LocalDate convertToEntityAttribute(String s) {
        return LocalDate.parse(s, DateTimeFormatter.ofPattern(Constants.DATABASE_DATE_FORMAT));
    }
}
