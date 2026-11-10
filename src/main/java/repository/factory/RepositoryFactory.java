package repository.factory;

import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import repository.InMemoryRepository;
import repository.PrietenieFileRepository;
import repository.Repository;
import repository.RepositoryException;
import repository.UtilizatorFileRepository;
import repository.db.PrietenieDbRepository;
import repository.db.UtilizatorDbRepository;
import validation.Validator;

import java.util.Properties;

public class RepositoryFactory {
    private final Properties config;

    /**
     * @param config propietatiile configuratiei
     */
    public RepositoryFactory(Properties config) {
        this.config = config;
    }

    /**
     * @param validator
     * @return
     * @throws RepositoryException
     */
    public Repository<Long, Utilizator> createUtilizatorRepository(Validator<Utilizator> validator) {
        RepositoryType type = readType();
        switch (type) {
            case MEMORY:
                return new InMemoryRepository<Long, Utilizator>(validator);
            case FILE:
                return new UtilizatorFileRepository(validator, readProperty("file.utilizatori"));
            case DATABASE:
                return new UtilizatorDbRepository(validator,
                        readProperty("db.url"), readProperty("db.user"), readProperty("db.password"));
            default:
                throw new RepositoryException("Tip de persistență necunoscut: " + type);
        }
    }

    public Repository<Tuple<Long, Long>, Prietenie> createPrietenieRepository(Validator<Prietenie> validator) {
        RepositoryType type = readType();
        switch (type) {
            case MEMORY:
                return new InMemoryRepository<Tuple<Long, Long>, Prietenie>(validator);
            case FILE:
                return new PrietenieFileRepository(validator, readProperty("file.prietenii"));
            case DATABASE:
                return new PrietenieDbRepository(validator,
                        readProperty("db.url"), readProperty("db.user"), readProperty("db.password"));
            default:
                throw new RepositoryException("Tip de persistență necunoscut: " + type);
        }
    }

    private RepositoryType readType() {
        String value = readProperty("repository.type");
        try {
            return RepositoryType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RepositoryException("Valoare necunoscută pentru repository.type: '" + value
                    + "'. Valori permise: MEMORY, FILE, DATABASE.", e);
        }
    }

    private String readProperty(String key) {
        String value = config.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new RepositoryException("Lipsește proprietatea '" + key + "' din config.properties.");
        }
        return value.trim();
    }
}
