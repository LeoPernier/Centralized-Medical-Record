package io.github.leopernier.gestiondossiers.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitaire pour la classe MedicalVisit
 *
 * Ce test vérifie:
 * - Que le constructeur par défaut et les setters de MedicalVisit fonctionnent correctement
 * - Que le constructeur avec paramètres initialise bien tous les champs
 * - Que la méthode toString() contient bien les valeurs attendues
 */
class MedicalVisitTest {

    /**
     * Vérifie que:
     * - Le constructeur par défaut de MedicalVisit crée un objet valide
     * - Les setters permettent de définir correctement toutes les propriétés
     * - Les getters renvoient les valeurs attendues
     */
    @Test
    void defaultConstructorAndSettersWork() {
        MedicalVisit mv = new MedicalVisit();
        mv.setId(11);
        mv.setEstablishment("Hopital");
        mv.setDoctor("Dr. Bob");
        mv.setVisitDate("2000-01-01");
        mv.setDiagnostic("Diagnostic");
        mv.setTreatment("traitement");
        mv.setVisitSummary("Resume");
        mv.setNotes("Notes");

        assertAll(
            () -> assertEquals(11, mv.getId()),
            () -> assertEquals("Hopital", mv.getEstablishment()),
            () -> assertEquals("Dr. Bob", mv.getDoctor()),
            () -> assertEquals("2000-01-01", mv.getVisitDate()),
            () -> assertEquals("Diagnostic", mv.getDiagnostic()),
            () -> assertEquals("traitement", mv.getTreatment()),
            () -> assertEquals("Resume", mv.getVisitSummary()),
            () -> assertEquals("Notes", mv.getNotes())
        );
    }

    /**
     * Vérifie que:
     * - Le constructeur avec tous les paramètres initialise correctement les champs
     * - La méthode toString() contient toutes les valeurs des attributs définis
     */
    @Test
    void allArgsConstructorAndToStringContainFields() {
        MedicalVisit mv = new MedicalVisit(
            "Hopital", "Dr. Bob", "2000-01-01",
            "Diagnostic", "traitement", "Resume", "Notes"
        );
        mv.setId(3);

        String s = mv.toString();
        assertAll(
            () -> assertTrue(s.contains("Hopital")),
            () -> assertTrue(s.contains("Dr. Bob")),
            () -> assertTrue(s.contains("2000-01-01")),
            () -> assertTrue(s.contains("Diagnostic")),
            () -> assertTrue(s.contains("traitement")),
            () -> assertTrue(s.contains("Resume")),
            () -> assertTrue(s.contains("Notes"))
        );
    }
}
