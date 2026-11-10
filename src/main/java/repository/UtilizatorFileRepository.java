package repository;

import domain.Utilizator;
import validation.Validator;

import java.util.List;

public class UtilizatorFileRepository extends AbstractFileRepository<Long, Utilizator> {

    /**
     * @param validator
     * @param fileName
     * @throws RepositoryException
     */
    public UtilizatorFileRepository(Validator<Utilizator> validator, String fileName) {
        super(validator, fileName);
    }

    @Override
    protected Utilizator extractEntity(List<String> attributes) {
        if (attributes.size() != 3) {
            throw new IllegalArgumentException(
                    "se așteptau 3 câmpuri (id;prenume;nume), dar sunt " + attributes.size());
        }
        Long id = Long.parseLong(attributes.get(0).trim());
        return new Utilizator(id, attributes.get(1).trim(), attributes.get(2).trim());
    }

    @Override
    protected String createEntityAsString(Utilizator utilizator) {
        return utilizator.getId() + ";" + utilizator.getPrenume() + ";" + utilizator.getNume();
    }
}
