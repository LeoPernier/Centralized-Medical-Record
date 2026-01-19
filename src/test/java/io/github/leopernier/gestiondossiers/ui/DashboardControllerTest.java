package io.github.leopernier.gestiondossiers.ui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.*;

import io.github.leopernier.gestiondossiers.controller.RecordController;
import io.github.leopernier.gestiondossiers.model.MedicalHistory;
import io.github.leopernier.gestiondossiers.model.MedicalRecord;
import io.github.leopernier.gestiondossiers.model.MedicalVisit;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe DashboardController
 * 
 * Ce test utilise JavaFX ainsi que JUnit 5 afin de vérifier le comportement des
 * différentes méthodes liées à l'interface utilisateur tel que comme les bascules
 * d'affichage de sections, les filtres de recherche, le mode édition et
 * l'annulation de modifications.
 * 
 * Autrement dit, des tests vraiment chiants à écrire.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DashboardControllerTest {

    /**
     * Affecte une valeur à un champ privé d'un objet via réflexion
     *
     * @param target L'objet dont on veut modifier le champ
     * @param field  Le nom du champ
     * @param value  La valeur à affecter
     */
    private static void set(Object target, String field, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Récupère la valeur d'un champ privé d'un objet via réflexion.
     *
     * @param  target l'objet cible.
     * @param  field  le nom du champ.
     * @param  <T>    le type attendu.
     * @return        la valeur du champ.
     */
    @SuppressWarnings("unchecked")
    private static <T> T get(Object target, String field) {
        try {
            Field f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Définit les éléments d'un TableView contenu dans un contrôleur.
     *
     * @param controller le contrôleur cible.
     * @param tableField le nom du champ contenant la table.
     * @param items      la liste filtrée à affecter.
     */
    private static void setItems(Object controller, String tableField,
            FilteredList<MedicalRecord> items) {
        @SuppressWarnings("unchecked")
        TableView<MedicalRecord> tv =
            (TableView<MedicalRecord>) get(controller, tableField);
        tv.setItems(items);
    }

    /**
     * Appelle une méthode privée du contrôleur sur le thread JavaFX
     *
     * @param target     L'instance du contrôleur.
     * @param methodName Le nom de la méthode à invoquer.
     */
    private static void invokeFX(Object target, String methodName) {
        try {
            Method m = target.getClass().getDeclaredMethod(methodName);
            m.setAccessible(true);
            CountDownLatch latch = new CountDownLatch(1);
            Platform.runLater(() -> {
                try {
                    m.invoke(target);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    latch.countDown();
                }
            });
            assertTrue(latch.await(2, TimeUnit.SECONDS));
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    /**
     * Implémentation factice de RecordController pour isoler
     * le test de DashboardController des dépendances réelles
     */
    static class StubRecordController extends RecordController {
        List<MedicalRecord> patients, archives;
        MedicalRecord current;
        StubRecordController(List<MedicalRecord> p, List<MedicalRecord> a, MedicalRecord c) {
            super(null);
            patients = p;
            archives = a;
            current  = c;
        }
        @Override public List<MedicalRecord> getPatients()                      { return patients; }
        @Override public List<MedicalRecord> getHistory(String NAM)             { return archives; }
        @Override public boolean             cancelLastModification(String NAM) { return true;     }
        @Override public MedicalRecord       showRecord(String NAM)             { return current;  }
    }

    private DashboardController ui;

    /**
     * Crée un enregistrement médical minimal pour les tests
     *
     * @param  nam   Le numéro d'assurance maladie.
     * @param  name  Le nom de famille.
     * @param  first Le prénom.
     * @return       L'instance de MedicalRecord.
     */
    private static MedicalRecord rec(String nam, String name, String first) {
        MedicalRecord mr = new MedicalRecord();
        mr.setId(1);
        mr.setNAM(nam);
        mr.setName(name);
        mr.setFirstName(first);
        return mr;
    }

    /**
     * Initialise la plateforme JavaFX une fois avant tous les tests.
     */
    @BeforeAll
    void initFx() throws Exception {
        try {
            CountDownLatch started = new CountDownLatch(1);
            Platform.startup(started::countDown);
            assertTrue(started.await(5, TimeUnit.SECONDS));
        } catch (IllegalStateException alreadyStarted) {}
    }

    /**
     * Configure une instance fraîche du contrôleur avant chaque test
     * 
     */
    @BeforeEach
    void setup() {
        ui = new DashboardController();

        set(ui, "showMedicalHistoryBtn", new Button("Afficher Antécédents"));
        set(ui, "showMedicalVisitBtn",   new Button("Afficher Visites"));

        VBox mhSec = new VBox();
        mhSec.setVisible(false);
        mhSec.setManaged(false);
        VBox mvSec = new VBox();
        mvSec.setVisible(false);
        mvSec.setManaged(false);
        set(ui, "medicalHistorySection", mhSec);
        set(ui, "medicalVisitSection",   mvSec);

        set(ui, "recordButtonsBox",         new HBox());
        set(ui, "medicalHistoryButtonsBox", new HBox());
        set(ui, "medicalVisitButtonsBox",   new HBox());
        ((HBox) get(ui, "recordButtonsBox")).setVisible(false);
        ((HBox) get(ui, "medicalHistoryButtonsBox")).setVisible(false);
        ((HBox) get(ui, "medicalVisitButtonsBox")).setVisible(false);

        set(ui, "medicalHistoryTable", new TableView<MedicalHistory>());
        set(ui, "medicalVisitTable",   new TableView<MedicalVisit>());

        set(ui, "historySection", new VBox());
        set(ui, "historyTable",   new TableView<MedicalRecord>());
        set(ui, "historySplit",   new SplitPane());
        set(ui, "showHistoryBtn", new Button("Afficher Historique"));

        set(ui, "searchField",      new TextField());
        set(ui, "patientListTable", new TableView<MedicalRecord>());
        set(ui, "patientTable",     new TableView<MedicalRecord>());

        set(ui, "recordTable", new TableView<DashboardController.FieldValue>());
        set(ui, "modeLabel",   new Label());
        set(ui, "statusLabel", new Label());
        Button toggle = new Button("Éditer");

        toggle.setTooltip(new Tooltip("Passer en mode édition"));
        set(ui, "toggleEditBtn", toggle);
        Button cancel = new Button("Annuler");
        cancel.setVisible(false); cancel.setManaged(false);
        set(ui, "cancelBtn", cancel);

        var p1 = rec("NAM000000","Brown","Bob");
        var p2 = rec("NAM000001","Smith","Max");
        var obs = FXCollections.observableArrayList(p1, p2);
        var filter = new FilteredList<>(obs, d -> true);

        set(ui, "controller", new StubRecordController(
            obs,
            List.of(rec("NAM000000","Brown","Bob"), rec("NAM000000","Brown","Bob")),
            p1));
        set(ui, "obsRecord",    obs);
        set(ui, "recordFilter", filter);

        setItems(ui, "patientListTable", filter);
        setItems(ui, "patientTable",     filter);
    }

    /**
     * Vérifie que onSearch filtre correctement la liste
     * selon le nom, le prénom ou le NAM (sans sensibilité à la casse)
     */
    @Test
    void onSearch_filtersByNameFirstOrNAM_caseInsensitive() {
        ((TextField) get(ui, "searchField")).setText("smi");
        invokeFX(ui, "onSearch");
        FilteredList<MedicalRecord> filter = get(ui, "recordFilter");
        assertEquals(1, filter.size(), "Filter should reduce list by predicate");
        assertTrue(((Label) get(ui, "statusLabel")).getText().contains("patients trouvés."));
    }

    /**
     * Vérifie que onToggleMedicalHistory rend visible la section,
     * change le libellé du bouton et charge les antécédents médicaux.
     */
    @Test
    void onToggleMedicalHistory_showsSection_andLoadsRowsWhenSelected() {
        MedicalRecord sel = rec("NAM000000","Brown","Bob");
        sel.setMedicalHistory(List.of(new MedicalHistory("Diagnostic","Traitement","Dr. Bob","2000-01-01","2000-01-02")));
        set(ui, "selectedRecord", sel);

        assertFalse(((VBox) get(ui, "medicalHistorySection")).isVisible());
        invokeFX(ui, "onToggleMedicalHistory");

        assertTrue(((VBox) get(ui, "medicalHistorySection")).isVisible());
        assertEquals("Cacher Antécédents", ((Button) get(ui, "showMedicalHistoryBtn")).getText());
        assertEquals(1, ((TableView<?>) get(ui, "medicalHistoryTable")).getItems().size());
    }

    /**
     * Vérifie que onToggleMedicalVisit rend visible la section des visites
     * et met à jour le bouton.
     */
    @Test
    void onToggleMedicalVisit_showsSection_andLoadsRowsWhenSelected() {
        set(ui, "selectedRecord", rec("NAM000000","Brown","Bob"));
        assertFalse(((VBox) get(ui, "medicalVisitSection")).isVisible());
        invokeFX(ui, "onToggleMedicalVisit");
        assertTrue(((VBox) get(ui, "medicalVisitSection")).isVisible());
        assertEquals("Cacher Visites", ((Button) get(ui, "showMedicalVisitBtn")).getText());
    }

    /**
     * Vérifie que onToggleHistory insère le panneau,
     * charge les archives et met à jour le statut.
     */
    @Test
    void onToggleHistory_insertsPanel_loadsArchives_andUpdatesStatus() {
        set(ui, "selectedRecord", rec("NAM000000","Brown","Bob"));
        SplitPane split = get(ui, "historySplit");
        VBox pane = get(ui, "historySection");
        assertFalse(split.getItems().contains(pane));

        invokeFX(ui, "onToggleHistory");
        assertTrue(split.getItems().contains(pane));
        assertEquals(2, ((TableView<?>) get(ui, "historyTable")).getItems().size());
        assertTrue(((Label) get(ui, "statusLabel")).getText().contains("versions archivées chargées."));
    }

    /**
     * Vérifie que onToggleEdit change bien entre mode lecture et mode édition
     */
    @Test
    void toggleEdit_switchesModes_andShowsActionPanels() {
        HBox buttons = get(ui, "recordButtonsBox");
        assertFalse(buttons.isVisible());

        invokeFX(ui, "onToggleEdit");
        assertEquals("Mode : Édition", ((Label) get(ui, "modeLabel")).getText());
        assertTrue(((HBox) get(ui, "recordButtonsBox")).isVisible());

        invokeFX(ui, "onToggleEdit");
        assertEquals("Mode : Lecture", ((Label) get(ui, "modeLabel")).getText());
        assertFalse(((HBox) get(ui, "recordButtonsBox")).isVisible());
    }

    /**
     * Vérifie que onCancelLastModification appelle le contrôleur,
     * restaure l'enregistrement et repasse en mode lecture.
     */
    @Test
    void onCancelLastModification_callsController_restoresRecord_andExitsEditMode() throws Exception {
        set(ui, "selectedRecord", rec("NAM000000","Brown","Bob"));

        Field f = ui.getClass().getDeclaredField("editMode");
        f.setAccessible(true);
        f.setBoolean(ui, true);

        invokeFX(ui, "onCancelLastModification");
        assertEquals("Dernière modification annulée avec succès.", ((Label) get(ui, "statusLabel")).getText());
        assertEquals("Mode : Lecture", ((Label) get(ui, "modeLabel")).getText());
    }

    /**
     * Vérifie que la classe interne DashboardController.FieldValue
     * conserve bien les données fournies.
     */
    @Test
    void fieldValue_holdsChampEtValeur() {
        DashboardController.FieldValue fv = new DashboardController.FieldValue("Nom", "Smith");
        assertEquals("Nom",   fv.getChamp());
        assertEquals("Smith", fv.getValeur());
    }
}
