package repository;

import domain.Entity;
import validation.ValidationException;

/**
 * @param <ID>
 * @param <E>
 */
public interface Repository<ID, E extends Entity<ID>> {

    /**
     * @param id
     * @return
     * @throws IllegalArgumentException
     */
    E findOne(ID id);

    Iterable<E> findAll();

    E save(E entity);

    E delete(ID id);

    E update(E entity);
}
