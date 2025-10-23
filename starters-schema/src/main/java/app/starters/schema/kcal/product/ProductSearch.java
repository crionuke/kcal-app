package app.starters.schema.kcal.product;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.QueryParam;

public class ProductSearch {

    @NotNull
    @Size(min = 1, max = 255)
    @QueryParam("phrase")
    public String phrase;

    @Min(1)
    @Max(100)
    @QueryParam("size")
    public Integer size;
}
