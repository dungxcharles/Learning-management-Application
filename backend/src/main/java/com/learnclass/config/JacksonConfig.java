package com.learnclass.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.deser.std.StdScalarDeserializer;
import com.fasterxml.jackson.databind.deser.std.StringDeserializer;
import com.fasterxml.jackson.databind.type.LogicalType;
import com.fasterxml.jackson.datatype.jsr310.deser.InstantDeserializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.Instant;

/**
 * Quy tắc đọc JSON dùng chung cho mọi endpoint.
 * KT-016: giá trị phải đúng kiểu JSON; không tự đổi số/boolean thành chuỗi hoặc chuỗi thành số/boolean.
 * KT-008: ký tự NUL trong chuỗi bị từ chối vì PostgreSQL không lưu được.
 */
@Configuration
public class JacksonConfig {

    @Bean
    Jackson2ObjectMapperBuilderCustomizer strictJsonInput() {
        return builder -> builder
                .featuresToDisable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
                .deserializerByType(String.class, new NulRejectingStringDeserializer())
                .deserializerByType(Instant.class, new IsoInstantDeserializer())
                // ALLOW_COERCION_OF_SCALARS không áp dụng cho kiểu đích là chuỗi
                .postConfigurer(mapper -> mapper.coercionConfigFor(LogicalType.Textual)
                        .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                        .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                        .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail));
    }

    /** Giữ được đường dẫn trường (vd. {@code questions[0].content}) để trả {@code fieldErrors}. */
    public static class NulCharacterException extends JsonMappingException {
        NulCharacterException(JsonParser parser) {
            super(parser, "NUL character is not allowed");
        }

        public String fieldName() {
            StringBuilder name = new StringBuilder();
            for (Reference reference : getPath()) {
                if (reference.getFieldName() == null) {
                    name.append('[').append(reference.getIndex()).append(']');
                } else {
                    name.append(name.isEmpty() ? "" : ".").append(reference.getFieldName());
                }
            }
            return name.toString();
        }
    }

    private static class NulRejectingStringDeserializer extends StringDeserializer {
        @Override
        public String deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            String value = super.deserialize(parser, context);
            if (value != null && value.indexOf('\0') >= 0) {
                throw new NulCharacterException(parser);
            }
            return value;
        }
    }

    /** Thời điểm chỉ nhận chuỗi ISO-8601; InstantDeserializer mặc định nhận cả epoch dạng số và chuỗi số. */
    private static class IsoInstantDeserializer extends StdScalarDeserializer<Instant> {
        IsoInstantDeserializer() {
            super(Instant.class);
        }

        @Override
        public Instant deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            if (!parser.hasToken(JsonToken.VALUE_STRING)) {
                return (Instant) context.handleUnexpectedToken(Instant.class, parser);
            }
            if (!parser.getText().contains("T")) {
                return (Instant) context.handleWeirdStringValue(Instant.class, parser.getText(), "expected ISO-8601 date-time");
            }
            return InstantDeserializer.INSTANT.deserialize(parser, context);
        }
    }
}
