package controller;

import domain.CererePrietenie;
import domain.StatusCerere;
import domain.Utilizator;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;
import repository.RepositoryException;
import service.CererePrietenieService;
import service.Service;
import service.ServiceException;
import util.events.EntityChangeEvent;
import util.observer.Observer;
import util.paging.Page;
import validation.ValidationException;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

public class UtilizatoriController implements Observer<EntityChangeEvent> {
    private static final DateTimeFormatter FORMAT_DATA = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML
    private TableView<Utilizator> tabelUtilizatori;
    @FXML
    private TableColumn<Utilizator, Long> colId;
    @FXML
    private TableColumn<Utilizator, String> colPrenume;
    @FXML
    private TableColumn<Utilizator, String> colNume;
    @FXML
    private Button btnModifica;
    @FXML
    private Button btnSterge;
    @FXML
    private Button btnAnterior;
    @FXML
    private Button btnUrmator;
    @FXML
    private Label lblPagina;

    @FXML
    private Label lblUtilizatorCurent;
    @FXML
    private TableView<Utilizator> tabelPrieteni;
    @FXML
    private TableColumn<Utilizator, Long> colPrietenId;
    @FXML
    private TableColumn<Utilizator, String> colPrietenPrenume;
    @FXML
    private TableColumn<Utilizator, String> colPrietenNume;
    @FXML
    private Button btnPrieteniAnterior;
    @FXML
    private Button btnPrieteniUrmator;
    @FXML
    private Label lblPaginaPrieteni;
    @FXML
    private TableView<CererePrietenie> tabelCereri;
    @FXML
    private TableColumn<CererePrietenie, String> colCerereDeLa;
    @FXML
    private TableColumn<CererePrietenie, String> colCerereData;
    @FXML
    private TableColumn<CererePrietenie, String> colCerereStatus;
    @FXML
    private Button btnAccepta;
    @FXML
    private Button btnRespinge;
    @FXML
    private ComboBox<Utilizator> comboDestinatar;
    @FXML
    private Button btnTrimite;

    private final ObservableList<Utilizator> modelUtilizatori = FXCollections.observableArrayList();
    private final ObservableList<Utilizator> modelPrieteni = FXCollections.observableArrayList();
    private final ObservableList<CererePrietenie> modelCereri = FXCollections.observableArrayList();
    private final ObservableList<Utilizator> modelDestinatari = FXCollections.observableArrayList();

    private final ObjectProperty<Utilizator> utilizatorCurent = new SimpleObjectProperty<>();
    private final Map<Long, String> numeExpeditori = new HashMap<>();

    private Service service;
    private CererePrietenieService cerereService;
    private int pageSize;
    private int paginaUtilizatori;
    private int paginaPrieteni;
    private boolean reselectare;


    public UtilizatoriController() {
    }

