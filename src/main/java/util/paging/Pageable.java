package util.paging;

public record Pageable(int pageNumber, int pageSize) {

    public Pageable {
        if (pageNumber < 0 || pageSize <= 0) {
            throw new IllegalArgumentException("trebuie mai mult de o pagina si pagina sa nu fie goala");
        }
    }

    public long offset() {
        return (long) pageNumber * pageSize;
    }
}
