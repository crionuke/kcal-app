package app.starters.schema.kcal.record;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.QueryParam;

import java.time.LocalDate;
import java.util.List;

public class RecordFilter {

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
    public List<RecordSortBy> sortBy;

    @Min(0)
    @QueryParam("page")
    public Integer page;

    @Min(1)
    @Max(100)
    @QueryParam("size")
    public Integer size;

    @Size(max = 100)
    @QueryParam("productIds")
    public List<Long> productIds;

    @Size(max = 10)
    @QueryParam("mealType")
    public List<MealType> mealType;

    @QueryParam("fromDay")
    public LocalDate fromDay;

    @QueryParam("toDay")
    public LocalDate toDay;
}
