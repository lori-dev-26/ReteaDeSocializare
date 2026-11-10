package util;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public final class Colectii {
    private Colectii() {
    }

    public static <T> Stream<T> stream(Iterable<T> elemente) {
        return StreamSupport.stream(elemente.spliterator(), false);
    }
}
