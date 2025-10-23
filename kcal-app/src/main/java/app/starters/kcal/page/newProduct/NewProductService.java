package app.starters.kcal.page.newProduct;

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
public class NewProductService {

    final ObjectMapper objectMapper;

    public BigDecimal parseEnergy(final NewProductForm form,
                                  final List<NewProductError> errors) {
        if (form.getEnergy() == null || form.getEnergy().trim().isEmpty()) {
            errors.add(NewProductError.ENERGY_REQUIRED);
            return null;
        }

        try {
            final var energy = new BigDecimal(form.getEnergy().trim());
            if (energy.compareTo(BigDecimal.ZERO) < 0) {
                errors.add(NewProductError.ENERGY_MUST_BE_NON_NEGATIVE);
                return null;
            }
            return energy;
        } catch (NumberFormatException e) {
            errors.add(NewProductError.ENERGY_INVALID_NUMBER);
            return null;
        }
    }

    public BigDecimal parseCarbs(final NewProductForm form,
                                 final List<NewProductError> errors) {
        if (form.getCarbs() == null || form.getCarbs().trim().isEmpty()) {
            return null;
        }

        try {
            final var carbs = new BigDecimal(form.getCarbs().trim());
            if (carbs.compareTo(BigDecimal.ZERO) < 0) {
                errors.add(NewProductError.CARBS_MUST_BE_NON_NEGATIVE);
                return null;
            }
            return carbs;
        } catch (NumberFormatException e) {
            errors.add(NewProductError.CARBS_INVALID_NUMBER);
            return null;
        }
    }

    public BigDecimal parseProteins(final NewProductForm form,
                                    final List<NewProductError> errors) {
        if (form.getProteins() == null || form.getProteins().trim().isEmpty()) {
            return null;
        }

        try {
            final var proteins = new BigDecimal(form.getProteins().trim());
            if (proteins.compareTo(BigDecimal.ZERO) < 0) {
                errors.add(NewProductError.PROTEINS_MUST_BE_NON_NEGATIVE);
                return null;
            }
            return proteins;
        } catch (NumberFormatException e) {
            errors.add(NewProductError.PROTEINS_INVALID_NUMBER);
            return null;
        }
    }

    public BigDecimal parseFats(final NewProductForm form,
                                final List<NewProductError> errors) {
        if (form.getFats() == null || form.getFats().trim().isEmpty()) {
            return null;
        }

        try {
            final var fats = new BigDecimal(form.getFats().trim());
            if (fats.compareTo(BigDecimal.ZERO) < 0) {
                errors.add(NewProductError.FATS_MUST_BE_NON_NEGATIVE);
                return null;
            }
            return fats;
        } catch (NumberFormatException e) {
            errors.add(NewProductError.FATS_INVALID_NUMBER);
            return null;
        }
    }

    @SneakyThrows
    public NewCookie encodeErrorCookie(final List<NewProductError> errors) {
        final var value = objectMapper.writeValueAsString(errors);
        return new NewCookie.Builder(NewProductCookie.ERROR_COOKIE)
                .value(URLEncoder.encode(value, StandardCharsets.UTF_8))
                .path("/")
                .maxAge(60)
                .httpOnly(true)
                .build();
    }

    public List<NewProductError> decodeErrorCookie(final Cookie cookie) {
        try {
            final var value = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
            return objectMapper.readValue(value, new TypeReference<>() {
            });
        } catch (IOException e) {
            return List.of();
        }
    }

    public NewCookie clearErrorCookie() {
        return new NewCookie.Builder(NewProductCookie.ERROR_COOKIE)
                .value("")
                .maxAge(0)
                .path("/")
                .httpOnly(true)
                .build();
    }
}
