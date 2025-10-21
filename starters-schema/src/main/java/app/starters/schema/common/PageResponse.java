package app.starters.schema.common;

import java.util.List;

public class PageResponse<T> {

    public Integer pageNumber;

    public Integer pageSize;

    public Long totalItems;

    public Long totalPages;

    public Integer itemsCount;

    public List<T> items;
}
