package repository;

import domain.Prietenie;
import domain.Tuple;
import validation.Validator;

import java.time.LocalDateTime;
import java.util.List;


public class PrietenieFileRepository extends AbstractFileRepository<Tuple<Long, Long>, Prietenie> {

    /**
     * @param validator
     * @param fileName
     * @throws RepositoryException
     */
    public PrietenieFileRepository(Validator<Prietenie> validator, String fileName) {
        super(validator, fileName);
    }

    @Override
    protected Prietenie extractEntity(List<String> attributes) {
        if (attributes.size() != 3) {
            throw new IllegalArgumentException(
                    "se așteptau 3 câmpuri (idUtilizator1;idUtilizator2;data), dar sunt " + attributes.size());
        }
        Long idUtilizator1 = Long.parseLong(attributes.get(0).trim());
        Long idUtilizator2 = Long.parseLong(attributes.get(1).trim());
        LocalDateTime data = LocalDateTime.parse(attributes.get(2).trim());
        return new Prietenie(idUtilizator1, idUtilizator2, data);
    }

    @Override
    protected String createEntityAsString(Prietenie prietenie) {
        return prietenie.getIdUtilizator1() + ";" + prietenie.getIdUtilizator2() + ";" + prietenie.getData();
    }
}
