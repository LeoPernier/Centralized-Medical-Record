package io.github.leopernier.gestiondossiers.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe MedicalRecord
 * 
 * Cette classe vérifie:
 * - La création et l'accès aux informations du dossier médical.
 * - Les opérations CRUD sur les historiques et visites médicales.
 * - La sensibilité à la casse (case-insensitive) pour certaines recherches.
 * - Le comportement attendu lorsque les données recherchées sont absentes.
 */
class MedicalRecordTest {

    private MedicalRecord record;

    /**
     * Initialise un objet MedicalRecord avec des données de base
     * avant chaque test.
     */
    @BeforeEach
    void setUp() {
        record = new MedicalRecord();
        record.setName("Brown");
        record.setFirstName("Bob");
        record.setNAM("NAM000000");
        record.setDateOfBirth("2000-01-01");
        record.setGender("M");
        record.setAddress("123 Rue Test");
        record.setTelephone("514-567-1234");
        record.setEmail("a@gmail.com");
    }

    /**
     * Vérifie que toString() retourne
     * une chaîne formatée sous la forme "Nom Prénom (NAM)".
     */
    @Test
    void toStringFormatsAsExpected() {
        assertEquals("Brown Bob (NAM000000)", record.toString());
    }

    /**
     * Vérifie que l'ajout d'un historique et d'une visite
     * est correctement stocké et récupérable.
     */
    @Test
    void addAndRetrieveHistoryAndVisit() {
        MedicalHistory mh = new MedicalHistory("Diagnostic", "Traitement", "Dr. Bob", "2000-01-01", "2000-01-02");
        MedicalVisit   mv = new MedicalVisit("Hopital", "Dr. Bob", "2000-01-01", "Diagnostic", "Traitement", "Resume", "Notes");

        record.addMedicalHistory(mh);
        record.addMedicalVisit(mv);

        assertAll(
            () -> assertEquals(1, record.getMedicalHistory().size()),
            () -> assertEquals(1, record.getMedicalVisit().size()),
            () -> assertSame(mh, record.getMedicalHistory().get(0)),
            () -> assertSame(mv, record.getMedicalVisit().get(0))
        );
    }

    /**
     * Vérifie que la recherche d'un historique par diagnostic est insensible à la casse.
     *
     * @param query Le terme de recherche (avec différentes variations de casse).
     */
    @ParameterizedTest
    @ValueSource(strings = {"diagnostic", "DIAGNOSTIC", "DiAgNoStIc"})
    void searchMedicalHistoryByDiagnostic_isCaseInsensitive(String query) {
        record.addMedicalHistory(new MedicalHistory("Diagnositc", "Traitement", "Dr. Bob", "2000-01-01", "2000-01-02"));
        record.addMedicalHistory(new MedicalHistory("Diagnostic", "Traitement", "Dr. Bob", "2000-01-03", "2000-01-04"));

        MedicalHistory found = record.searchMedicalHistoryByDiagnostic(query);
        assertNotNull(found);
        assertEquals("Diagnostic", found.getDiagnostic());
    }

    /**
     * Vérifie que searchMedicalHistoryByDiagnostic(String)
     * retourne null si aucun diagnostic ne correspond.
     */
    @Test
    void searchMedicalHistoryByDiagnostic_returnsNullWhenMissing() {
        record.addMedicalHistory(new MedicalHistory("Diagnostic", "Traitement", "Dr. Bob", "2000-01-01", "2000-01-02"));
        assertNull(record.searchMedicalHistoryByDiagnostic("PasDiagnostic"));
    }

    /**
     * Vérifie que la recherche de visite médicale par date correspond
     * uniquement aux dates exactes et gère correctement les valeurs absentes.
     */
    @Test
    void rechercherVisiteParDate_matchesExactlyAndIsNullSafe() {
        record.addMedicalVisit(new MedicalVisit("Hopital", "Dr. Bob", "2000-01-01", "Diagnostic", "Traitement", "Resume", "Notes"));
        record.addMedicalVisit(new MedicalVisit("Hopital", "Dr. Bob", "2000-01-02", "Diagnostic", "Traitement", "Resume", "Notes"));

        assertNotNull(record.rechercherVisiteParDate("2000-01-01"));
        assertNotNull(record.rechercherVisiteParDate("2000-01-02"));
        assertNull(record.rechercherVisiteParDate("2000-01-03"));
    }

    /**
     * Vérifie que la modification d'un historique médical remplace correctement
     * un enregistrement correspondant (insensible à la casse).
     */
    @Test
    void modifyMedicalHistory_replacesMatchingCaseInsensitive() {
        record.addMedicalHistory(new MedicalHistory("Diagnostic", "Traitement", "Dr. Bob", "2000-01-01", "2000-01-02"));
        boolean replaced = record.modifyMedicalHistory(
            "DIAGNOSTIC",
            new MedicalHistory("Diagnostic", "Traitement", "Dr. Bob", "2000-01-01", "2000-01-02")
        );

        assertTrue(replaced);
        MedicalHistory after = record.searchMedicalHistoryByDiagnostic("Diagnostic");
        assertEquals("Traitement", after.getTreatment());
        assertEquals("Dr. Bob", after.getDoctor());
    }

