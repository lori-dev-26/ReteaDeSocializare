package repository.factory;

import domain.CererePrietenie;
import domain.Entity;
import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import repository.FileRepository;
import repository.FormateFisier;
import repository.InMemoryRepository;
import repository.Repository;
import repository.RepositoryException;
import repository.db.CererePrietenieDbRepository;
import repository.db.PrietenieDbRepository;
import repository.db.UtilizatorDbRepository;
import util.Colectii;
import validation.Validator;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Function;

public class RepositoryFactory {
    private final Properties config;

    // switch inlocuit cu Map<RepositoryType, Function>

    private final Map<RepositoryType, Function<Validator<Utilizator>, Repository<Long, Utilizator>>>
            creatoriUtilizatori;
    private final Map<RepositoryType, Function<Validator<Prietenie>, Repository<Tuple<Long, Long>, Prietenie>>>
            creatoriPrietenii;

    public RepositoryFactory(Properties config) {
        this.config = config;

        this.creatoriUtilizatori = Map.of(
                RepositoryType.MEMORY, validator -> new InMemoryRepository<>(validator,
                        RepositoryFactory::urmatorulIdUtilizator),
                RepositoryType.FILE, validator -> new FileRepository<>(validator, readProperty("file.utilizatori"),
                        FormateFisier::utilizatorDinLinie, FormateFisier::utilizatorCaLinie,
                        RepositoryFactory::urmatorulIdUtilizator),
                RepositoryType.DATABASE, validator -> new UtilizatorDbRepository(validator,
                        readProperty("db.url"), readProperty("db.user"), readProperty("db.password")));
        this.creatoriPrietenii = Map.of(
                RepositoryType.MEMORY, InMemoryRepository::new,
                RepositoryType.FILE, validator -> new FileRepository<>(validator, readProperty("file.prietenii"),
                        FormateFisier::prietenieDinLinie, FormateFisier::prietenieCaLinie),
                RepositoryType.DATABASE, validator -> new PrietenieDbRepository(validator,
                        readProperty("db.url"), readProperty("db.user"), readProperty("db.password")));
    }

    private static Long urmatorulIdUtilizator(Collection<Utilizator> existenti) {
        return Colectii.stream(existenti).mapToLong(Entity::getId).max().orElse(0) + 1;
    }

    public Repository<Long, Utilizator> createUtilizatorRepository(Validator<Utilizator> validator) {
        return creeaza(creatoriUtilizatori, validator);
    }

    public Repository<Tuple<Long, Long>, Prietenie> createPrietenieRepository(Validator<Prietenie> validator) {
        return creeaza(creatoriPrietenii, validator);
    }

    /**
     * Creates the friend request repository. Friend requests are saved only in the database,
     * so {@code repository.type} must be DATABASE.
     *
     * @param validator the validator for friend requests
     * @return the repository for friend requests
     * @throws RepositoryException if repository.type is not DATABASE or a needed property is missing
     */
    // Lab 7: cererile de prietenie se salveaza doar in baza de date
    public Repository<Long, CererePrietenie> createCererePrietenieRepository(Validator<CererePrietenie> validator) {
        if (readType() != RepositoryType.DATABASE) {
            throw new RepositoryException("Cererile de prietenie merg doar cu repository.type=DATABASE.");
        }
        return new CererePrietenieDbRepository(validator,
                readProperty("db.url"), readProperty("db.user"), readProperty("db.password"));
    }

    private <ID, E extends domain.Entity<ID>> Repository<ID, E> creeaza(
            Map<RepositoryType, Function<Validator<E>, Repository<ID, E>>> creatori, Validator<E> validator) {
        RepositoryType type = readType();
        return Optional.ofNullable(creatori.get(type))
                .orElseThrow(() -> new RepositoryException("Tip de persistenta necunoscut: " + type))
                .apply(validator);
    }

    private RepositoryType readType() {
        String value = readProperty("repository.type");
        try {
            return RepositoryType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RepositoryException("Valoare necunoscuta pentru repository.type: '" + value
                    + "'. Valori permise: MEMORY, FILE, DATABASE.", e);
        }
    }

    private String readProperty(String key) {
        String value = config.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new RepositoryException("Lipseste proprietatea '" + key + "' din config.properties.");
        }
        return value.trim();
    }
}