package validation;

import domain.Prietenie;

public class PrietenieValidator implements Validator<Prietenie> {
    public PrietenieValidator() {
    }

    @Override
    public void validate(Prietenie prietenie) {
        if (prietenie == null) {
            throw new ValidationException("Prietenia nu poate fi null.");
        }

        StringBuilder erori = new StringBuilder();

        if (prietenie.getIdUtilizator1() == null || prietenie.getIdUtilizator2() == null) {
            erori.append("Trebuie specificati ambii utilizatori.\n");
        } else if (prietenie.getIdUtilizator1().equals(prietenie.getIdUtilizator2())) {
            erori.append("Un utilizator nu poate fi prieten cu el insusi.\n");
        }

        if (prietenie.getData() == null) {
            erori.append("Data prieteniei nu poate fi null.\n");
        }

        if (erori.length() > 0) {
            throw new ValidationException(erori.toString().trim());
        }
    }
}
