package repository.db;

import domain.Prietenie;
import domain.Tuple;
import repository.Repository;
import validation.Validator;

public class PrietenieDbRepository implements Repository<Tuple<Long, Long>, Prietenie> {
    private final Validator<Prietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    public PrietenieDbRepository(Validator<Prietenie> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public Prietenie findOne(Tuple<Long, Long> id) {
        throw new UnsupportedOperationException("PrietenieDbRepository.findOne nu este implementat inca");
    }

    @Override
    public Iterable<Prietenie> findAll() {
        throw new UnsupportedOperationException("PrietenieDbRepository.findAll nu este implementat inca");
    }

    @Override
    public Prietenie save(Prietenie entity) {
        throw new UnsupportedOperationException("PrietenieDbRepository.save nu este implementat inca");
    }

    @Override
    public Prietenie delete(Tuple<Long, Long> id) {
        throw new UnsupportedOperationException("PrietenieDbRepository.delete nu este implementat inca");
    }

    @Override
    public Prietenie update(Prietenie entity) {
        throw new UnsupportedOperationException("PrietenieDbRepository.update nu este implementat inca");
    }
}
