package app.starters.kcal.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Service for signing and verifying cookie values using HMAC-SHA256.
 */
@ApplicationScoped
public class CookieSignatureService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String DELIMITER = ".";

    @Inject
    AnonymousAuthConfig config;

    /**
     * Signs a cookie value with HMAC-SHA256.
     *
     * @param value the value to sign
     * @return signed value in format: {value}.{signature}
     */
    public String sign(String value) {
        String secret = config.cookie().secret()
                .orElseThrow(() -> new IllegalStateException("Anonymous auth cookie secret not configured"));

        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
            mac.init(secretKey);

            byte[] signatureBytes = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
            String signature = Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);

            return value + DELIMITER + signature;
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to sign cookie value", e);
        }
    }

    /**
     * Verifies a signed cookie value and extracts the original value.
     *
     * @param signedValue the signed value in format: {value}.{signature}
     * @return the original value if signature is valid
     * @throws IllegalArgumentException if signature is invalid or format is incorrect
     */
    public String verify(String signedValue) {
        if (signedValue == null || !signedValue.contains(DELIMITER)) {
            throw new IllegalArgumentException("Invalid signed value format");
        }

        int lastDelimiterIndex = signedValue.lastIndexOf(DELIMITER);
        String value = signedValue.substring(0, lastDelimiterIndex);
        String providedSignature = signedValue.substring(lastDelimiterIndex + 1);

        String expectedSignedValue = sign(value);
        int expectedDelimiterIndex = expectedSignedValue.lastIndexOf(DELIMITER);
        String expectedSignature = expectedSignedValue.substring(expectedDelimiterIndex + 1);

        if (!expectedSignature.equals(providedSignature)) {
            throw new IllegalArgumentException("Invalid cookie signature");
        }

        return value;
    }
}
