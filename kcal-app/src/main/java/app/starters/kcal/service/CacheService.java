package app.starters.kcal.service;

import app.starters.kcal.page.FormType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.value.ValueCommands;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.Optional;

@Slf4j
@ApplicationScoped
public class CacheService {

    private final ValueCommands<String, String> commands;
    private final ObjectMapper objectMapper;

    public CacheService(final RedisDataSource dataSource, final ObjectMapper objectMapper) {
        this.commands = dataSource.value(String.class);
        this.objectMapper = objectMapper;
    }

    public <T> void putFormDraft(final String userId,
                                 final FormType formType,
                                 final T formData,
                                 final Duration ttl) {
        final var key = buildFormDraftKey(userId, formType);

        try {
            final var json = objectMapper.writeValueAsString(formData);
            put(key, json, ttl);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize form draft for user {} and form type {}. {}", userId, formType.getKey(),
                    e.getMessage());
        }
    }

    public <T> void putFormDraft(final String userId,
                                 final FormType formType,
                                 final String keySuffix,
                                 final T formData,
                                 final Duration ttl) {
        final var key = buildFormDraftKey(userId, formType, keySuffix);

        try {
            final var json = objectMapper.writeValueAsString(formData);
            put(key, json, ttl);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize form draft for user {} and form type {}. {}", userId,
                    formType.getKeyWithSuffix(keySuffix), e.getMessage());
        }
    }

    public <T> Optional<T> getFormDraft(final String userId, final FormType formType, final Class<T> clazz) {
        final var key = buildFormDraftKey(userId, formType);
        final var value = get(key);
        if (value.isEmpty()) {
            return Optional.empty();
        }

        try {
            final var formData = objectMapper.readValue(value.get(), clazz);
            return Optional.of(formData);
        } catch (JsonProcessingException e) {
            log.warn("Failed to deserialize form draft for user {} and form type {}. {}", userId, formType.getKey(),
                    e.getMessage());
            return Optional.empty();
        }
    }

    public <T> Optional<T> getFormDraft(final String userId,
                                        final FormType formType,
                                        final String keySuffix,
                                        final Class<T> clazz) {
        final var key = buildFormDraftKey(userId, formType, keySuffix);
        final var value = get(key);
        if (value.isEmpty()) {
            return Optional.empty();
        }

        try {
            final var formData = objectMapper.readValue(value.get(), clazz);
            return Optional.of(formData);
        } catch (JsonProcessingException e) {
            log.warn("Failed to deserialize form draft for user {} and form type {}. {}", userId,
                    formType.getKeyWithSuffix(keySuffix), e.getMessage());
            return Optional.empty();
        }
    }

    public void deleteFormDraft(final String userId, final FormType formType) {
        final var key = buildFormDraftKey(userId, formType);
        delete(key);
    }

    public void deleteFormDraft(final String userId, final FormType formType, final String keySuffix) {
        final var key = buildFormDraftKey(userId, formType, keySuffix);
        delete(key);
    }

    public void put(final String key, final String value, final Duration ttl) {
        try {
            commands.setex(key, ttl.getSeconds(), value);
        } catch (Exception e) {
            log.warn("Failed to cache value for key {}. {}", key, e.getMessage());
        }
    }

    public Optional<String> get(final String key) {
        try {
            final var value = commands.get(key);
            if (value == null) {
                return Optional.empty();
            }

            return Optional.of(value);
        } catch (Exception e) {
            log.warn("Failed to retrieve cached value for key {}. {}", key, e.getMessage());
            return Optional.empty();
        }
    }

    public void delete(final String key) {
        try {
            commands.getdel(key);
        } catch (Exception e) {
            log.warn("Failed to delete cached value for key {}. {}", key, e.getMessage());
        }
    }

    private String buildFormDraftKey(final String userId, final FormType formType) {
        return "form-draft:" + userId + ":" + formType.getKey();
    }

    private String buildFormDraftKey(final String userId, final FormType formType, final String keySuffix) {
        return "form-draft:" + userId + ":" + formType.getKeyWithSuffix(keySuffix);
    }
}
