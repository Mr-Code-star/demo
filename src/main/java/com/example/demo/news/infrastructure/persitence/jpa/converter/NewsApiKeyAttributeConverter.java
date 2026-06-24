package com.example.demo.news.infrastructure.persitence.jpa.converter;

import com.example.demo.news.domain.model.valueobjects.NewsApiKey;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class NewsApiKeyAttributeConverter implements AttributeConverter<NewsApiKey, String> {

    @Override
    public String convertToDatabaseColumn(NewsApiKey attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public NewsApiKey convertToEntityAttribute(String dbData) {
        return dbData == null ? null : new NewsApiKey(dbData);
    }
}
