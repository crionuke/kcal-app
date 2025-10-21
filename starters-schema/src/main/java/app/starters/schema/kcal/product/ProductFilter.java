package app.starters.schema.kcal.product;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.QueryParam;

import java.util.List;

public class ProductFilter {

    @Size(max = 100)
    @QueryParam("ids")
    public List<Long> ids;

    @QueryParam("deleted")
    public Boolean deleted;

    @Size(max = 1)
    @QueryParam("createdBy")
    public List<String> createdBy;

    @Size(max = 10)
    @QueryParam("sortBy")
    public List<ProductSortBy> sortBy;

    @Min(0)
    @QueryParam("page")
    public Integer page;

    @Min(1)
    @Max(100)
    @QueryParam("size")
    public Integer size;
}
