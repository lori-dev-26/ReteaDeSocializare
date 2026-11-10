package repository;

import domain.Entity;
import util.Colectii;

import java.util.List;
import java.util.function.Predicate;

public interface Repository<ID, E extends Entity<ID>> {
    E findOne(ID id);

    Iterable<E> findAll();

    default List<E> findAll(Predicate<E> filter) {
        if (filter == null) {
            throw new IllegalArgumentException("filter must be not null");
        }
        return Colectii.stream(findAll()).filter(filter).toList();
    }

    E save(E entity);

    E delete(ID id);

    E update(E entity);
}
