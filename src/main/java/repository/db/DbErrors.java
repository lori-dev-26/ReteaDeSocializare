package repository.db;

import repository.RepositoryException;

import java.sql.SQLException;

final class DbErrors {
    private DbErrors() {
    }

    static RepositoryException translate(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        String message;
        if (state.startsWith("08")) {
            message = "Nu ma pot conecta la baza de date. Verifica daca serverul PostgreSQL este pornit.";
        } else if (state.startsWith("28")) {
            message = "Utilizator sau parola gresita pentru baza de date.";
        } else if (state.equals("3D000")) {
            message = "Baza de date din db.url nu exista.";
        } else if (state.equals("42P01")) {
            message = "Tabelele nu exista. Ruleaza schema.sql.";
        } else if (state.equals("23503")) {
            message = "Utilizatorul referit nu exista.";
        } else if (state.equals("23505")) {
            message = "Inregistrarea exista deja.";
        } else if (state.equals("23514")) {
            message = "Datele incalca o regula a bazei de date (id1 trebuie sa fie mai mic decat id2).";
        } else {
            message = "Eroare la accesarea bazei de date.";
        }
        return new RepositoryException(message, e);
    }
}