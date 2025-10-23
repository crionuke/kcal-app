package app.starters.kcal.service;

import jakarta.enterprise.context.ApplicationScoped;

import java.text.Normalizer;
import java.util.Arrays;

@ApplicationScoped
public class TsQueryService {

    public String buildTsQuery(final String phrase) {
        if (phrase == null || phrase.isBlank()) {
            return "";
        }

        final var prepared = Normalizer.normalize(phrase, Normalizer.Form.NFKC).toLowerCase()
                .replaceAll("[^\\p{L}\\p{N}\\s]", " ")
                .trim();

        final var parts = Arrays.stream(prepared.split("\\s+"))
                .filter(s -> !s.isBlank())
                .filter(s -> s.length() >= 2)
                .map(s -> s + ":*")
                .toList();

        return String.join(" & ", parts);
    }
}