    public void setServices(Service service, CererePrietenieService cerereService, int pageSize) {
        this.service = service;
        this.cerereService = cerereService;
        this.pageSize = pageSize;
        service.addObserver(this);
        cerereService.addObserver(this);
        incarcaTot();
    }

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colPrenume.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getPrenume()));
        colNume.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNume()));
        colPrietenId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colPrietenPrenume.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getPrenume()));
        colPrietenNume.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNume()));
        colCerereDeLa.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                numeExpeditori.getOrDefault(c.getValue().getFrom(), "#" + c.getValue().getFrom())));
        colCerereData.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDate().format(FORMAT_DATA)));
        colCerereStatus.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStatus().name()));

        tabelUtilizatori.setItems(modelUtilizatori);
        tabelPrieteni.setItems(modelPrieteni);
        tabelCereri.setItems(modelCereri);
        comboDestinatar.setItems(modelDestinatari);
        comboDestinatar.setConverter(new StringConverter<>() {
            @Override
            public String toString(Utilizator u) {
                return u == null ? "" : descriere(u);
            }

            @Override
            public Utilizator fromString(String text) {
                return null;
            }
        });

        var faraSelectie = tabelUtilizatori.getSelectionModel().selectedItemProperty().isNull();
        btnModifica.disableProperty().bind(faraSelectie);
        btnSterge.disableProperty().bind(faraSelectie);
        btnTrimite.disableProperty().bind(utilizatorCurent.isNull().or(comboDestinatar.valueProperty().isNull()));
        var cerereSelectata = tabelCereri.getSelectionModel().selectedItemProperty();
        var nuSePoateRaspunde = Bindings.createBooleanBinding(
                () -> cerereSelectata.get() == null || cerereSelectata.get().getStatus() != StatusCerere.PENDING,
                cerereSelectata);
        btnAccepta.disableProperty().bind(nuSePoateRaspunde);
        btnRespinge.disableProperty().bind(nuSePoateRaspunde);
        lblUtilizatorCurent.textProperty().bind(Bindings.createStringBinding(
                () -> utilizatorCurent.get() == null
                        ? "Selecteaza un utilizator"
                        : "Utilizator curent: " + descriere(utilizatorCurent.get()),
                utilizatorCurent));

        tabelUtilizatori.getSelectionModel().selectedItemProperty().addListener((obs, vechi, nou) -> {
            if (nou != null && !reselectare) {
                utilizatorCurent.set(nou);
                paginaPrieteni = 0;
                executa(this::incarcaZonaUtilizatorCurent);
            }
        });
    }

    @Override
    public void update(EntityChangeEvent event) {
        incarcaTot();
    }

    private void incarcaTot() {
        Utilizator curent = utilizatorCurent.get();
        if (curent != null) {
            utilizatorCurent.set(service.cautaUtilizator(curent.getId()).orElse(null));
        }
        incarcaUtilizatori();
        incarcaZonaUtilizatorCurent();
    }

    private void incarcaUtilizatori() {
        reselectare = true;
        try {
            tabelUtilizatori.getSelectionModel().clearSelection();
            paginaUtilizatori = incarcaPagina(paginaUtilizatori,
                    pagina -> service.getUtilizatoriPePagina(pagina, pageSize),
                    modelUtilizatori, tabelUtilizatori, lblPagina, btnAnterior, btnUrmator);
            reselecteazaUtilizatorCurent();
        } finally {
            reselectare = false;
        }
    }

    private void incarcaZonaUtilizatorCurent() {
        incarcaPrieteni();
        incarcaCereri();
        incarcaDestinatari();
    }

    private void incarcaPrieteni() {
        Utilizator curent = utilizatorCurent.get();
        if (curent == null) {
            modelPrieteni.clear();
            lblPaginaPrieteni.setText("Pagina 1 din 1");
            btnPrieteniAnterior.setDisable(true);
            btnPrieteniUrmator.setDisable(true);
            return;
        }
        paginaPrieteni = incarcaPagina(paginaPrieteni,
                pagina -> service.getPrieteniPePagina(curent.getId(), pagina, pageSize),
                modelPrieteni, tabelPrieteni, lblPaginaPrieteni, btnPrieteniAnterior, btnPrieteniUrmator);
    }

    private void incarcaCereri() {
        Utilizator curent = utilizatorCurent.get();
        numeExpeditori.clear();
        if (curent == null) {
            modelCereri.clear();
            return;
        }
        List<CererePrietenie> cereri = cerereService.getCereriPrimite(curent.getId());
        cereri.forEach(c -> numeExpeditori.computeIfAbsent(c.getFrom(),
                id -> service.cautaUtilizator(id).map(this::descriere).orElse("#" + id)));
        modelCereri.setAll(cereri);
        tabelCereri.refresh();
    }

    private void incarcaDestinatari() {
        Utilizator curent = utilizatorCurent.get();
        Utilizator ales = comboDestinatar.getValue();
        if (curent == null) {
            modelDestinatari.clear();
            comboDestinatar.setValue(null);
            return;
        }
        modelDestinatari.setAll(service.getUtilizatori().stream()
                .filter(u -> !u.getId().equals(curent.getId()))
                .toList());
        comboDestinatar.setValue(ales == null ? null : modelDestinatari.stream()
                .filter(u -> u.getId().equals(ales.getId())).findFirst().orElse(null));
    }

    private int incarcaPagina(int pagina, IntFunction<Page<Utilizator>> incarca, ObservableList<Utilizator> model,
                              TableView<Utilizator> tabel, Label eticheta, Button anterior, Button urmator) {
        Page<Utilizator> rezultat = incarca.apply(pagina);
        long totalPagini = Math.max(1, rezultat.totalPages(pageSize));
        if (pagina >= totalPagini) {
            pagina = (int) totalPagini - 1;
            rezultat = incarca.apply(pagina);
        }
        model.setAll(rezultat.elementsOnPage());
        tabel.refresh();
        eticheta.setText("Pagina " + (pagina + 1) + " din " + totalPagini);
        anterior.setDisable(pagina == 0);
        urmator.setDisable(pagina + 1 >= totalPagini);
        return pagina;
    }

    private void reselecteazaUtilizatorCurent() {
        Utilizator curent = utilizatorCurent.get();
        if (curent == null) {
            return;
        }
        modelUtilizatori.stream()
                .filter(u -> u.getId().equals(curent.getId()))
                .findFirst()
                .ifPresent(u -> tabelUtilizatori.getSelectionModel().select(u));
    }

    @FXML
    private void onAdauga() {
        deschideFereastraEditare(null);
    }

    @FXML
    private void onModifica() {
        deschideFereastraEditare(tabelUtilizatori.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void onSterge() {
        Utilizator selectat = tabelUtilizatori.getSelectionModel().getSelectedItem();
        boolean confirmat = MessageAlert.confirm(fereastra(), "Stergi utilizatorul " + descriere(selectat) + "?",
                "Se sterg si prieteniile si cererile de prietenie ale lui.");
        if (confirmat) {
            executa(() -> service.stergeUtilizator(selectat.getId()));
        }
    }

    @FXML
    private void onAnterior() {
        paginaUtilizatori--;
        executa(this::incarcaUtilizatori);
    }

    @FXML
    private void onUrmator() {
        paginaUtilizatori++;
        executa(this::incarcaUtilizatori);
    }

    @FXML
    private void onPrieteniAnterior() {
        paginaPrieteni--;
        executa(this::incarcaPrieteni);
    }

    @FXML
    private void onPrieteniUrmator() {
        paginaPrieteni++;
        executa(this::incarcaPrieteni);
    }

    @FXML
    private void onTrimiteCerere() {
        Utilizator expeditor = utilizatorCurent.get();
        Utilizator destinatar = comboDestinatar.getValue();
        executa(() -> {
            cerereService.trimiteCerere(expeditor.getId(), destinatar.getId());
            comboDestinatar.setValue(null);
            MessageAlert.showMessage(fereastra(), Alert.AlertType.INFORMATION, "Cerere trimisa",
                    descriere(expeditor) + " i-a trimis o cerere de prietenie lui " + descriere(destinatar)
                            + ".\nSelecteaza-l pe " + destinatar.getPrenume() + " pentru a raspunde la ea.");
        });
    }

    @FXML
    private void onAccepta() {
        raspunde(true);
    }

    @FXML
    private void onRespinge() {
        raspunde(false);
    }

    // service-ul verifica daca utilizatorul curent este destinatarul
    private void raspunde(boolean accepta) {
        CererePrietenie cerere = tabelCereri.getSelectionModel().getSelectedItem();
        executa(() -> cerereService.raspundeCerere(cerere.getId(), utilizatorCurent.get().getId(), accepta));
    }

    private void deschideFereastraEditare(Utilizator utilizator) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/edit-utilizator-view.fxml"));
        Stage dialog = new Stage();
        try {
            dialog.setScene(new Scene(loader.load()));
        } catch (IOException e) {
            MessageAlert.showErrorMessage(fereastra(), "Fereastra de editare nu poate fi deschisa: " + e.getMessage());
            return;
        }
        dialog.setTitle(utilizator == null ? "Adauga utilizator" : "Modifica utilizator");
        dialog.initOwner(fereastra());
        dialog.initModality(Modality.WINDOW_MODAL);
        EditUtilizatorController controller = loader.getController();
        controller.setService(service, dialog, utilizator);
        dialog.showAndWait();
    }

    private void executa(Runnable actiune) {
        try {
            actiune.run();
        } catch (ValidationException | ServiceException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(fereastra(), e.getMessage());
        }
    }

    private Window fereastra() {
        return tabelUtilizatori.getScene() == null ? null : tabelUtilizatori.getScene().getWindow();
    }

    private String descriere(Utilizator u) {
        return u.getPrenume() + " " + u.getNume() + " [" + u.getId() + "]";
    }
}
