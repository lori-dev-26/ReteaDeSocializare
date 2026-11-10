package repository;

import domain.Prietenie;
import domain.Utilizator;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public final class FormateFisier {
    private static final String SEPARATOR = ";";

    private FormateFisier() {
    }

    private static List<String> campuri(String linie) {
        return Arrays.asList(linie.split(SEPARATOR, -1));
    }

    public static Utilizator utilizatorDinLinie(String linie) {
        List<String> atribute = campuri(linie);
        if (atribute.size() != 3) {
            throw new IllegalArgumentException(
                    "se așteptau 3 câmpuri (id;prenume;nume), dar sunt " + atribute.size());
        }
        Long id = Long.parseLong(atribute.get(0).trim());
        return new Utilizator(id, atribute.get(1).trim(), atribute.get(2).trim());
    }

    public static String utilizatorCaLinie(Utilizator utilizator) {
        return utilizator.getId() + SEPARATOR + utilizator.getPrenume() + SEPARATOR + utilizator.getNume();
    }

    public static Prietenie prietenieDinLinie(String linie) {
        List<String> atribute = campuri(linie);
        if (atribute.size() != 3) {
            throw new IllegalArgumentException(
                    "se așteptau 3 câmpuri (idUtilizator1;idUtilizator2;data), dar sunt " + atribute.size());
        }
        Long idUtilizator1 = Long.parseLong(atribute.get(0).trim());
        Long idUtilizator2 = Long.parseLong(atribute.get(1).trim());
        LocalDateTime data = LocalDateTime.parse(atribute.get(2).trim());
        return new Prietenie(idUtilizator1, idUtilizator2, data);
    }

    public static String prietenieCaLinie(Prietenie prietenie) {
        return prietenie.getIdUtilizator1() + SEPARATOR + prietenie.getIdUtilizator2()
                + SEPARATOR + prietenie.getData();
    }
}
