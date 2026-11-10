package validation;

public interface Validator<T> {

    /**
     * Verifica ca entitiatea sa respecte regulile impuse.
     * @param entity
     * @throws ValidationException
     */
    void validate(T entity);
}
