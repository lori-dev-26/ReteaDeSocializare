package repository;

import domain.Entity;
import validation.Validator;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID, E> {
    private final Validator<E> validator;
    private final Map<ID, E> entities = new LinkedHashMap<ID, E>();
    private final Function<Collection<E>, ID> idGenerator;

    public InMemoryRepository(Validator<E> validator) {
        this(validator, null);
    }

    public InMemoryRepository(Validator<E> validator, Function<Collection<E>, ID> idGenerator) {
        this.validator = validator;
        this.idGenerator = idGenerator;
    }

    @Override
    public E findOne(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("id must be not null");
        }
        return entities.get(id);
    }

    @Override
    public Iterable<E> findAll() {
        return entities.values();
    }

    @Override
    public E save(E entity) {
        if (entity == null) {
            throw new IllegalArgumentException("entity must be not null");
        }
        validator.validate(entity);
        if (entity.getId() == null) {
            if (idGenerator == null) {
                throw new IllegalArgumentException("id must be not null");
            }
            entity.setId(idGenerator.apply(entities.values()));
        }
        if (entities.containsKey(entity.getId())) {
            return entity;
        }
        entities.put(entity.getId(), entity);
        return null;
    }

    @Override
    public E delete(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("id must be not null");
        }
        return entities.remove(id);
    }

    @Override
    public E update(E entity) {
        if (entity == null) {
            throw new IllegalArgumentException("entity must be not null");
        }
        if (entity.getId() == null) {
            throw new IllegalArgumentException("id must be not null");
        }
        validator.validate(entity);
        if (entities.containsKey(entity.getId())) {
            entities.put(entity.getId(), entity);
            return null;
        }
        return entity;
    }
}
