package io.github.leopernier.gestiondossiers.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe MedicalHistory
 * 
 * Ces tests valident le bon fonctionnement des constructeurs, accesseurs,
 * mutateurs et de la méthode toString()
 */
class MedicalHistoryTest {

    /**
     * Vérifie que le constructeur par défaut et les méthodes Setter
     * de  MedicalHistory initialisent et modifient correctement
     * les champs de l'objet.
     */
    @Test
    void defaultConstructorAndSettersWork() {
        MedicalHistory mh = new MedicalHistory();
        mh.setId(42);
        mh.setDiagnostic("Diagnostic");
        mh.setTreatment("Traitement");
        mh.setDoctor("Dr. Bob");
        mh.setStartDate("2000-01-01");
        mh.setEndDate("2000-01-02");

        assertAll(
            () -> assertEquals(42, mh.getId()),
            () -> assertEquals("Diagnostic", mh.getDiagnostic()),
            () -> assertEquals("Traitement", mh.getTreatment()),
            () -> assertEquals("Dr. Bob", mh.getDoctor()),
            () -> assertEquals("2000-01-01", mh.getStartDate()),
            () -> assertEquals("2000-01-02", mh.getEndDate())
        );
    }

    /**
     * Vérifie que le constructeur avec tous les arguments initialise
     * correctement les champs et que la méthode toString()
     * contient bien toutes les valeurs des attributs
     */
    @Test
    void allArgsConstructorAndToStringContainFields() {
        MedicalHistory mh = new MedicalHistory(
            "Diagnostic", "Traitement", "Dr. Bob", "2000-01-01", "2000-01-02"
        );
        mh.setId(7);

        String s = mh.toString();
        assertAll(
            () -> assertTrue(s.contains("Diagnostic")),
            () -> assertTrue(s.contains("Traitement")),
            () -> assertTrue(s.contains("Dr. Bob")),
            () -> assertTrue(s.contains("2000-01-01")),
            () -> assertTrue(s.contains("2000-01-02"))
        );
    }
}
