package app.starters.kcal.service;

import app.starters.schema.kcal.product.ProductIcon;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.concurrent.ThreadLocalRandom;

@ApplicationScoped
public class IconService {

    public ProductIcon getRandomIcon() {
        final var icons = ProductIcon.values();
        final var randomIndex = ThreadLocalRandom.current().nextInt(icons.length);
        return icons[randomIndex];
    }
}
