import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import repository.Repository;
import repository.RepositoryException;
import repository.factory.RepositoryFactory;
import service.Service;
import ui.ConsoleUI;
import validation.PrietenieValidator;
import validation.UtilizatorValidator;
import validation.ValidationException;
import validation.Validator;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Main {
    private static final int LUNGIME_MAXIMA = 50;

    private Main() {
    }

    public static void main(String[] args) {
        try {
            Properties config = loadConfiguration("config.properties");
            RepositoryFactory factory = new RepositoryFactory(config);

            Validator<Utilizator> lungimeNume = u -> {
                if (u.getPrenume() == null || u.getPrenume().trim().isEmpty() ||
                        u.getNume() == null || u.getNume().trim().isEmpty()) {
                    throw new ValidationException("Numele si prenumele nu pot fi goale.");
                }
                if (u.getPrenume().length() > LUNGIME_MAXIMA || u.getNume().length() > LUNGIME_MAXIMA) {
                    throw new ValidationException("Prenumele si numele pot avea cel mult "
                            + LUNGIME_MAXIMA + " caractere.");
                }
                if (areCifre(u.getPrenume()) || areCifre(u.getNume())) {
                    throw new ValidationException("Numele si prenumele nu pot contine cifre.");
                }
            };


            Repository<Long, Utilizator> utilizatori =
                    factory.createUtilizatorRepository(new UtilizatorValidator().andThen(lungimeNume));
            Repository<Tuple<Long, Long>, Prietenie> prietenii =
                    factory.createPrietenieRepository(new PrietenieValidator());

            System.out.println("Persistenta utilizatori: " + utilizatori.getClass().getSimpleName());
            System.out.println("Persistenta prietenii:   " + prietenii.getClass().getSimpleName());

            int pageSize = Integer.parseInt(config.getProperty("page.size", "5").trim());
            new ConsoleUI(new Service(utilizatori, prietenii), pageSize).run();
        } catch (RepositoryException | ValidationException e) {
            System.out.println("Aplicatia nu a putut porni: " + e.getMessage());
        }
    }

    private static boolean areCifre(String text) {
        for (char c : text.toCharArray()) {
            if (Character.isDigit(c)) {
                return true;
            }
        }
        return false;
    }

    static Properties loadConfiguration(String resource) {
        Properties properties = new Properties();

        try (InputStream in = Main.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new RepositoryException("Nu am gasit resursa '" + resource + "' in path.");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new RepositoryException("Nu pot citi resursa '" + resource + "'.", e);
        }

        return properties;
    }
}