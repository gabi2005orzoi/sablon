package org.example.sablonpractic.utils.paging;

import java.util.List;

/**
 * Represents a page of results with content and total count.
 * 
 * @param <E> The type of elements in the page
 */
public class Page<E> {
    private List<E> content;
    private int totalElementCount;

    public Page(List<E> content, int totalElementCount) {
        this.content = content;
        this.totalElementCount = totalElementCount;
    }

    public List<E> getContent() {
        return content;
    }

    public int getTotalElementCount() {
        return totalElementCount;
    }

    /**
     * Calculates total number of pages.
     * 
     * @param pageSize The size of each page
     * @return Total number of pages
     */
    public int getTotalPages(int pageSize) {
        if (pageSize <= 0)
            return 0;
        return (int) Math.ceil((double) totalElementCount / pageSize);
    }
}
