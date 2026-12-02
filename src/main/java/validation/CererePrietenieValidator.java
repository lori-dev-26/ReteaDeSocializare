package validation;

import domain.CererePrietenie;

public class CererePrietenieValidator implements Validator<CererePrietenie> {

    public CererePrietenieValidator() {
    }

    @Override
    public void validate(CererePrietenie cerere) {
        if (cerere == null) {
            throw new ValidationException("Cererea nu poate fi null.");
        }

        StringBuilder erori = new StringBuilder();

        if (cerere.getFrom() == null || cerere.getTo() == null) {
            erori.append("Cererea trebuie sa aiba expeditor si destinatar.\n");
        } else if (cerere.getFrom().equals(cerere.getTo())) {
            erori.append("Nu iti poti trimite o cerere de prietenie tie insuti.\n");
        }

        if (cerere.getStatus() == null) {
            erori.append("Statusul cererii nu poate fi null.\n");
        }

        if (cerere.getDate() == null) {
            erori.append("Data cererii nu poate fi null.\n");
        }

        if (erori.length() > 0) {
            throw new ValidationException(erori.toString().trim());
        }
    }
}
