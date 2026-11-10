package repository.db;

import domain.Utilizator;
import repository.Repository;
import validation.Validator;

public class UtilizatorDbRepository implements Repository<Long, Utilizator> {
    private final Validator<Utilizator> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * @param validator
     * @param url
     * @param user
     * @param password
     */
    public UtilizatorDbRepository(Validator<Utilizator> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public Utilizator findOne(Long id) {
        throw new UnsupportedOperationException("UtilizatorDbRepository.findOne nu este implementat inca");
    }

    @Override
    public Iterable<Utilizator> findAll() {
        throw new UnsupportedOperationException("UtilizatorDbRepository.findAll nu este implementat inca");
    }

    @Override
    public Utilizator save(Utilizator entity) {
        throw new UnsupportedOperationException("UtilizatorDbRepository.save nu este implementat inca");
    }

    @Override
    public Utilizator delete(Long id) {
        throw new UnsupportedOperationException("UtilizatorDbRepository.delete nu este implementat inca");
    }

    @Override
    public Utilizator update(Utilizator entity) {
        throw new UnsupportedOperationException("UtilizatorDbRepository.update nu este implementat inca");
    }
}
