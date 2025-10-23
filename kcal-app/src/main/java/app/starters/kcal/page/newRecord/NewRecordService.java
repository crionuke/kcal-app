package app.starters.kcal.page.newRecord;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.NewCookie;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@ApplicationScoped
@AllArgsConstructor
public class NewRecordService {

    final ObjectMapper objectMapper;

    public BigDecimal parseQuantityValue(final NewRecordForm form,
                                         final List<NewRecordError> errors) {
        final BigDecimal quantity;

        if (form.getQuantity() == null || form.getQuantity().isBlank()) {
            errors.add(NewRecordError.QUANTITY_REQUIRED);
        } else {
            try {
                quantity = new BigDecimal(form.getQuantity().trim());
                if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
                    errors.add(NewRecordError.QUANTITY_MUST_BE_POSITIVE);
                }

                return quantity;
            } catch (NumberFormatException e) {
                errors.add(NewRecordError.QUANTITY_INVALID_NUMBER);
            }
        }

        return null;
    }

    @SneakyThrows
    public NewCookie encodeErrorCookie(final List<NewRecordError> errors) {
        final var value = objectMapper.writeValueAsString(errors);
        return new NewCookie.Builder(NewRecordCookie.ERROR_COOKIE)
                .value(URLEncoder.encode(value, StandardCharsets.UTF_8))
                .path("/")
                .maxAge(60)
                .httpOnly(true)
                .build();
    }

    public List<NewRecordError> decodeErrorCookie(final Cookie cookie) {
        try {
            final var value = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
            return objectMapper.readValue(value, new TypeReference<>() {
            });
        } catch (IOException e) {
            return List.of();
        }
    }

    public NewCookie clearErrorCookie() {
        return new NewCookie.Builder(NewRecordCookie.ERROR_COOKIE)
                .value("")
                .maxAge(0)
                .path("/")
                .httpOnly(true)
                .build();
    }
}
