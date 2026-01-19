package io.github.leopernier.gestiondossiers.ui;

import java.util.List;
import java.util.Optional;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import io.github.leopernier.gestiondossiers.controller.RecordController;
import io.github.leopernier.gestiondossiers.db.RecordDAO;

import io.github.leopernier.gestiondossiers.model.MedicalHistory;
import io.github.leopernier.gestiondossiers.model.MedicalRecord;
import io.github.leopernier.gestiondossiers.model.MedicalVisit;

/**
 * Contrôleur principal du tableau de bord JavaFX pour la gestion des dossiers médicaux.
 * Coordonne l'UI, les opérations d'édition, l'historique et la synchronisation avec le contrôleur métier.
 */
public class DashboardController {
    @FXML private Button showMedicalHistoryBtn, showMedicalVisitBtn;
    @FXML private VBox   medicalHistorySection, medicalVisitSection;

    @FXML private HBox recordButtonsBox;
    @FXML private HBox medicalHistoryButtonsBox;
    @FXML private HBox medicalVisitButtonsBox;

    @FXML private TableView<MedicalHistory> medicalHistoryTable;
    @FXML private TableColumn<MedicalHistory, String>
        medicalHistoryDiagnosticCol, medicalTreatmentCol, medicalHistoryDoctorCol, medicalHistoryStartCol, medicalHistoryEndCol;

    @FXML private TableView<MedicalVisit> medicalVisitTable;
    @FXML private TableColumn<MedicalVisit, String>
        medicalVisitEstablishmentCol, medicalVisitDoctorCol, medicalVisitDate, medicalVisitDiagnosticCol, medicalVisitTreatmentCol, medicalVisitSummaryCol, medicalVisitNotesCol;

    @FXML private Button showHistoryBtn;
    @FXML private VBox   historySection;
    @FXML private TableView<MedicalRecord> historyTable;
    @FXML private TableColumn<MedicalRecord,String>
        historyNameCol, historyFirstNameCol, historyNAMCol, historyArchiveDateCol;

    @FXML private SplitPane historySplit;

    @FXML private TextField searchField;
    @FXML private TableView<MedicalRecord> patientListTable;
    @FXML private TableColumn<MedicalRecord, String> listNameCol, listFirstNameCol, listNAMCol;

    @FXML private TableView<MedicalRecord> patientTable;
    @FXML private TableColumn<MedicalRecord, String>
        nameCol, firstNameCol, dateOfBirthCol, genderCol, knownParentsCol, cityOfBirthCol, addressCol, telephoneCol, emailCol, NAMCol;

    @FXML private TableView<FieldValue> recordTable;
    @FXML private TableColumn<FieldValue, String> fieldCol, valueCol;

    @FXML private Button toggleEditBtn, cancelBtn;
    @FXML private Label  modeLabel, statusLabel;

    private boolean                       editMode       = false;
    private MedicalRecord                 selectedRecord = null;
    private RecordController              controller;
    private ObservableList<MedicalRecord> obsRecord;
    private FilteredList<MedicalRecord>   recordFilter;

    //-----------------------------
    // Initialisation & Configuration
    //-----------------------------

