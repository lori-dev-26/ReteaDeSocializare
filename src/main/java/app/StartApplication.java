package app;

import controller.MessageAlert;
import controller.UtilizatoriController;
import domain.CererePrietenie;
import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.Repository;
import repository.RepositoryException;
import repository.factory.RepositoryFactory;
import service.CererePrietenieService;
import service.Service;
import validation.CererePrietenieValidator;
import validation.PrietenieValidator;
import validation.UtilizatorValidator;
import validation.ValidationException;
import validation.Validator;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class StartApplication extends Application {
    private static final int LUNGIME_MAXIMA = 50;

    public StartApplication() {
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        Service service;
        CererePrietenieService cerereService;
        int pageSize;
        try {
            Properties config = loadConfiguration("config.properties");
            RepositoryFactory factory = new RepositoryFactory(config);

            Repository<Long, Utilizator> utilizatori =
                    factory.createUtilizatorRepository(new UtilizatorValidator().andThen(lungimeNume()));
            Repository<Tuple<Long, Long>, Prietenie> prietenii =
                    factory.createPrietenieRepository(new PrietenieValidator());
            Repository<Long, CererePrietenie> cereri =
                    factory.createCererePrietenieRepository(new CererePrietenieValidator());

            service = new Service(utilizatori, prietenii);
            cerereService = new CererePrietenieService(utilizatori, prietenii, cereri);
            pageSize = Integer.parseInt(config.getProperty("page.size", "5").trim());
        } catch (RepositoryException | ValidationException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(null, "Aplicatia nu a pornit: " + e.getMessage());
            Platform.exit();
            return;
        }

        FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("/views/utilizatori-view.fxml"));
        stage.setScene(new Scene(loader.load()));
        UtilizatoriController controller = loader.getController();
        try {

            controller.setServices(service, cerereService, pageSize);
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(null, "Aplicatia nu a pornit: " + e.getMessage());
            Platform.exit();
            return;
        }
        stage.setTitle("Retea de socializare");
        stage.show();
    }

    private static Validator<Utilizator> lungimeNume() {
        return u -> {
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

        try (InputStream in = StartApplication.class.getClassLoader().getResourceAsStream(resource)) {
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