    /**
     * Vérifie que modifyMedicalHistory(String, MedicalHistory)
     * retourne false lorsqu'aucun historique ne correspond.
     */
    @Test
    void modifyMedicalHistory_returnsFalseWhenNoMatch() {
        record.addMedicalHistory(new MedicalHistory("Diagnostic", "Traitement", "Dr. Bob", "2000-01-01", "2000-01-02"));
        assertFalse(record.modifyMedicalHistory("PasDiagnostic", new MedicalHistory()));
    }

    /**
     * Vérifie que la modification d'une visite médicale remplace correctement
     * un enregistrement correspondant (par date exacte).
     */
    @Test
    void modifyMedicalVisits_replacesMatchingExactDate() {
        record.addMedicalVisit(new MedicalVisit("Hopital", "Dr. Bob", "2000-01-01", "Diagnostic", "Traitement", "Resume", "Notes"));
        MedicalVisit newVisit = new MedicalVisit("Hopital", "Dr. Bob", "2000-01-01", "Diagnostic", "Traitement", "Resume2", "Notes");

        assertTrue(record.modifyMedicalVisits("2000-01-01", newVisit));
        MedicalVisit got = record.rechercherVisiteParDate("2000-01-01");
        assertNotNull(got);
        assertEquals("Traitement", got.getTreatment());
        assertEquals("Resume2", got.getVisitSummary());
    }

    /**
     * Vérifie que modifyMedicalVisits(String, MedicalVisit)
     * retourne false lorsqu'aucune visite ne correspond.
     */
    @Test
    void modifyMedicalVisits_returnsFalseWhenNoMatch() {
        assertFalse(record.modifyMedicalVisits("2000-01-01", new MedicalVisit()));
    }

    /**
     * Vérifie que la suppression d'un historique médical ne retire
     * que la première occurrence correspondante.
     */
    @Test
    void deleteMedicalHistory_removesFirstMatch_only() {
        record.addMedicalHistory(new MedicalHistory("Diagnostic", "Traitement", "Dr. Bob", "2000-01-01", "2000-01-02"));
        record.addMedicalHistory(new MedicalHistory("Diagnostic", "Traitement2", "Dr. Bob", "2000-01-01", "2000-01-02"));

        assertTrue(record.deleteMedicalHistory("Diagnostic"));
        assertEquals(1, record.getMedicalHistory().size());
        assertEquals("Traitement2", record.getMedicalHistory().get(0).getTreatment());
    }

    /**
     * Vérifie que deleteMedicalHistory(String)
     * retourne false lorsqu'aucune correspondance n'est trouvée.
     */
    @Test
    void deleteMedicalHistory_returnsFalseWhenNoMatch() {
        assertFalse(record.deleteMedicalHistory("PasDiagnostic"));
    }

    /**
     * Vérifie que la suppression d'une visite médicale ne retire
     * que la première occurrence correspondante.
     */
    @Test
    void deleteMedicalVisit_removesFirstMatch_only() {
        record.addMedicalVisit(new MedicalVisit("Hopital", "Dr. Bob", "2000-01-01", "Diagnostic", "Traitement", "Resume", "Notes"));
        record.addMedicalVisit(new MedicalVisit("Hopital", "Dr. Bob", "2000-01-01", "Diagnostic", "Traitement2", "Resume", "Notes"));

        assertTrue(record.deleteMedicalVisit("2000-01-01"));
        assertEquals(1, record.getMedicalVisit().size());
        assertEquals("Traitement2", record.getMedicalVisit().get(0).getTreatment());
    }

    /**
     * Vérifie que deleteMedicalVisit(String)
     * retourne false lorsqu'aucune correspondance n'est trouvée
     */
    @Test
    void deleteMedicalVisit_returnsFalseWhenNoMatch() {
        assertFalse(record.deleteMedicalVisit("2000-01-02"));
    }

    /**
     * Vérifie que les setters de listes remplacent bien les références
     * et que les getters retournent exactement ces mêmes références.
     */
    @Test
    void settersReplaceListsAndGettersExposeSameReferences() {
        List<MedicalHistory> histories = new ArrayList<>();
        List<MedicalVisit>   visits    = new ArrayList<>();
        histories.add(new MedicalHistory("Diagnostic", "Traitement", "Dr. bob", "2000-01-01", "2000-01-02"));
        visits.add(new MedicalVisit("Hopital", "Dr. Bob", "2000-01-01", "Diagnostic", "Traitement", "Resume", "Notes"));

        record.setMedicalHistory(histories);
        record.setMedicalVisit(visits);

        assertSame(histories, record.getMedicalHistory());
        assertSame(visits, record.getMedicalVisit());
    }
}
