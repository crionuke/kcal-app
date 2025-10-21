package app.starters.kcal.product;

public class ProductNotFound extends RuntimeException {

    public ProductNotFound(final Long id) {
        super("Product not found for id: " + id);
    }
}
