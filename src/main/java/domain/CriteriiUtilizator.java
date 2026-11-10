package domain;

import java.util.function.Predicate;
import java.util.function.ToLongFunction;

public final class CriteriiUtilizator {
    private CriteriiUtilizator() {
    }

    public static Predicate<Utilizator> prenumeleIncepeCu(String prefix) {
        return u -> u.getPrenume() != null && u.getPrenume().startsWith(prefix);
    }

    public static Predicate<Utilizator> areNumele(String nume) {
        return u -> u.getNume() != null && u.getNume().equals(nume);
    }

    public static Predicate<Utilizator> areCelPutinPrieteni(ToLongFunction<Utilizator> nrPrieteni, long n) {
        return u -> nrPrieteni.applyAsLong(u) >= n;
    }

    public static Predicate<Utilizator> faraPrieteni(ToLongFunction<Utilizator> nrPrieteni) {
        return u -> nrPrieteni.applyAsLong(u) == 0;
    }
}
