package repository;

import domain.Entity;
import validation.ValidationException;
import validation.Validator;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {

    private static final String SEPARATOR = ";";

    private final String fileName;

    protected AbstractFileRepository(Validator<E> validator, String fileName) {
        super(validator);
        this.fileName = fileName;
        loadData();
    }

    protected abstract E extractEntity(List<String> attributes);

    protected abstract String createEntityAsString(E entity);

    private void loadData() {
        File file = new File(fileName);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.trim().isEmpty()) {
                    loadLine(line, lineNumber);
                }
            }
        } catch (IOException e) {
            throw new RepositoryException("Fișierul " + fileName + " nu poate fi citit.", e);
        }
    }

    private void loadLine(String line, int lineNumber) {
        try {
            List<String> attributes = Arrays.asList(line.split(SEPARATOR, -1));
            E entity = extractEntity(attributes);

            if (super.save(entity) != null) {
                throw new RepositoryException(location(lineNumber) + ": id duplicat.");
            }
        } catch (IllegalArgumentException | DateTimeParseException | ValidationException e) {
            throw new RepositoryException(location(lineNumber) + ": " + e.getMessage().replace("\n", " "), e);
        }
    }

    private String location(int lineNumber) {
        return "Linie incorectă în " + fileName + ", linia " + lineNumber;
    }

    private void writeData() {
        File file = new File(fileName);
        try {
            if (file.getParentFile() != null) {
                Files.createDirectories(file.getParentFile().toPath());
            }
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
                for (E entity : findAll()) {
                    writer.write(createEntityAsString(entity));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RepositoryException("Fișierul " + fileName + " nu poate fi scris.", e);
        }
    }

    @Override
    public E save(E entity) {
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
        E result = super.update(entity);
        if (result == null) {
            writeData();
        }
        return result;
    }
}
