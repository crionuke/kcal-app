package app.starters.schema.kcal.product;

public enum ProductIcon {
    EGG_FRIED("bi-egg-fried"),
    EGG("bi-egg"),
    APPLE("bi-apple"),
    FISH("bi-fish"),
    CUP_HOT("bi-cup-hot"),
    CUP_STRAW("bi-cup-straw"),
    BREAD_SLICE("bi-bread-slice"),
    BASKET("bi-basket"),
    CAKE2("bi-cake2"),
    COOKIE("bi-cookie"),
    ICE_CREAM("bi-ice-cream"),
    PIZZA("bi-pizza"),
    CARROT("bi-carrot"),
    AVOCADO("bi-avocado"),
    PEPPER("bi-pepper"),
    BANANA("bi-banana"),
    CHERRY("bi-cherry"),
    ORANGE("bi-orange");

    private final String cssClass;

    ProductIcon(final String cssClass) {
        this.cssClass = cssClass;
    }

    public String getCssClass() {
        return cssClass;
    }
}
