package io.github.leopernier.gestiondossiers.controller;

import org.junit.jupiter.api.Test;
import io.github.leopernier.gestiondossiers.db.RecordDAO;
import io.github.leopernier.gestiondossiers.model.MedicalHistory;
import io.github.leopernier.gestiondossiers.model.MedicalRecord;
import io.github.leopernier.gestiondossiers.model.MedicalVisit;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d’intégration légère pour RecordController basés sur une FakeDAO
 * Objectifs:
 * - Vérifier les chemins: Le contrôleur délègue au DAO et renvoie les valeurs attendues
 * - Vérifier la robustesse: quand le DAO lève une exception, le contrôleur
 *   renvoie des valeurs sûres (listes vides, null, false) au lieu de propager l’erreur
 * 
 * Honnêtement, je me demande si quelqu’un prend le temps de lire mes docs.
 */
class RecordControllerTest {

    /**
     * Double de test simple pour RecordDAO
     * - Si throwNow est à true, toutes les méthodes lèvent une exception simulée.
     * - Sinon, elles renvoient les collections/objets configurés dans ce double.
     */
    static class FakeDAO extends RecordDAO {
        boolean throwNow = false;

        List<MedicalRecord> patients = new ArrayList<>();
        List<MedicalRecord> history  = new ArrayList<>();
        MedicalRecord mr;

        @Override public List<MedicalRecord> getAllDossiers() throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return patients;
        }

        @Override public MedicalRecord getDossierParNumeroAssurance(String nam) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return mr;
        }

        @Override public List<MedicalRecord> getHistory(String nam) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return history;
        }

        @Override public boolean modifyMedicalRecord(MedicalRecord mr) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return true;
        }

        @Override public boolean addMedicalHistory(int dossierId, MedicalHistory md) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return true;
        }

        @Override public boolean modifyMedicalHistory(MedicalHistory md) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return true;
        }

        @Override public boolean deleteMedicalHistory(int id) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return true;
        }

        @Override public boolean addMedicalVisit(int dossierId, MedicalVisit mv) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return true;
        }

        @Override public boolean modifyMedicalVisit(MedicalVisit mv) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return true;
        }

        @Override public boolean deleteMedicalVisit(int id) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return true;
        }

        @Override public boolean restoreLastArchive(String nam) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return true;
        }

        @Override public MedicalRecord reconstructRecordAtDate(String nam, String date) {
            if (throwNow) throw new RuntimeException("Échec simulé du DAO");
            return mr;
        }

        @Override public boolean addMedicalRecord(MedicalRecord mr) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return true;
        }

        @Override public boolean deleteMedicalRecord(int id) throws SQLException {
            if (throwNow) throw new SQLException("Échec simulé du DAO");
            return true;
        }
    }

    /**
     * Construit un MedicalRecord minimalement valide pour les tests
     * 
     * @return un enregistrement pré-rempli et cohérent
     */
    private MedicalRecord sample() {
        MedicalRecord mr = new MedicalRecord();
        mr.setId(1);
        mr.setName("Brown");
        mr.setFirstName("Bob");
        mr.setDateOfBirth("2000-01-01");
        mr.setGender("M");
        mr.setKnownParents("Bob the first");
        mr.setCityOfBirth("City");
        mr.setAddress("Adresse");
        mr.setTelephone("514-567-1234");
        mr.setEmail("a@gmail.com");
        mr.setNAM("NAM000000");
        return mr;
    }

    /**
     * Vérifie que, sans avoir d'erreur DAO, le contrôleur renvoie les valeurs attendues
     * Les appels sont essentiellement pass-through!
     */
    @Test
    void happyPaths_callDAO_andReturnValues() {
        FakeDAO fakeDAO = new FakeDAO();
        fakeDAO.mr      = sample();
        fakeDAO.patients.add(sample());
        fakeDAO.history.add(sample());

        RecordController ctl = new RecordController(fakeDAO);

        assertEquals(1, ctl.getPatients().size());
        assertNotNull(ctl.showRecord("NAM000000"));
        assertEquals(1, ctl.getHistory("NAM000000").size());

        assertTrue(ctl.modifyMedicalRecord(sample()));
        assertTrue(ctl.addMedicalHistory(1, new MedicalHistory()));
        assertTrue(ctl.modifyMedicalHistory(new MedicalHistory()));
        assertTrue(ctl.deleteMedicalHistory(10));

        assertTrue(ctl.addMedicalVisit(1, new MedicalVisit()));
        assertTrue(ctl.modifyMedicalVisit(new MedicalVisit()));
        assertTrue(ctl.deleteMedicalVisit(5));

        assertTrue(ctl.cancelLastModification("NAM000000"));
        assertNotNull(ctl.reconstructRecordAtDate("NAM000000","2000-01-01"));

        assertTrue(ctl.addMedicalRecord(sample()));
        assertTrue(ctl.deleteMedicalRecord(1));
    }

    /**
     * Vérifie que, quand le DAO lève des exceptions, le contrôleur renvoie des valeurs certaines
     * (null, listes vides ou false) au lieu de propager l’erreur
     */
    @Test
    void whenDAOThrows_returnSafeDefaults() {
        FakeDAO fakeDAO      = new FakeDAO();
        fakeDAO.throwNow     = true;
        RecordController ctl = new RecordController(fakeDAO);

        assertTrue(ctl.getPatients().isEmpty());
        assertNull(ctl.showRecord("X"));
        assertTrue(ctl.getHistory("X").isEmpty());

        assertFalse(ctl.modifyMedicalRecord(sample()));
        assertFalse(ctl.addMedicalHistory(1, new MedicalHistory()));
        assertFalse(ctl.modifyMedicalHistory(new MedicalHistory()));
        assertFalse(ctl.deleteMedicalHistory(1));

        assertFalse(ctl.addMedicalVisit(1, new MedicalVisit()));
        assertFalse(ctl.modifyMedicalVisit(new MedicalVisit()));
        assertFalse(ctl.deleteMedicalVisit(1));

        assertFalse(ctl.cancelLastModification("X"));
        assertNull(ctl.reconstructRecordAtDate("X","2000-01-01"));

        assertFalse(ctl.addMedicalRecord(sample()));
        assertFalse(ctl.deleteMedicalRecord(1));
    }
}
