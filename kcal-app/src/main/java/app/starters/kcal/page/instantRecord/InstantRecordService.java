package app.starters.kcal.page.instantRecord;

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
public class InstantRecordService {

    final ObjectMapper objectMapper;

    public BigDecimal parseEnergyValue(final InstantRecordForm form,
                                        final List<InstantRecordError> errors) {
        if (form.getEnergy() == null || form.getEnergy().trim().isEmpty()) {
            errors.add(InstantRecordError.ENERGY_REQUIRED);
            return null;
        }

        try {
            final var energy = new BigDecimal(form.getEnergy().trim());
            if (energy.compareTo(BigDecimal.ZERO) <= 0) {
                errors.add(InstantRecordError.ENERGY_INVALID);
                return null;
            }
            return energy;
        } catch (NumberFormatException e) {
            errors.add(InstantRecordError.ENERGY_INVALID);
            return null;
        }
    }

    @SneakyThrows
    public NewCookie encodeErrorCookie(final List<InstantRecordError> errors) {
        final var value = objectMapper.writeValueAsString(errors);
        return new NewCookie.Builder(InstantRecordCookie.ERROR_COOKIE)
                .value(URLEncoder.encode(value, StandardCharsets.UTF_8))
                .path("/")
                .maxAge(60)
                .httpOnly(true)
                .build();
    }

    public List<InstantRecordError> decodeErrorCookie(final Cookie cookie) {
        try {
            final var value = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
            return objectMapper.readValue(value, new TypeReference<>() {
            });
        } catch (IOException e) {
            return List.of();
        }
    }

    public NewCookie clearErrorCookie() {
        return new NewCookie.Builder(InstantRecordCookie.ERROR_COOKIE)
                .value("")
                .maxAge(0)
                .path("/")
                .httpOnly(true)
                .build();
    }
}
