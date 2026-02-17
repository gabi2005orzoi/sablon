package org.example.sablonpractic.utils.paging;

/**
 * Represents a page request with page number and size.
 */
public class Pageable {
    private int pageNumber;
    private int pageSize;

    public Pageable(int pageNumber, int pageSize) {
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    /**
     * Calculates the SQL OFFSET value.
     * 
     * @return offset = pageNumber * pageSize
     */
    public int getOffset() {
        return pageNumber * pageSize;
    }
}