    /**
     * Initialise le contrôleur et configure les liaisons, colonnes, filtres et comportements d'UI.
     * Crée également le RecordController avec son DAO.
     */
    @FXML
    public void initialize() {
        controller = new RecordController(new RecordDAO());

        exitEditMode();
        setupDoubleClickEdit(recordTable);
        setupDoubleClickEdit(medicalHistoryTable);
        setupDoubleClickEdit(medicalVisitTable);

        patientTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        for (TableColumn<?,?> col : patientTable.getColumns())
            col.setResizable(true);

        medicalHistoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        for (TableColumn<MedicalHistory,?> c : medicalHistoryTable.getColumns())
            c.setResizable(true);

        medicalVisitTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        for (TableColumn<MedicalVisit,?> c : medicalVisitTable.getColumns())
            c.setResizable(true);

        listNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        listFirstNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFirstName()));
        listNAMCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNAM()));

        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        firstNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFirstName()));
        dateOfBirthCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDateOfBirth()));
        genderCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGender()));
        knownParentsCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKnownParents()));
        cityOfBirthCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCityOfBirth()));
        addressCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAddress()));
        telephoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTelephone()));
        emailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        NAMCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNAM()));

        medicalHistoryDiagnosticCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDiagnostic()));
        medicalTreatmentCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTreatment()));
        medicalHistoryDoctorCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDoctor()));
        medicalHistoryStartCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStartDate()));
        medicalHistoryEndCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEndDate()));

        medicalVisitEstablishmentCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstablishment()));
        medicalVisitDoctorCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDoctor()));
        medicalVisitDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVisitDate()));
        medicalVisitDiagnosticCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDiagnostic()));
        medicalVisitTreatmentCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTreatment()));
        medicalVisitSummaryCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVisitSummary()));
        medicalVisitNotesCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNotes()));

        historyNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        historyFirstNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFirstName()));
        historyNAMCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNAM()));
        historyArchiveDateCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getArchiveDate() != null
                ? d.getValue().getArchiveDate()
                : ""));
        
        fieldCol.setCellValueFactory(data -> data.getValue().champ);
        valueCol.setCellValueFactory(data -> data.getValue().valeur);
        valueCol.setOnEditCommit(evt -> {
            FieldValue cell = evt.getRowValue();
            String nv = evt.getNewValue();
            cell.valeur.set(nv);
            if (selectedRecord != null) {
                switch (cell.getChamp()) {
                    case "Nom":                selectedRecord.setName(nv);         break;
                    case "Prénom":             selectedRecord.setFirstName(nv);    break;
                    case "Date de naissance":  selectedRecord.setDateOfBirth(nv);  break;
                    case "Genre":              selectedRecord.setGender(nv);       break;
                    case "Parents Connu":      selectedRecord.setKnownParents(nv); break;
                    case "Ville de naissance": selectedRecord.setCityOfBirth(nv);  break;
                    case "Adresse":            selectedRecord.setAddress(nv);      break;
                    case "Téléphone":          selectedRecord.setTelephone(nv);    break;
                    case "Courriel":           selectedRecord.setEmail(nv);        break;
                    case "NAM":                selectedRecord.setNAM(nv);          break;
                }
            }
        });

        obsRecord    = FXCollections.observableArrayList(controller.getPatients());
        recordFilter = new FilteredList<>(obsRecord, d -> true);
        patientListTable.setItems(recordFilter);
        patientTable.setItems(recordFilter);

        patientListTable.setItems(recordFilter);
        patientListTable.getSelectionModel()
            .selectedItemProperty()
            .addListener((obs, old, d) -> {
                if (d != null) showRecord(d);
            });
        patientTable.setRowFactory(tv -> {
            TableRow<MedicalRecord> row = new TableRow<>();
            row.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 2 && (!row.isEmpty())) {
                    showRecord(row.getItem());
                    patientListTable.getSelectionModel().select(row.getItem());
                }
            });
            return row;
        });
        historySplit.getItems().remove(historySection);
    }

    //-----------------
    // Recherche & Liste
    //-----------------

    /**
     * Applique le filtre de recherche sur la liste des patients et met à jour le statut.
     * Le filtre s'applique sur le nom, le prénom et le NAM (insensible à la casse).
     */
    @FXML
    private void onSearch() {
        String filtre = searchField.getText().toLowerCase();
        recordFilter.setPredicate(d -> filtre.isBlank()
             || d.getName().toLowerCase().contains(filtre)
             || d.getFirstName().toLowerCase().contains(filtre)
             || d.getNAM().toLowerCase().contains(filtre));
        statusLabel.setText(recordFilter.size() + " patients trouvés.");
    }

    //-----------------------------
    // Affichage dossier sélectionné
    //-----------------------------

    /**
     * Affiche les champs d'un dossier médical dans le tableau de détail ainsi que,
     * si les sections sont visibles, les antécédents et visites du patient.
     *
     * @param record dossier médical à afficher. Ne doit pas être null.
     */
    private void showRecord(MedicalRecord record) {
        selectedRecord = record;

        recordTable.getItems().setAll(
            new FieldValue("Nom",                record.getName()),
            new FieldValue("Prénom",             record.getFirstName()),
            new FieldValue("Date de naissance",  record.getDateOfBirth()),
            new FieldValue("Genre",              record.getGender()),
            new FieldValue("Parents connu",      record.getKnownParents()),
            new FieldValue("Ville de naissance", record.getCityOfBirth()),
            new FieldValue("Adresse",            record.getAddress()),
            new FieldValue("Téléphone",          record.getTelephone()),
            new FieldValue("Courriel",           record.getEmail()),
            new FieldValue("NAM",                record.getNAM())
        );

        if (medicalHistorySection.isVisible())
            medicalHistoryTable.getItems().setAll(record.getMedicalHistory());
        if (medicalVisitSection.isVisible())
            medicalVisitTable.getItems().setAll(record.getMedicalVisit());
    }

    //-----------------
    // Application Info
    //-----------------

    /**
     * Ferme l'application immédiatement avec System.exit(0).
     * Utiliser avec prudence car cela ne demande pas de confirmation.
     */
    @FXML
    private void onQuit() {
        System.exit(0);
    }

    /**
     * Affiche la boîte de dialogue "À propos" de l'application avec le nom.
     */
    @FXML
    private void onAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("À propos");
        alert.setHeaderText("Gestion de Dossiers Médicaux");
        alert.setContentText("Application par Léo Pernier");
        alert.showAndWait();
    }

    //----------------------
    // Ouverture des sections
    //----------------------

    /**
     * Affiche ou masque la section des antécédents médicaux.
     * Met à jour le texte du bouton et le contenu de la table si un patient est sélectionné.
     */
    @FXML
    private void onToggleMedicalHistory() {
        boolean show = !medicalHistorySection.isVisible();
        medicalHistorySection.setVisible(show);
        medicalHistorySection.setManaged(show);
        showMedicalHistoryBtn.setText(show ? "Cacher Antécédents" : "Afficher Antécédents");
        if (show && selectedRecord != null)
            medicalHistoryTable.setItems(FXCollections.observableArrayList(selectedRecord.getMedicalHistory()));
    }

    /**
     * Affiche ou masque la section des visites médicales.
     * Met à jour le texte du bouton et le contenu de la table si un patient est sélectionné.
     */
    @FXML
    private void onToggleMedicalVisit() {
        boolean show = !medicalVisitSection.isVisible();
        medicalVisitSection.setVisible(show);
        medicalVisitSection.setManaged(show);
        showMedicalVisitBtn.setText(show ? "Cacher Visites" : "Afficher Visites");
        if (show && selectedRecord != null)
            medicalVisitTable.setItems(FXCollections.observableArrayList(selectedRecord.getMedicalVisit()));
    }

    /**
     * Affiche ou masque le panneau d'historique dans le SplitPane.
     * Charge les versions archivées lorsque l'historique est affiché.
     */
    @FXML
    private void onToggleHistory() {
        boolean showing = historySplit.getItems().contains(historySection);

        if (!showing) {
            historySplit.getItems().add(historySection);
            historySplit.setDividerPositions(0.75);
            showHistoryBtn.setText("Cacher Historique");

            if (!historySplit.getStyleClass().contains("show-divider"))
                historySplit.getStyleClass().add("show-divider");

            List<MedicalRecord> archives = controller.getHistory(selectedRecord.getNAM());
            historyTable.setItems(FXCollections.observableArrayList(archives));
            statusLabel.setText(archives.size() + " versions archivées chargées.");

        } else {
            historySplit.getItems().remove(historySection);
            showHistoryBtn.setText("Afficher Historique");
            historySplit.getStyleClass().remove("show-divider");
        }
    }

    //--------------------
    // Classe utilitaire
    //-------------------

    /**
     * Couple clé/valeur pour afficher un champ du dossier et sa valeur dans le tableau de détail.
     */
    public static class FieldValue {
        private final SimpleStringProperty champ;
        private final SimpleStringProperty valeur;

        /**
         * Construit un couple champ/valeur.
         *
         * @param champ  libellé du champ affiché dans l'UI.
         * @param valeur valeur textuelle à afficher.
         */
        public FieldValue(String champ, String valeur) {
            this.champ  = new SimpleStringProperty(champ);
            this.valeur = new SimpleStringProperty(valeur);
        }

        /**
         * Retourne le libellé du champ.
         *
         * @return nom du champ.
         */
        public String getChamp()  { return champ.get(); }

        /**
         * Retourne la valeur textuelle.
         *
         * @return valeur du champ.
         */
        public String getValeur() { return valeur.get(); }
    }

    //------------------
    // Dossier Médicale
    //------------------

    /**
     * Ouvre une boîte de dialogue d'édition du dossier patient sélectionné, applique les changements
     * si confirmés, persiste via le contrôleur puis rafraîchit l'UI et l'historique.
     * Affiche un message d'erreur si la modification BD échoue.
     */
    @FXML
    private void onModifyRecord() {
        if (selectedRecord == null) {
            statusLabel.setText("Sélectionnez d'abord un patient.");
            return;
        }

        Dialog<MedicalRecord> dlg = new Dialog<>();
        dlg.setTitle("Modifier dossier patient");
        ButtonType applyBtn = new ButtonType("Modifier", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(applyBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameFld      = new TextField(selectedRecord.getName());
        TextField firstNameFld = new TextField(selectedRecord.getFirstName());
        TextField dobFld       = new TextField(selectedRecord.getDateOfBirth());
        TextField genderFld    = new TextField(selectedRecord.getGender());
        TextField parentsFld   = new TextField(selectedRecord.getKnownParents());
        TextField cityFld      = new TextField(selectedRecord.getCityOfBirth());
        TextField addressFld   = new TextField(selectedRecord.getAddress());
        TextField telephoneFld = new TextField(selectedRecord.getTelephone());
        TextField emailFld     = new TextField(selectedRecord.getEmail());
        TextField namFld       = new TextField(selectedRecord.getNAM());

        grid.addRow(0, new Label("Nom :"),                nameFld);
        grid.addRow(1, new Label("Prénom :"),             firstNameFld);
        grid.addRow(2, new Label("Date de naissance :"),  dobFld);
        grid.addRow(3, new Label("Genre :"),              genderFld);
        grid.addRow(4, new Label("Parents connus :"),     parentsFld);
        grid.addRow(5, new Label("Ville de naissance :"), cityFld);
        grid.addRow(6, new Label("Adresse :"),            addressFld);
        grid.addRow(7, new Label("Téléphone :"),          telephoneFld);
        grid.addRow(8, new Label("Courriel :"),           emailFld);
        grid.addRow(9, new Label("NAM :"),                namFld);

        dlg.getDialogPane().setContent(grid);

        dlg.setResultConverter(btn -> {
            if (btn == applyBtn) {
                MedicalRecord updated = new MedicalRecord();
                updated.setId(selectedRecord.getId());
                updated.setName(nameFld.getText());
                updated.setFirstName(firstNameFld.getText());
                updated.setDateOfBirth(dobFld.getText());
                updated.setGender(genderFld.getText());
                updated.setKnownParents(parentsFld.getText());
                updated.setCityOfBirth(cityFld.getText());
                updated.setAddress(addressFld.getText());
                updated.setTelephone(telephoneFld.getText());
                updated.setEmail(emailFld.getText());
                updated.setNAM(namFld.getText());
                updated.setMedicalHistory(selectedRecord.getMedicalHistory());
                updated.setMedicalVisit(selectedRecord.getMedicalVisit());
                return updated;
            }
            return null;
        });

        Optional<MedicalRecord> res = dlg.showAndWait();
        res.ifPresent(updated -> {
            updated.setId(selectedRecord.getId());

            if (!controller.modifyMedicalRecord(updated)) {
                Alert err = new Alert(Alert.AlertType.ERROR,
                    "Impossible de modifier le dossier en base de données!",
                    ButtonType.OK);
                err.setHeaderText("Erreur de modification");
                err.showAndWait();
                return;
            }

            int idx = obsRecord.indexOf(selectedRecord);
            if (idx >= 0) {
                obsRecord.set(idx, updated);
                selectedRecord = updated;
                showRecord(updated);
            }
            refreshHistoryTable();
            statusLabel.setText("Dossier patient modifié avec succès.");
        });
    }

    //--------------------
    // Antécédent Médical
    //--------------------

    /**
     * Ajoute un antécédent médical au patient sélectionné via une boîte de dialogue.
     * Persiste la nouvelle entrée puis met à jour la table et l'historique.
     * Affiche des alertes en cas d'absence de sélection ou d'échec BD.
     */
    @FXML
    private void onAddMedicalHistory() {
        Dialog<MedicalHistory> dialog = new Dialog<>();
        dialog.setTitle("Nouvel antécédent");
        dialog.setHeaderText("Veuillez saisir les informations de l’antécédent");

        ButtonType ajouterBtn = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ajouterBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField diagField   = new TextField();
        TextField treatField  = new TextField();
        TextField medField    = new TextField();
        TextField debutField  = new TextField();
        TextField finField    = new TextField();

        grid.add(new Label("Diagnostic :"),   0, 0);
        grid.add(diagField,  1, 0);
        grid.add(new Label("Traitement :"),   0, 1);
        grid.add(treatField, 1, 1);
        grid.add(new Label("Médecin :"),      0, 2);
        grid.add(medField,   1, 2);
        grid.add(new Label("Début :"),        0, 3);
        grid.add(debutField, 1, 3);
        grid.add(new Label("Fin :"),          0, 4);
        grid.add(finField,   1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogBtn -> {
            if (dialogBtn == ajouterBtn) {
                return new MedicalHistory(
                    diagField.getText(),
                    treatField.getText(),
                    medField.getText(),
                    debutField.getText(),
                    finField.getText()
                );
            }
            return null;
        });

        Optional<MedicalHistory> result = dialog.showAndWait();
        result.ifPresent(ant -> {
            if (selectedRecord == null) {
                Alert warn = new Alert(Alert.AlertType.WARNING,
                    "Veuillez sélectionner un patient avant d’ajouter un antécédent!",
                    ButtonType.OK);
                warn.showAndWait();
                return;
            }

            if (!controller.addMedicalHistory(selectedRecord.getId(), ant)) {
                Alert err = new Alert(Alert.AlertType.ERROR,
                    "Impossible d’ajouter l’antécédent en base de données!",
                    ButtonType.OK);
                err.setHeaderText("Erreur d’insertion");
                err.showAndWait();
                return;
            }

            medicalHistoryTable.getItems().add(ant);
            selectedRecord.getMedicalHistory().add(ant);
            refreshHistoryTable();
            statusLabel.setText("Antécédent ajouté avec succès.");
        });
    }

    /**
     * Modifie l'antécédent sélectionné via une boîte de dialogue.
     * Persiste la modification, met à jour la table et l'objet du patient.
     * Affiche une erreur si la persistance échoue.
     */
    @FXML
    private void onModifyMedicalHistory() {
        MedicalHistory sel = medicalHistoryTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            statusLabel.setText("Sélectionnez d'abord un antécédent à modifier.");
            return;
        }

        Dialog<MedicalHistory> dlg = new Dialog<>();
        dlg.setTitle("Modifier antécédent");
        ButtonType applyBtn = new ButtonType("Modifier", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(applyBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20,150,10,10));
        TextField diag  = new TextField(sel.getDiagnostic());
        TextField treat = new TextField(sel.getTreatment());
        TextField doc   = new TextField(sel.getDoctor());
        TextField debut = new TextField(sel.getStartDate());
        TextField fin   = new TextField(sel.getEndDate());

        grid.addRow(0, new Label("Diagnostic :"), diag);
        grid.addRow(1, new Label("Traitement :"), treat);
        grid.addRow(2, new Label("Médecin :"),    doc);
        grid.addRow(3, new Label("Début :"),      debut);
        grid.addRow(4, new Label("Fin :"),        fin);

        dlg.getDialogPane().setContent(grid);
        dlg.setResultConverter(btn -> {
            if (btn == applyBtn) {
                return new MedicalHistory(
                    diag.getText(), treat.getText(),
                    debut.getText(), fin.getText(), doc.getText()
                );
            }
            return null;
        });

        Optional<MedicalHistory> res = dlg.showAndWait();
        res.ifPresent(updated -> {
            updated.setId(sel.getId());

            if (!controller.modifyMedicalHistory(updated)) {
                Alert err = new Alert(Alert.AlertType.ERROR,
                    "Impossible de modifier l’antécédent en base de données!",
                    ButtonType.OK);
                err.setHeaderText("Erreur de modification");
                err.showAndWait();
                return;
            }
            int idx = medicalHistoryTable.getItems().indexOf(sel);
            medicalHistoryTable.getItems().set(idx, updated);
            selectedRecord.getMedicalHistory().set(idx, updated);
            refreshHistoryTable();
            statusLabel.setText("Antécédent modifié avec succès.");
        });
    }

    /**
     * Supprime l'antécédent sélectionné après confirmation.
     * Persiste la suppression et met à jour l'UI. Affiche les erreurs en cas d'échec.
     */
    @FXML
    private void onDeleteMedicalHistory() {
        MedicalHistory sel = medicalHistoryTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            statusLabel.setText("Sélectionnez d'abord un antécédent à supprimer.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                                "Supprimer cet antécédent?",
                                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Diagnostic : " + sel.getDiagnostic());
        if (confirm.showAndWait().filter(bt -> bt == ButtonType.OK).isPresent()) {
            if (!controller.deleteMedicalHistory(sel.getId())) {
                Alert err = new Alert(Alert.AlertType.ERROR,
                    "Impossible de supprimer l’antécédent en base de données!",
                    ButtonType.OK);
                err.setHeaderText("Erreur de suppression");
                err.showAndWait();
                return;
            }
            medicalHistoryTable.getItems().remove(sel);
            selectedRecord.getMedicalHistory().remove(sel);
            refreshHistoryTable();
            statusLabel.setText("Antécédent supprimé.");
        }
    }

    //-----------------
    // Visite Médicale
    //-----------------

    /**
     * Ajoute une visite médicale via une boîte de dialogue.
     * Persiste la nouvelle visite, met à jour la table et l'historique.
     * Gère l'absence de patient sélectionné et les erreurs de persistance.
     */
    @FXML
    private void onAddMedicalVisit() {
        Dialog<MedicalVisit> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle visite");
        dialog.setHeaderText("Veuillez saisir les informations de la visite");

        ButtonType ajouterBtn = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ajouterBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField etabField   = new TextField();
        TextField medField    = new TextField();
        TextField dateField   = new TextField();
        TextField diagField   = new TextField();
        TextField treatField  = new TextField();
        TextField resField    = new TextField();
        TextField notesField  = new TextField();

        grid.add(new Label("Établissement :"),  0, 0);
        grid.add(etabField,   1, 0);
        grid.add(new Label("Médecin vu :"),    0, 1);
        grid.add(medField,    1, 1);
        grid.add(new Label("Date :"), 0, 2);
        grid.add(dateField,   1, 2);
        grid.add(new Label("Diagnostic :"),    0, 3);
        grid.add(diagField,   1, 3);
        grid.add(new Label("Traitement :"),    0, 4);
        grid.add(treatField,  1, 4);
        grid.add(new Label("Résumé :"),        0, 5);
        grid.add(resField,    1, 5);
        grid.add(new Label("Notes :"),         0, 6);
        grid.add(notesField,  1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogBtn -> {
            if (dialogBtn == ajouterBtn) {
                return new MedicalVisit(
                    etabField.getText(),
                    medField.getText(),
                    dateField.getText(),
                    diagField.getText(),
                    treatField.getText(),
                    resField.getText(),
                    notesField.getText()
                );
            }
            return null;
        });

        Optional<MedicalVisit> result = dialog.showAndWait();
        result.ifPresent(vis -> {
            if (selectedRecord == null) {
                new Alert(Alert.AlertType.WARNING,
                    "Veuillez sélectionner un patient avant d’ajouter une visite!",
                    ButtonType.OK).showAndWait();
                return;
            }

            if (!controller.addMedicalVisit(selectedRecord.getId(), vis)) {
                new Alert(Alert.AlertType.ERROR,
                    "Impossible d’ajouter la visite en base de données!",
                    ButtonType.OK).setHeaderText("Erreur d’insertion");
                return;
            }

            medicalVisitTable.getItems().add(vis);
            selectedRecord.getMedicalVisit().add(vis);
            refreshHistoryTable();
            statusLabel.setText("Visite ajoutée avec succès.");
        });
    }

    /**
     * Modifie la visite sélectionnée via une boîte de dialogue.
     * Persiste la modification, met à jour la table et l'objet du patient.
     * Affiche une erreur si la persistance échoue.
     */
    @FXML
    private void onModifyMedicalVisit() {
        MedicalVisit sel = medicalVisitTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            statusLabel.setText("Sélectionnez d'abord une visite à modifier.");
            return;
        }

        Dialog<MedicalVisit> dlg = new Dialog<>();
        dlg.setTitle("Modifier visite");
        ButtonType applyBtn = new ButtonType("Modifier", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(applyBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20,150,10,10));
        TextField etab  = new TextField(sel.getEstablishment());
        TextField med   = new TextField(sel.getDoctor());
        TextField date  = new TextField(sel.getVisitDate());
        TextField diag  = new TextField(sel.getDiagnostic());
        TextField treat = new TextField(sel.getTreatment());
        TextField sum   = new TextField(sel.getVisitSummary());
        TextField notes = new TextField(sel.getNotes());

        grid.addRow(0, new Label("Établissement :"), etab);
        grid.addRow(1, new Label("Médecin vu :"), med);
        grid.addRow(2, new Label("Date :"), date);
        grid.addRow(3, new Label("Diagnostic :"), diag);
        grid.addRow(4, new Label("Traitement :"), treat);
        grid.addRow(5, new Label("Résumé :"), sum);
        grid.addRow(6, new Label("Notes :"), notes);

        dlg.getDialogPane().setContent(grid);
        dlg.setResultConverter(btn -> {
            if (btn == applyBtn) {
                return new MedicalVisit(
                    etab.getText(), med.getText(), date.getText(),
                    diag.getText(), treat.getText(), sum.getText(), notes.getText()
                );
            }
            return null;
        });

        Optional<MedicalVisit> res = dlg.showAndWait();
        res.ifPresent(updated -> {
            updated.setId(sel.getId());

            if (! controller.modifyMedicalVisit(updated)) {
                Alert err = new Alert(Alert.AlertType.ERROR,
                    "Impossible de modifier la visite en base de données!",
                    ButtonType.OK);
                err.setHeaderText("Erreur de modification");
                err.showAndWait();
                return;
            }
            int idx = medicalVisitTable.getItems().indexOf(sel);
            medicalVisitTable.getItems().set(idx, updated);
            selectedRecord.getMedicalVisit().set(idx, updated);
            refreshHistoryTable();
            statusLabel.setText("Visite modifiée.");
        });
    }

    /**
     * Supprime la visite sélectionnée après confirmation.
     * Persiste la suppression et met à jour l'UI. Affiche les erreurs en cas d'échec.
     */
    @FXML
    private void onDeleteMedicalVisit() {
        MedicalVisit sel = medicalVisitTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            statusLabel.setText("Sélectionnez d'abord une visite à supprimer.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                                "Supprimer cette visite?",
                                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Date : " + sel.getVisitDate());
        if (confirm.showAndWait().filter(bt -> bt == ButtonType.OK).isPresent()) {
            if (!controller.deleteMedicalVisit(sel.getId())) {
                Alert err = new Alert(Alert.AlertType.ERROR,
                    "Impossible de supprimer la visite en base de données!",
                    ButtonType.OK);
                err.setHeaderText("Erreur de suppression");
                err.showAndWait();
                return;
            }
            medicalVisitTable.getItems().remove(sel);
            selectedRecord.getMedicalVisit().remove(sel);
            refreshHistoryTable();
            statusLabel.setText("Visite supprimée.");
        }
    }

    //----------------------
    // Restaurer le dossier
    //----------------------

    /**
     * Annule la dernière modification du dossier sélectionné via le contrôleur,
     * recharge l'objet restauré et met à jour l'UI. Ne fait rien si non en mode édition.
     */
    @FXML
    private void onCancelLastModification() {
        if (!editMode) return;

        if (selectedRecord != null) {
            boolean ok = controller.cancelLastModification(selectedRecord.getNAM());
            if (!ok)
                statusLabel.setText("Échec de l'annulation de la dernière modification.");
            else {
                MedicalRecord restored = controller.showRecord(selectedRecord.getNAM());
                int idx = obsRecord.indexOf(selectedRecord);
                if (idx >= 0) obsRecord.set(idx, restored);
                selectedRecord = restored;
                showRecord(restored);
                statusLabel.setText("Dernière modification annulée avec succès.");
            }
        }
        exitEditMode();
    }

    /**
     * Reconstruit le dossier à partir de la version sélectionnée dans l'historique pour la date choisie,
     * puis affiche le résultat dans l'UI.
     * Affiche un message d'échec si aucune archive antérieure ou égale n'est disponible.
     */
    @FXML
    private void onReconstructRecordAtDate() {
        MedicalRecord archiveSel = historyTable.getSelectionModel().getSelectedItem();
        if (archiveSel == null) {
            statusLabel.setText("Sélectionnez d’abord une version dans l’historique.");
            return;
        }
        String        dateArchive = archiveSel.getArchiveDate();
        MedicalRecord reconst     = controller.reconstructRecordAtDate(
            selectedRecord.getNAM(), dateArchive
        );
        if (reconst == null) {
            statusLabel.setText("Échec : aucune archive antérieure ou égale au " + dateArchive);
            return;
        }
        showRecord(reconst);
        selectedRecord = reconst;
        statusLabel.setText("Dossier reconstitué au " + dateArchive + ".");
    }

    //----------------------------
    // Ajoute/Supprime un Patient
    //----------------------------

    /**
     * Ajoute un nouveau patient via une boîte de dialogue de saisie.
     * Persiste le patient, l'ajoute à la liste observable et met à jour le statut.
     *
     * @param event action JavaFX (non utilisé directement).
     */
    @FXML
    private void onAddPatient(ActionEvent event) {
        Dialog<MedicalRecord> dialog = new Dialog<>();
        dialog.setTitle("Nouveau patient");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20,150,10,10));

        TextField nomFld     = new TextField();
        TextField prenomFld  = new TextField();
        TextField dobFld     = new TextField();
        TextField genreFld   = new TextField();
        TextField parentsFld = new TextField();
        TextField villeFld   = new TextField();
        TextField addrFld    = new TextField();
        TextField telFld     = new TextField();
        TextField mailFld    = new TextField();
        TextField namFld     = new TextField();

        grid.addRow(0, new Label("Nom :"),                nomFld);
        grid.addRow(1, new Label("Prénom :"),             prenomFld);
        grid.addRow(2, new Label("Date de naissance :"),  dobFld);
        grid.addRow(3, new Label("Genre :"),              genreFld);
        grid.addRow(4, new Label("Parents connus :"),     parentsFld);
        grid.addRow(5, new Label("Ville de naissance :"), villeFld);
        grid.addRow(6, new Label("Adresse :"),            addrFld);
        grid.addRow(7, new Label("Téléphone :"),          telFld);
        grid.addRow(8, new Label("Courriel :"),           mailFld);
        grid.addRow(9, new Label("NAM :"),                namFld);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                MedicalRecord mr = new MedicalRecord();
                mr.setName(nomFld.getText());
                mr.setFirstName(prenomFld.getText());
                mr.setDateOfBirth(dobFld.getText());
                mr.setGender(genreFld.getText());
                mr.setKnownParents(parentsFld.getText());
                mr.setCityOfBirth(villeFld.getText());
                mr.setAddress(addrFld.getText());
                mr.setTelephone(telFld.getText());
                mr.setEmail(mailFld.getText());
                mr.setNAM(namFld.getText());
                return mr;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(mr -> {
            if (!controller.addMedicalRecord(mr)) {
                new Alert(Alert.AlertType.ERROR,
                    "Impossible d'ajouter le patient en base de données.",
                    ButtonType.OK).showAndWait();
                return;
            }
            obsRecord.add(mr);
            statusLabel.setText("Patient ajouté avec succès.");
        });
    }

    /**
     * Supprime le patient sélectionné avec confirmation, puis met à jour la liste observable.
     *
     * @param event action JavaFX (non utilisé directement).
     */
    @FXML
    private void onDeletePatient(ActionEvent event) {
        MedicalRecord sel = patientTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            statusLabel.setText("Sélectionnez d'abord un patient à supprimer.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer ce patient ?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(sel.getName() + " " + sel.getFirstName()); 
        confirm.showAndWait()
            .filter(bt -> bt == ButtonType.OK)
            .ifPresent(bt -> {
            if (!controller.deleteMedicalRecord(sel.getId())) {
                new Alert(Alert.AlertType.ERROR,
                    "Impossible de supprimer le patient en base de données.",
                    ButtonType.OK).showAndWait();
                return;
            }
            obsRecord.remove(sel);
            statusLabel.setText("Patient supprimé avec succès.");
        });
    }

    //--------------
    // Mode Édition
    //--------------

    /**
     * Bascule entre le mode édition et le mode lecture.
     * Appelle enterEditMode ou exitEditMode selon l'état courant.
     */
    @FXML
    private void onToggleEdit() {
        if (editMode) exitEditMode();
        else enterEditMode();
    }

    /**
     * Configure l'édition par double-clic sur une TableView donnée.
     * Un double-clic sur une ligne non vide active le mode édition.
     *
     * @param table table cible à configurer.
     * @param <T>   type des éléments de la table.
     */
    private <T> void setupDoubleClickEdit(TableView<T> table) {
        table.setRowFactory(tv -> {
            TableRow<T> row = new TableRow<>();
            row.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 2 && ! row.isEmpty())
                    enterEditMode();
            });
            return row;
        });
    }

    /**
     * Active le mode édition dans l'UI.
     * Met à jour les styles, les libellés, la visibilité des boutons et sections d'actions.
     */
    private void enterEditMode() {
        editMode = true;

        modeLabel.setText("Mode : Édition");
        modeLabel.setStyle("-fx-text-fill: red;");
        toggleEditBtn.setText("Retour en lecture");
        toggleEditBtn.getTooltip().setText("Repasser en mode lecture");

        cancelBtn.setVisible(true);
        cancelBtn.setManaged(true);

        recordButtonsBox.setVisible(true);
        recordButtonsBox.setManaged(true);
        medicalHistoryButtonsBox.setVisible(true);
        medicalHistoryButtonsBox.setManaged(true);
        medicalVisitButtonsBox.setVisible(true);
        medicalVisitButtonsBox.setManaged(true);
    }

    /**
     * Désactive le mode édition et repasse en mode lecture.
     * Met à jour les styles, les libellés, et masque les panneaux d'actions.
     */
    private void exitEditMode() {
        editMode = false;

        modeLabel.setText("Mode : Lecture");
        modeLabel.setStyle("-fx-text-fill: green;");
        toggleEditBtn.setText("Éditer");
        toggleEditBtn.getTooltip().setText("Passer en mode édition");

        cancelBtn.setVisible(false);
        cancelBtn.setManaged(false);

        recordButtonsBox.setVisible(false);
        recordButtonsBox.setManaged(false);
        medicalHistoryButtonsBox.setVisible(false);
        medicalHistoryButtonsBox.setManaged(false);
        medicalVisitButtonsBox.setVisible(false);
        medicalVisitButtonsBox.setManaged(false);
    }

    //-------
    // Utils
    //-------

    /**
     * Rafraîchit la table d'historique si la section est visible et qu'un patient est sélectionné.
     * Met à jour le statut avec le nombre de versions chargées.
     */
    private void refreshHistoryTable() {
        if (historySplit.getItems().contains(historySection) && selectedRecord != null) {
            List<MedicalRecord> archives = controller.getHistory(selectedRecord.getNAM());
            historyTable.setItems(FXCollections.observableArrayList(archives));
            statusLabel.setText(archives.size() + " versions archivées chargées.");
        }
    }
}
