package app.starters.kcal.page.changeGoal;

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
public class ChangeGoalService {

    final ObjectMapper objectMapper;

    public BigDecimal parseGoalValue(final ChangeGoalForm form,
                                     final List<ChangeGoalError> errors) {
        final BigDecimal goalValue;

        if (form.getGoalValue() == null || form.getGoalValue().isBlank()) {
            errors.add(ChangeGoalError.GOAL_VALUE_REQUIRED);
        } else {
            try {
                goalValue = new BigDecimal(form.getGoalValue().trim());
                if (goalValue.compareTo(BigDecimal.ZERO) <= 0) {
                    errors.add(ChangeGoalError.GOAL_VALUE_MUST_BE_POSITIVE);
                }

                return goalValue;
            } catch (NumberFormatException e) {
                errors.add(ChangeGoalError.GOAL_VALUE_INVALID_NUMBER);
            }
        }

        return null;
    }

    @SneakyThrows
    public NewCookie encodeErrorCookie(final List<ChangeGoalError> errors) {
        final var value = objectMapper.writeValueAsString(errors);
        return new NewCookie.Builder(ChangeGoalCookie.ERROR_COOKIE)
                .value(URLEncoder.encode(value, StandardCharsets.UTF_8))
                .path("/")
                .maxAge(60)
                .httpOnly(true)
                .build();
    }

    public List<ChangeGoalError> decodeErrorCookie(final Cookie cookie) {
        try {
            final var value = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
            return objectMapper.readValue(value, new TypeReference<>() {
            });
        } catch (IOException e) {
            return List.of();
        }
    }

    public NewCookie clearErrorCookie() {
        return new NewCookie.Builder(ChangeGoalCookie.ERROR_COOKIE)
                .value("")
                .maxAge(0)
                .path("/")
                .httpOnly(true)
                .build();
    }
}
