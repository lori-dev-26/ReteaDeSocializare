package domain;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Prietenie extends Entity<Tuple<Long, Long>> {
    private final LocalDateTime data;

    public Prietenie(Long idUtilizator1, Long idUtilizator2) {
        this(idUtilizator1, idUtilizator2, LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
    }

    public Prietenie(Long idUtilizator1, Long idUtilizator2, LocalDateTime data) {
        super(normalize(idUtilizator1, idUtilizator2));
        this.data = data;
    }

    private static Tuple<Long, Long> normalize(Long a, Long b) {
        if (a == null || b == null || a <= b) {
            return new Tuple<Long, Long>(a, b);
        }
        return new Tuple<Long, Long>(b, a);
    }

    public Long getIdUtilizator1() {
        return getId().getFirst();
    }

    public Long getIdUtilizator2() {
        return getId().getSecond();
    }

    public LocalDateTime getData() {
        return data;
    }

    public boolean contine(Long idUtilizator) {
        return Objects.equals(getIdUtilizator1(), idUtilizator) || Objects.equals(getIdUtilizator2(), idUtilizator);
    }

    @Override
    public String toString() {
        return "Prietenie{" + getIdUtilizator1() + " - " + getIdUtilizator2() + ", din " + data + "}";
    }
}
