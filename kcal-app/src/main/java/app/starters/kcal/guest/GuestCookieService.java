package app.starters.kcal.guest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.NewCookie;
import lombok.AllArgsConstructor;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@ApplicationScoped
@AllArgsConstructor
public class GuestCookieService {
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String DELIMITER = ".";

    final GuestConfig config;

    public NewCookie createGuestCookie(final String guestUid) {
        final var draftCookie = createDraftCookie();
        final var signedCookie = signCookie(guestUid);
        return draftCookie.value(signedCookie)
                .build();
    }

    public NewCookie createExpiredCookie() {
        final var draftCookie = createDraftCookie();
        return draftCookie.value("")
                .maxAge(0)
                .build();
    }

    public String verifyCookie(final String signedValue) {
        if (signedValue == null || !signedValue.contains(DELIMITER)) {
            throw new IllegalArgumentException("Invalid value format");
        }

        final var lastDelimiterIndex = signedValue.lastIndexOf(DELIMITER);
        final var value = signedValue.substring(0, lastDelimiterIndex);
        final var signature = signedValue.substring(lastDelimiterIndex + 1);

        final var expectedSignedValue = signCookie(value);
        final var expectedDelimiterIndex = expectedSignedValue.lastIndexOf(DELIMITER);
        final var expectedSignature = expectedSignedValue.substring(expectedDelimiterIndex + 1);

        if (!expectedSignature.equals(signature)) {
            throw new IllegalArgumentException("Invalid cookie signature");
        }

        return value;
    }

    NewCookie.Builder createDraftCookie() {
        final var cookieName = config.cookie().name();
        final var maxAge = config.cookie().maxAge();
        final var secure = config.cookie().secure();
        return new NewCookie.Builder(cookieName)
                .maxAge(maxAge)
                .path("/")
                .httpOnly(true)
                .secure(secure)
                .sameSite(NewCookie.SameSite.LAX);
    }

    String signCookie(final String value) {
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
}
