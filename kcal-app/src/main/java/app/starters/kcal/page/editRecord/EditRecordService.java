package app.starters.kcal.page.editRecord;

import app.starters.kcal.page.changeGoal.ChangeGoalError;
import app.starters.kcal.page.changeGoal.ChangeGoalForm;
import app.starters.kcal.record.Record;
import app.starters.kcal.record.RecordService;
import app.starters.schema.kcal.record.UpdateRecord;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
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

@Transactional
@ApplicationScoped
@AllArgsConstructor
public class EditRecordService {

    final RecordService recordService;
    final ObjectMapper objectMapper;

    public Record update(final Long id,
                         final String userId,
                         final UpdateRecord updateRecord) {
        final var record = recordService.getByIdAndCreatedByRequired(id, userId);
        recordService.updateById(record, updateRecord);
        return record;
    }

    public Record delete(final Long id, final String userId) {
        final var record = recordService.getByIdAndCreatedByRequired(id, userId);
        recordService.deleteById(record);
        return record;
    }

    public BigDecimal parseQuantityValue(final EditRecordForm form,
                                         final List<EditRecordError> errors) {
        final BigDecimal quantity;

        if (form.getQuantity() == null || form.getQuantity().isBlank()) {
            errors.add(EditRecordError.QUANTITY_REQUIRED);
        } else {
            try {
                quantity = new BigDecimal(form.getQuantity().trim());
                if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
                    errors.add(EditRecordError.QUANTITY_MUST_BE_POSITIVE);
                }

                return quantity;
            } catch (NumberFormatException e) {
                errors.add(EditRecordError.QUANTITY_INVALID_NUMBER);
            }
        }

        return null;
    }

    public BigDecimal parseEnergyValue(final EditRecordForm form,
                                        final List<EditRecordError> errors) {
        final BigDecimal energy;

        if (form.getEnergy() == null || form.getEnergy().isBlank()) {
            errors.add(EditRecordError.ENERGY_REQUIRED);
        } else {
            try {
                energy = new BigDecimal(form.getEnergy().trim());
                if (energy.compareTo(BigDecimal.ZERO) <= 0) {
                    errors.add(EditRecordError.ENERGY_MUST_BE_POSITIVE);
                }

                return energy;
            } catch (NumberFormatException e) {
                errors.add(EditRecordError.ENERGY_INVALID_NUMBER);
            }
        }

        return null;
    }

    @SneakyThrows
    public NewCookie encodeErrorCookie(final List<EditRecordError> errors) {
        final var value = objectMapper.writeValueAsString(errors);
        return new NewCookie.Builder(EditRecordCookie.ERROR_COOKIE)
                .value(URLEncoder.encode(value, StandardCharsets.UTF_8))
                .path("/")
                .maxAge(60)
                .httpOnly(true)
                .build();
    }

    public List<EditRecordError> decodeErrorCookie(final Cookie cookie) {
        try {
            final var value = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
            return objectMapper.readValue(value, new TypeReference<>() {
            });
        } catch (IOException e) {
            return List.of();
        }
    }

    public NewCookie clearErrorCookie() {
        return new NewCookie.Builder(EditRecordCookie.ERROR_COOKIE)
                .value("")
                .maxAge(0)
                .path("/")
                .httpOnly(true)
                .build();
    }
}
