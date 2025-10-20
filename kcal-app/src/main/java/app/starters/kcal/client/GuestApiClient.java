package app.starters.kcal.client;

import app.starters.schema.core.guest.GuestApi;
import io.quarkus.oidc.client.filter.OidcClientFilter;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@OidcClientFilter(value = "kcal-app")
@RegisterRestClient(configKey = "core-service")
public interface GuestApiClient extends GuestApi {
}
