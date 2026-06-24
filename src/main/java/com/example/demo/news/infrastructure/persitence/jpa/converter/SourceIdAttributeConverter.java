package com.example.demo.news.infrastructure.persitence.jpa.converter;

import com.example.demo.news.domain.model.valueobjects.SourceId;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class SourceIdAttributeConverter implements AttributeConverter<SourceId, String> {
    @Override
    public String convertToDatabaseColumn(SourceId attribute) {
        return attribute == null ? null: attribute.value();
    }

    @Override
    public SourceId convertToEntityAttribute(String dbData) {
        return dbData == null ? null : new SourceId(dbData);
    }
}
