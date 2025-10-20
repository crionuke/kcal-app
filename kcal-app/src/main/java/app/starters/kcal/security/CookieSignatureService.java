package app.starters.kcal.security;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@ApplicationScoped
@AllArgsConstructor
public class CookieSignatureService {
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String DELIMITER = ".";

    final AnonymousAuthConfig config;

    public String sign(final String value) {
        final var secret = config.cookie().secret();

        try {
            final var mac = Mac.getInstance(HMAC_ALGORITHM);
            final var secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
            mac.init(secretKey);

            final var signedBytes = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
            final var signature = Base64.getUrlEncoder().withoutPadding().encodeToString(signedBytes);

            return value + DELIMITER + signature;
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to sign cookie value", e);
        }
    }

    public String verify(final String signedValue) {
        if (signedValue == null || !signedValue.contains(DELIMITER)) {
            throw new IllegalArgumentException("Invalid value format");
        }

        final var lastDelimiterIndex = signedValue.lastIndexOf(DELIMITER);
        final var value = signedValue.substring(0, lastDelimiterIndex);
        final var signature = signedValue.substring(lastDelimiterIndex + 1);

        final var expectedSignedValue = sign(value);
        final var expectedDelimiterIndex = expectedSignedValue.lastIndexOf(DELIMITER);
        final var expectedSignature = expectedSignedValue.substring(expectedDelimiterIndex + 1);

        if (!expectedSignature.equals(signature)) {
            throw new IllegalArgumentException("Invalid cookie signature");
        }

        return value;
    }
}
