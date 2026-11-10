package domain;

import java.util.Objects;

/**
 * @param <ID> tipul de identificator
 */

public class Entity<ID> {
    private ID id;

    /**
     * @param id identificatorul entitatii
     */
    public Entity(ID id) {
        this.id = id;
    }

    /**
     * @return id u entitatii
     */
    public ID getId() {
        return id;
    }

    /**
     * @param id seteaza noul id al entitatii
     */
    public void setId(ID id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Entity<?> that = (Entity<?>) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
