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

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Main {

    private Main() {
    }

    /**
     * @param args ce primim in lina de comanda
     */
    public static void main(String[] args) {
        try {
            Properties config = loadConfiguration("config.properties");
            RepositoryFactory factory = new RepositoryFactory(config);

            Repository<Long, Utilizator> utilizatori =
                    factory.createUtilizatorRepository(new UtilizatorValidator());
            Repository<Tuple<Long, Long>, Prietenie> prietenii =
                    factory.createPrietenieRepository(new PrietenieValidator());

            System.out.println("Persistenta utilizatori: " + utilizatori.getClass().getSimpleName());
            System.out.println("Persistenta prietenii:   " + prietenii.getClass().getSimpleName());

            new ConsoleUI(new Service(utilizatori, prietenii)).run();

        } catch (RepositoryException e) {
            System.out.println("Aplicatia nu a putut porni: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("  Cauza: " + e.getCause());
            }
        }
    }

    /**
     * @param resource
     * @return propietatiile incarcate
     * @throws RepositoryException
     */
    static Properties loadConfiguration(String resource) {
        Properties properties = new Properties();

        try (InputStream in = Main.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new RepositoryException("Nu am gasit resursa '" + resource + "' in classpath.");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new RepositoryException("Nu pot citi resursa '" + resource + "'.", e);
        }

        return properties;
    }
}