package repository;

import domain.Entity;
import util.Colectii;
import validation.ValidationException;
import validation.Validator;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class FileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {
    private final String fileName;
    private final Function<String, E> parser;
    private final Function<E, String> formatter;

    public FileRepository(Validator<E> validator, String fileName,
                          Function<String, E> parser, Function<E, String> formatter) {
        this(validator, fileName, parser, formatter, null);
    }

    public FileRepository(Validator<E> validator, String fileName,
                          Function<String, E> parser, Function<E, String> formatter,
                          Function<Collection<E>, ID> idGenerator) {
        super(validator, idGenerator);
        this.fileName = fileName;
        this.parser = parser;
        this.formatter = formatter;
        loadData();
    }

    private void loadData() {
        Path path = Path.of(fileName);
        if (!Files.exists(path)) {
            return;
        }
        List<String> linii;

        try (Stream<String> stream = Files.lines(path, StandardCharsets.UTF_8)) {
            linii = stream.toList();
        } catch (IOException | UncheckedIOException e) {
            throw new RepositoryException("Fisierul " + fileName + " nu poate fi citit.", e);
        }

        IntStream.range(0, linii.size())
                .filter(i -> !linii.get(i).trim().isEmpty())
                .forEach(i -> loadLine(linii.get(i), i + 1));
    }

    private void loadLine(String line, int lineNumber) {
        try {
            E entity = parser.apply(line);
            if (super.save(entity) != null) {
                throw new RepositoryException(location(lineNumber) + ": id duplicat.");
            }
        } catch (IllegalArgumentException | DateTimeParseException | ValidationException e) {
            throw new RepositoryException(location(lineNumber) + ": " + e.getMessage().replace("\n", " "), e);
        }
    }

    private String location(int lineNumber) {
        return "Linie incorecta in " + fileName + ", linia " + lineNumber;
    }


    // schimbat din for
    private void writeData() {
        Path path = Path.of(fileName);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            List<String> linii = liniiDeScris();
            Files.write(path, linii, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RepositoryException("Fisierul " + fileName + " nu poate fi scris.", e);
        }
    }

    private List<String> liniiDeScris() {
        return Colectii.stream(findAll()).map(formatter).toList();
    }

    // formatter-ul arunca exceptie daca valoarea nu se poate scrie in fisier (ex: ';')
    private void checkFormat(E entity) {
        if (entity != null) {
            formatter.apply(entity);
        }
    }

    @Override
    public E save(E entity) {
        checkFormat(entity);
        E result = super.save(entity);
        if (result == null) {
            writeData();
        }
        return result;
    }

    @Override
    public E delete(ID id) {
        E result = super.delete(id);
        if (result != null) {
            writeData();
        }
        return result;
    }

    @Override
    public E update(E entity) {
        checkFormat(entity);
        E result = super.update(entity);
        if (result == null) {
            writeData();
        }
        return result;
    }
}