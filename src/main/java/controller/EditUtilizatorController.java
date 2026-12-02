package controller;

import domain.Utilizator;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import repository.RepositoryException;
import service.Service;
import service.ServiceException;
import validation.ValidationException;

public class EditUtilizatorController {
    @FXML
    private TextField txtPrenume;
    @FXML
    private TextField txtNume;

    private Service service;
    private Stage stage;
    private Utilizator utilizator;

    public EditUtilizatorController() {
    }

    public void setService(Service service, Stage stage, Utilizator utilizator) {
        this.service = service;
        this.stage = stage;
        this.utilizator = utilizator;
        if (utilizator != null) {
            txtPrenume.setText(utilizator.getPrenume());
            txtNume.setText(utilizator.getNume());
        }
    }

    @FXML
    private void onSalveaza() {
        try {
            if (utilizator == null) {
                service.adaugaUtilizator(txtPrenume.getText(), txtNume.getText());
            } else {
                service.modificaUtilizator(utilizator.getId(), txtPrenume.getText(), txtNume.getText());
            }
            stage.close();
        } catch (ValidationException | ServiceException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }

    @FXML
    private void onAnuleaza() {
        stage.close();
    }
}