package domain;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Prietenie extends Entity<Tuple<Long, Long>> {
    private final LocalDateTime data;

    /**
     * @param idUtilizator1 id u primului utilizator
     * @param idUtilizator2 id u celui de al doilea utilizator
     */
    public Prietenie(Long idUtilizator1, Long idUtilizator2) {
        this(idUtilizator1, idUtilizator2, LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
    }

    /**
     * @param idUtilizator1 id utilizator 1
     * @param idUtilizator2 id utilizator 2
     * @param data          data de cand is prieteni
     */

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

    /**
     * @return id primul utilizator
     */
    public Long getIdUtilizator1() {
        return getId().getFirst();
    }

    /**
     * @return id cel de al doilea utilizator
     */
    public Long getIdUtilizator2() {
        return getId().getSecond();
    }

    /**
     * @return data prieteniei
     */
    public LocalDateTime getData() {
        return data;
    }

    /**
     * @param idUtilizator id utilizator
     * @return returenaaza true daca e in prietenie
     */
    public boolean contine(Long idUtilizator) {
        return Objects.equals(getIdUtilizator1(), idUtilizator) || Objects.equals(getIdUtilizator2(), idUtilizator);
    }

    @Override
    public String toString() {
        return "Prietenie{" + getIdUtilizator1() + " - " + getIdUtilizator2() + ", din " + data + "}";
    }
}
