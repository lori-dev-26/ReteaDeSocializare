package domain;

public class Utilizator extends Entity<Long> {
    private final String prenume;
    private final String nume;

    /**
     * @param id      id utilizator
     * @param prenume prenume utilizator
     * @param nume    nume de familie util.
     */
    public Utilizator(Long id, String prenume, String nume) {
        super(id);
        this.prenume = prenume;
        this.nume = nume;
    }

    public String getPrenume() {
        return prenume;
    }

    public String getNume() {
        return nume;
    }

    @Override
    public String toString() {
        return "Utilizator{id=" + getId() + ", prenume='" + prenume + "', nume='" + nume + "'}";
    }
}
