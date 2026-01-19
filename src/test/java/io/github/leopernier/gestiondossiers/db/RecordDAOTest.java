package io.github.leopernier.gestiondossiers.db;

import org.junit.jupiter.api.*;
import io.github.leopernier.gestiondossiers.model.MedicalHistory;
import io.github.leopernier.gestiondossiers.model.MedicalRecord;
import io.github.leopernier.gestiondossiers.model.MedicalVisit;

import java.nio.file.*;
import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d’intégration pour RecordDAO
 * 
 * Ces tests utilisent une base SQLite locale (fichier gestiondossiers.db) initialisée
 * avant chaque test, avec un schéma minimal correspondant aux besoins de RecordDAO
 * 
 * L’objectif est de valider:
 * - L’ajout, la modification et la suppression de dossiers médicaux
 * - Le chargement correct des antécédents et visites (collections imbriquées)
 * - La logique d’archivage et de restauration
 * - Les mises à jour ciblées de champs spécifiques
 */
class RecordDAOTest {

    private static final Path      DB_FILE = Paths.get("gestiondossiers.db");
    private final        RecordDAO dao     = new RecordDAO();

    /**
     * Réinitialise complètement la base SQLite avant chaque test.
     * 
     * Supprime le fichier existant, recrée la connexion et exécute le SQL de création des tables
     */
    @BeforeEach
    void setupDb() throws Exception {
        DatabaseConnection.close();
        Files.deleteIfExists(DB_FILE);

        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement()) {

            s.execute("""
                CREATE TABLE dossier_medical(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom TEXT NOT NULL, prenom TEXT NOT NULL,
                    date_naissance TEXT NOT NULL, genre TEXT NOT NULL,
                    parents_connu TEXT, ville_naissance TEXT,
                    adresse TEXT, telephone TEXT, courriel TEXT,
                    numero_assurance_maladie TEXT NOT NULL UNIQUE
                );
            """);

            s.execute("""
                CREATE TABLE archive_dossier(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom TEXT NOT NULL, prenom TEXT NOT NULL,
                    date_naissance TEXT, genre TEXT,
                    parents_connu TEXT, ville_naissance TEXT,
                    adresse TEXT, telephone TEXT, courriel TEXT,
                    numero_assurance_maladie TEXT NOT NULL,
                    date_archive TEXT NOT NULL
                );
            """);

            s.execute("""
                CREATE TABLE antecedent(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    dossier_id INTEGER NOT NULL,
                    diagnostic TEXT, traitement TEXT, medecin TEXT,
                    date_debut TEXT, date_fin TEXT,
                    FOREIGN KEY(dossier_id) REFERENCES dossier_medical(id)
                );
            """);

            s.execute("""
                CREATE TABLE archive_antecedent(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    dossier_id INTEGER NOT NULL,
                    diagnostic TEXT, traitement TEXT, medecin TEXT,
                    date_debut TEXT, date_fin TEXT,
                    date_archive TEXT NOT NULL,
                    FOREIGN KEY(dossier_id) REFERENCES dossier_medical(id)
                );
            """);

            s.execute("""
                CREATE TABLE visite(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    dossier_id INTEGER NOT NULL,
                    etablissement TEXT, medecin TEXT,
                    date_visite TEXT NOT NULL,
                    diagnostic TEXT, traitement TEXT,
                    resume TEXT, notes TEXT,
                    FOREIGN KEY(dossier_id) REFERENCES dossier_medical(id)
                );
            """);

            s.execute("""
                CREATE TABLE archive_visite(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    dossier_id INTEGER NOT NULL,
                    etablissement TEXT, medecin TEXT,
                    date_visite TEXT, diagnostic TEXT, traitement TEXT,
                    resume TEXT, notes TEXT,
                    date_archive TEXT NOT NULL,
                    FOREIGN KEY(dossier_id) REFERENCES dossier_medical(id)
                );
            """);
        }
    }

    /**
     * Ferme la connexion DB après chaque test.
     */
    @AfterEach
    void tearDown() {
        DatabaseConnection.close();
    }

    /**
     * Crée un dossier médical minimal pour usage dans les tests.
     *
     * @param  nam           Numéro d’assurance maladie unique
     * @return MedicalRecord Prêt à insérer
     */
    private MedicalRecord newRecord(String nam) {
        MedicalRecord mr = new MedicalRecord();
        mr.setName("Brown");
        mr.setFirstName("Bob");
        mr.setDateOfBirth("2000-01-01");
        mr.setGender("M");
        mr.setKnownParents("Max");
        mr.setCityOfBirth("City");
        mr.setAddress("123 Rue Test");
        mr.setTelephone("514-567-1234");
        mr.setEmail("a@gmail.com");
        mr.setNAM(nam);
        return mr;
    }

    /**
     * Vérifie que addMedicalRecord ajoute bien un dossier
     * et que getDossierParNumeroAssurance recharge aussi ses collections imbriquées
     * (antécédents et visites).
     */
    @Test
    void add_and_getByNAM_loadsNestedCollections() throws Exception {
        MedicalRecord mr = newRecord("NAM000000");
        assertTrue(dao.addMedicalRecord(mr));
        assertTrue(mr.getId() > 0, "ID should be set from generated keys");

        try (Connection c = DatabaseConnection.getConnection();
            PreparedStatement pa = c.prepareStatement(
                "INSERT INTO antecedent(dossier_id, diagnostic, traitement, medecin, date_debut, date_fin) VALUES(?,?,?,?,?,?)");
            PreparedStatement pv = c.prepareStatement(
                "INSERT INTO visite(dossier_id, etablissement, medecin, date_visite, diagnostic, traitement, resume, notes) VALUES(?,?,?,?,?,?,?,?)")) {
            pa.setInt(1, mr.getId());
            pa.setString(2, "Diagnostic");
            pa.setString(3, "Traitement");
            pa.setString(4, "Dr. Bob");
            pa.setString(5, "2000-01-01");
            pa.setString(6, "2000-01-02");
            pa.executeUpdate();

            pv.setInt(1, mr.getId());
            pv.setString(2, "Hopital");
            pv.setString(3, "Dr. Bob");
            pv.setString(4, "2000-01-01");
            pv.setString(5, "Diagnostic");
            pv.setString(6, "Traitement");
            pv.setString(7, "Resume");
            pv.setString(8, "Notes");
            pv.executeUpdate();
        }

        MedicalRecord loaded = dao.getDossierParNumeroAssurance("NAM000000");
        assertNotNull(loaded);
        assertEquals("Brown", loaded.getName());
        assertEquals(1, loaded.getMedicalHistory().size());
        assertEquals(1, loaded.getMedicalVisit().size());
    }

    /**
     * Vérifie que modifyMedicalRecord archive bien la version précédente
     * et met à jour la version courante.
     */
    @Test
    void modifyMedicalRecord_archivesAndUpdates() throws Exception {
        MedicalRecord mr = newRecord("NAM000001");
        assertTrue(dao.addMedicalRecord(mr));

        mr.setAddress("456 Rue Test");
        mr.setTelephone("438-567-1234");
        assertTrue(dao.modifyMedicalRecord(mr));

        List<MedicalRecord> hist = dao.getHistory("NAM000001");
        assertFalse(hist.isEmpty(), "L'archive devrait contenir la version precedente");

        MedicalRecord cur = dao.getDossierParNumeroAssurance("NAM000001");
        assertEquals("456 Rue Test", cur.getAddress());
        assertEquals("438-567-1234", cur.getTelephone());
    }

    /**
     * Teste le cycle complet ajout -> modification -> suppression d’un antécédent médical,
     * et vérifie que les données sont archivées comme prévu
     */
    @Test
    void add_modify_delete_MedicalHistory_archiveFlow() throws Exception {
        MedicalRecord mr = newRecord("NAM000002");
        assertTrue(dao.addMedicalRecord(mr));

        MedicalHistory mh = new MedicalHistory("Diagnostic", "Traitement", "Dr. Bob", "2000-01-03", "2000-01-04");
        assertTrue(dao.addMedicalHistory(mr.getId(), mh));
        assertTrue(mh.getId() > 0);

        mh.setTreatment("Traitement2");
        assertTrue(dao.modifyMedicalHistory(mh));

        assertTrue(dao.deleteMedicalHistory(mh.getId()));
        try (Connection c = DatabaseConnection.getConnection();
            PreparedStatement q = c.prepareStatement("SELECT COUNT(1) FROM antecedent WHERE dossier_id = ?")) {
            q.setInt(1, mr.getId());
            try (ResultSet rs = q.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt(1));
            }
        }
        try (Connection c = DatabaseConnection.getConnection();
            PreparedStatement q = c.prepareStatement("SELECT COUNT(1) FROM archive_antecedent WHERE dossier_id = ?")) {
            q.setInt(1, mr.getId());
            try (ResultSet rs = q.executeQuery()) {
                assertTrue(rs.next());
                assertTrue(rs.getInt(1) >= 1);
            }
        }
    }

    /**
     * Teste le cycle complet ajout -> modification -> suppression d’une visite médicale.
     */
    @Test
    void add_modify_delete_MedicalVisit_archiveFlow() throws Exception {
        MedicalRecord mr = newRecord("NAM000003");
        assertTrue(dao.addMedicalRecord(mr));

        MedicalVisit mv = new MedicalVisit("Hopital", "Dr. Bob", "2000-01-01", "Diagnostic", "Traitement", "Resume", "Notes");
        assertTrue(dao.addMedicalVisit(mr.getId(), mv));
        assertTrue(mv.getId() > 0);

        mv.setTreatment("Traitement2");
        mv.setVisitSummary("Resume2");
        assertTrue(dao.modifyMedicalVisit(mv));

        assertTrue(dao.deleteMedicalVisit(mv.getId()));

        try (Connection c = DatabaseConnection.getConnection();
            PreparedStatement q = c.prepareStatement("SELECT COUNT(1) FROM visite WHERE dossier_id = ?")) {
            q.setInt(1, mr.getId());
            try (ResultSet rs = q.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt(1));
            }
        }
    }

    /**
     * Vérifie que restoreLastArchive restaure la dernière version archivée
     * et supprime ce snapshot de l’archive.
     */
    @Test
    void restoreLastArchive_restoresAndClearsThatArchiveSnapshot() throws Exception {
        MedicalRecord mr = newRecord("NAM000004");
        assertTrue(dao.addMedicalRecord(mr));

        assertTrue(dao.addMedicalHistory(mr.getId(),
            new MedicalHistory("Diagnostic", "Traitement", "Dr. Bob", "2000-01-01", "2000-01-02")));
        assertTrue(dao.addMedicalVisit(mr.getId(),
            new MedicalVisit("Hopital", "Dr. Bob", "2000-01-01", "Diagnostic", "Traitement", "Resume", "Notes")));

        mr.setAddress("789 Rue Test");
        assertTrue(dao.modifyMedicalRecord(mr));

        int before;
        try (Connection c = DatabaseConnection.getConnection();
            PreparedStatement q = c.prepareStatement(
                "SELECT COUNT(1) FROM archive_dossier WHERE numero_assurance_maladie = ?")) {
            q.setString(1, "NAM000004");
            try (ResultSet rs = q.executeQuery()) { rs.next(); before = rs.getInt(1); }
        }

        assertTrue(dao.restoreLastArchive("NAM000004"));

        int after;
        try (Connection c = DatabaseConnection.getConnection();
            PreparedStatement q = c.prepareStatement(
                "SELECT COUNT(1) FROM archive_dossier WHERE numero_assurance_maladie = ?")) {
            q.setString(1, "NAM000004");
            try (ResultSet rs = q.executeQuery()) { rs.next(); after = rs.getInt(1); }
        }
        assertEquals(before - 1, after, "La restauration doit supprimer exactement le dernier");

        MedicalRecord current = dao.getDossierParNumeroAssurance("NAM000004");
        assertNotEquals("789 Rue Test", current.getAddress());
    }

    /**
     * Vérifie que updateDossierField met à jour un champ arbitraire
     * via une requête paramétrée pour éviter l’injection SQL.
     */
    @Test
    void updateDossierField_updatesArbitraryColumnSafelyBound() throws Exception {
        MedicalRecord mr = newRecord("NAM000005");
        assertTrue(dao.addMedicalRecord(mr));

        assertTrue(dao.updateDossierField("NAM000005", "adresse", "789 Rue Test"));

        MedicalRecord cur = dao.getDossierParNumeroAssurance("NAM000005");
        assertEquals("789 Rue Test", cur.getAddress());
    }

    /**
     * Vérifie que getAllDossiers retourne tous les dossiers
     * et que leurs collections imbriquées sont chargées.
     */
    @Test
    void getAllDossiers_returnsAll_withChildrenLoaded() throws Exception {
        MedicalRecord a = newRecord("NAM000006");
        MedicalRecord b = newRecord("NAM000007");
        assertTrue(dao.addMedicalRecord(a));
        assertTrue(dao.addMedicalRecord(b));

        assertTrue(dao.addMedicalHistory(b.getId(),
            new MedicalHistory("Diagnostic", "Traitement", "Dr. Bob", "2000-01-01", "2000-01-02")));

        List<MedicalRecord> all = dao.getAllDossiers();
        assertEquals(2, all.size());

        MedicalRecord loadedB = dao.getDossierParNumeroAssurance("NAM000007");
        assertNotNull(loadedB);
        assertEquals(1, loadedB.getMedicalHistory().size());
    }
}

// Wow, tu as trouvé un commentaire top secret, tu gagnes 10 points!
