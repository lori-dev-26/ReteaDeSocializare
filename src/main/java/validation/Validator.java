package validation;

@FunctionalInterface
public interface Validator<T> {
    void validate(T entity);

    default Validator<T> andThen(Validator<T> other) {
        if (other == null) {
            throw new IllegalArgumentException("other validator must be not null");
        }
        return entity -> {
            validate(entity);
            other.validate(entity);
        };
    }
}
