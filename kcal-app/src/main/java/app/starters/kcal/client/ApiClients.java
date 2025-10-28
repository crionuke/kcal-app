package app.starters.kcal.client;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.Getter;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@Getter
@ApplicationScoped
public class ApiClients {

    final GuestApiClient guestApiClient;

    public ApiClients(@RestClient final GuestApiClient guestApiClient) {
        this.guestApiClient = guestApiClient;
    }
}
