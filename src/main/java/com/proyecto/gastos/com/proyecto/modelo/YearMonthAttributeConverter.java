package com.proyecto.gastos.com.proyecto.modelo;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.YearMonth;

@Converter
public class YearMonthAttributeConverter implements AttributeConverter<YearMonth, String> {

    @Override
    public String convertToDatabaseColumn(YearMonth mes) {
        return mes == null ? null : mes.toString();
    }

    @Override
    public YearMonth convertToEntityAttribute(String mes) {
        return mes == null ? null : YearMonth.parse(mes);
    }
}
