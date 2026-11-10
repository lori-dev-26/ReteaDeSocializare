package validation;

import domain.Utilizator;

public class UtilizatorValidator implements Validator<Utilizator> {
    public UtilizatorValidator() {
    }

    @Override
    public void validate(Utilizator utilizator) {
        if (utilizator == null) {
            throw new ValidationException("Utilizatorul nu poate fi null.");
        }

        StringBuilder erori = new StringBuilder();

        if (utilizator.getId() == null || utilizator.getId() < 0) {
            erori.append("Id-ul trebuie sa fie un numar nenegativ.\n");
        }

        if (esteGol(utilizator.getPrenume())) {
            erori.append("Prenumele nu poate fi gol.\n");
        } else if (utilizator.getPrenume().contains(";")) {
            erori.append("Prenumele nu poate contine caracterul ';'.\n");
        }

        if (esteGol(utilizator.getNume())) {
            erori.append("Numele nu poate fi gol.\n");
        } else if (utilizator.getNume().contains(";")) {
            erori.append("Numele nu poate contine caracterul ';'.\n");
        }

        if (erori.length() > 0) {
            throw new ValidationException(erori.toString().trim());
        }
    }

    private boolean esteGol(String s) {
        return s == null || s.trim().isEmpty();
    }
}
