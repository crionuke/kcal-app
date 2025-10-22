package app.starters.schema.kcal.record;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum RecordSortBy {
    ID_ASC("id,asc", true),
    ID_DESC("id,desc", false),
    CREATED_AT_ASC("createdAt,asc", true),
    CREATED_AT_DESC("createdAt,desc", false),
    CREATED_BY_ASC("createdBy,asc", true),
    CREATED_BY_DESC("createdBy,desc", false),
    DAY_DATE_ASC("dayDate,asc", true),
    DAY_DATE_DESC("dayDate,desc", false),
    MEAL_TYPE_ASC("mealType,asc", true),
    MEAL_TYPE_DESC("mealType,desc", false);

    public final String sortBy;
    public final boolean asc;

    RecordSortBy(final String sortBy, final boolean asc) {
        this.sortBy = sortBy;
        this.asc = asc;
    }

    public String getSortBy() {
        return sortBy;
    }

    public boolean isAsc() {
        return asc;
    }

    @JsonValue
    public String toJson() {
        return sortBy;
    }

    @JsonCreator
    public static RecordSortBy fromString(final String sortBy) {
        return Arrays.stream(RecordSortBy.values())
                .filter(value -> value.sortBy.equals(sortBy))
                .findFirst()
                .orElseThrow();
    }
}
