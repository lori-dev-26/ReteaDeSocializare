package util.paging;

import java.util.List;

public record Page<E>(List<E> elementsOnPage, long totalNumberOfElements) {

    public long totalPages(int pageSize) {
        return (totalNumberOfElements + pageSize - 1) / pageSize;
    }
}
