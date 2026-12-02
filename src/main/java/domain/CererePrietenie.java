package domain;

import java.time.LocalDateTime;

public class CererePrietenie extends Entity<Long> {
    private final Long from;
    private final Long to;
    private final StatusCerere status;
    private final LocalDateTime date;

    public CererePrietenie(Long id, Long from, Long to, StatusCerere status, LocalDateTime date) {
        super(id);
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    public Long getFrom() {
        return from;
    }

    public Long getTo() {
        return to;
    }

    public StatusCerere getStatus() {
        return status;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public CererePrietenie cuStatus(StatusCerere nouStatus) {
        return new CererePrietenie(getId(), from, to, nouStatus, date);
    }

    public boolean esteIntre(Long id1, Long id2) {
        return (from.equals(id1) && to.equals(id2)) || (from.equals(id2) && to.equals(id1));
    }

    @Override
    public String toString() {
        return "CererePrietenie{id=" + getId() + ", " + from + " -> " + to + ", " + status + ", " + date + "}";
    }
}