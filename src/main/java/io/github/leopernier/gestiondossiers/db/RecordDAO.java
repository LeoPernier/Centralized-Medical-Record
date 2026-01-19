package io.github.leopernier.gestiondossiers.db;

import io.github.leopernier.gestiondossiers.model.MedicalRecord;
import io.github.leopernier.gestiondossiers.model.MedicalHistory;
import io.github.leopernier.gestiondossiers.model.MedicalVisit;

import java.sql.*;
import java.util.*;

/**
 * DAO (Data Access Object) pour la gestion des dossiers médicaux.
 * Fournit toutes les opérations CRUD et les mécanismes d'archivage/restauration.
 */
public class RecordDAO {

    private static final Set<String> ALLOWED_DOSSIER_COLUMNS = new HashSet<>(Arrays.asList(
        "nom", "prenom", "date_naissance", "genre",
        "adresse", "telephone", "courriel",
        "numero_assurance_maladie",
        "parents_connu", "ville_naissance"
    ));

    /**
     * Récupère tous les dossiers médicaux avec leurs antécédents et visites.
     *
     * @return              Liste de tous les dossiers médicaux.
     * @throws SQLException Si une erreur survient lors de la requête.
     */
    public List<MedicalRecord> getAllDossiers() throws SQLException {
        List<MedicalRecord> dossiers = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs   = stmt.executeQuery("SELECT * FROM dossier_medical")) {
            while (rs.next()) {
                MedicalRecord d = chargerDossierDepuisResultSet(rs, conn);
                dossiers.add(d);
            }
        }
        return dossiers;
    }

    /**
     * Archive un dossier complet (dossier, antécédents, visites) dans les tables d'historique.
     *
     * @param dossier       dossier médical à archiver
     * @param conn          connexion SQL active
     * @throws SQLException si une erreur survient lors de l'archivage
     */
    public void archiverDossier(MedicalRecord dossier, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO archive_dossier (numero_assurance_maladie, nom, prenom, date_naissance, genre, adresse, telephone, courriel, date_archive) " +
            "VALUES (?,?,?,?,?,?,?,?,CURRENT_TIMESTAMP)")) {

            ps.setString(1, dossier.getNAM());
            ps.setString(2, dossier.getName());
            ps.setString(3, dossier.getFirstName());
            ps.setString(4, dossier.getDateOfBirth());
            ps.setString(5, dossier.getGender());
            ps.setString(6, dossier.getAddress());
            ps.setString(7, dossier.getTelephone());
            ps.setString(8, dossier.getEmail());
            ps.executeUpdate();
        }

        try (PreparedStatement psA = conn.prepareStatement(
            "INSERT INTO archive_antecedent (dossier_id, diagnostic, traitement, date_debut, date_fin, medecin, date_archive) " +
            "SELECT dossier_id, diagnostic, traitement, date_debut, date_fin, medecin, CURRENT_TIMESTAMP " +
            "FROM antecedent WHERE dossier_id = ?")) {

            psA.setInt(1, dossier.getId());
            psA.executeUpdate();
        }

        try (PreparedStatement psV = conn.prepareStatement(
            "INSERT INTO archive_visite (dossier_id, date_visite, etablissement, diagnostic, traitement, resume, notes, medecin, date_archive) " +
            "SELECT dossier_id, date_visite, etablissement, diagnostic, traitement, resume, notes, medecin, CURRENT_TIMESTAMP " +
            "FROM visite WHERE dossier_id = ?")) {

            psV.setInt(1, dossier.getId());
            psV.executeUpdate();
        }
    }

    /**
     * Récupère l'historique d'un dossier par son NAM.
     *
     * @param NAM           numéro d'assurance maladie
     * @return              liste des versions archivées
     * @throws SQLException si une erreur survient lors de la requête.
     */
    public List<MedicalRecord> getHistory(String NAM) throws SQLException {
        List<MedicalRecord> archives = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM archive_dossier WHERE numero_assurance_maladie = ? ORDER BY date_archive DESC")) {
            ps.setString(1, NAM);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MedicalRecord archive = new MedicalRecord();
                    archive.setId(getIdByNam(NAM, conn));
                    archive.setName(rs.getString("nom"));
                    archive.setFirstName(rs.getString("prenom"));
                    archive.setNAM(rs.getString("numero_assurance_maladie"));
                    archive.setDateOfBirth(rs.getString("date_naissance"));
                    archive.setGender(rs.getString("genre"));
                    archive.setAddress(rs.getString("adresse"));
                    archive.setTelephone(rs.getString("telephone"));
                    archive.setEmail(rs.getString("courriel"));
                    archive.setArchiveDate(rs.getString("date_archive"));
                    archives.add(archive);
                }
            }
        }
        return archives;
    }

    /**
     * Récupère un dossier par son NAM.
     *
     * @param  nam          numéro d'assurance maladie
     * @return              le dossier médical correspondant, ou null si introuvable
     * @throws SQLException si une erreur survient
     */
    public MedicalRecord getDossierParNumeroAssurance(String nam) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return getDossierParNumeroAssurance(nam, conn);
        }
    }

    /**
     * Récupère un dossier médical par NAM avec connexion fournie.
     *
     * @param  nam          numéro d'assurance maladie
     * @param  conn         connexion JDBC
     * @return              le dossier, ou null si introuvable
     * @throws SQLException si erreur SQL
     */
    private MedicalRecord getDossierParNumeroAssurance(String nam, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT * FROM dossier_medical WHERE numero_assurance_maladie = ?")) {

            ps.setString(1, nam);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? chargerDossierDepuisResultSet(rs, conn) : null;
            }
        }
    }

    /**
     * Récupère un dossier par son ID.
     *
     * @param  id           identifiant unique du dossier
     * @param  conn         connexion JDBC
     * @return              le dossier correspondant, ou null si introuvable
     * @throws SQLException si erreur SQL
     */
    private MedicalRecord getDossierById(int id, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT * FROM dossier_medical WHERE id = ?")) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? chargerDossierDepuisResultSet(rs, conn) : null;
            }
        }
    }

    /**
     * Construit un objet MedicalRecord à partir d'un ResultSet
     * et charge ses antécédents et visites associés.
     *
     * @param  rs           result set positionné sur la ligne du dossier
     * @param  conn         connexion JDBC
     * @return              dossier médical complet
     * @throws SQLException si erreur SQL
     */
    private MedicalRecord chargerDossierDepuisResultSet(ResultSet rs, Connection conn) throws SQLException {
        MedicalRecord dossier = new MedicalRecord();
        dossier.setId(rs.getInt("id"));
        dossier.setName(rs.getString("nom"));
        dossier.setFirstName(rs.getString("prenom"));
        dossier.setNAM(rs.getString("numero_assurance_maladie"));
        dossier.setDateOfBirth(rs.getString("date_naissance"));
        dossier.setGender(rs.getString("genre"));
        dossier.setAddress(rs.getString("adresse"));
        dossier.setTelephone(rs.getString("telephone"));
        dossier.setEmail(rs.getString("courriel"));

        dossier.setMedicalHistory(getAntecedentsPourDossier(dossier.getId(), conn));
        dossier.setMedicalVisit(getVisitesPourDossier(dossier.getId(), conn));

        return dossier;
    }

    /**
     * Récupère tous les antécédents pour un dossier donné.
     *
     * @param  dossierId    identifiant du dossier médical.
     * @param  conn         connexion JDBC.
     * @return              liste des antécédents.
     * @throws SQLException si erreur SQL.
     */
    private List<MedicalHistory> getAntecedentsPourDossier(int dossierId, Connection conn) throws SQLException {
        List<MedicalHistory> antecedents = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT * FROM antecedent WHERE dossier_id = ?")) {

            ps.setInt(1, dossierId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MedicalHistory a = new MedicalHistory();
                    a.setId(rs.getInt("id"));
                    a.setDiagnostic(rs.getString("diagnostic"));
                    a.setTreatment(rs.getString("traitement"));
                    a.setStartDate(rs.getString("date_debut"));
                    a.setEndDate(rs.getString("date_fin"));
                    a.setDoctor(rs.getString("medecin"));
                    antecedents.add(a);
                }
            }
        }
        return antecedents;
    }

    /**
     * Récupère toutes les visites pour un dossier donné.
     *
     * @param  dossierId    identifiant du dossier médical
     * @param  conn         connexion JDBC
     * @return              liste des visites
     * @throws SQLException si erreur SQL
     */
    private List<MedicalVisit> getVisitesPourDossier(int dossierId, Connection conn) throws SQLException {
        List<MedicalVisit> visites = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM visite WHERE dossier_id = ?")) {
            ps.setInt(1, dossierId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MedicalVisit v = new MedicalVisit();
                    v.setId(rs.getInt("id"));
                    v.setVisitDate(rs.getString("date_visite"));
                    v.setEstablishment(rs.getString("etablissement"));
                    v.setDiagnostic(rs.getString("diagnostic"));
                    v.setTreatment(rs.getString("traitement"));
                    v.setVisitSummary(rs.getString("resume"));
                    v.setNotes(rs.getString("notes"));
                    v.setDoctor(rs.getString("medecin"));
                    visites.add(v);
                }
            }
        }
        return visites;
    }

    /**
     * Récupère l'ID interne d'un dossier à partir de son NAM.
     *
     * @param  nam          numéro d'assurance maladie
     * @param  conn         connexion JDBC
     * @return              identifiant interne, ou 0 si non trouvé.
     * @throws SQLException si erreur SQL
     */
    private int getIdByNam(String nam, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT id FROM dossier_medical WHERE numero_assurance_maladie = ?")) {

            ps.setString(1, nam);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : 0;
            }
        }
    }

    //------------------
    // Dossier Médical
    //------------------

    /**
     * Met à jour les informations principales d'un dossier médical existant.
     *
     * @param  mr           L'objet MedicalRecord contenant les nouvelles informations à enregistrer.
     * @return              true si la mise à jour a été effectuée avec succès, sinon false
     * @throws SQLException si une erreur survient lors de l'accès à la base de données.
     */
    public boolean modifyMedicalRecord(MedicalRecord mr) throws SQLException {
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            MedicalRecord courant = getDossierById(mr.getId(), conn);
            if (courant == null)
                throw new SQLException("Dossier introuvable");

            archiverDossier(courant, conn);

            String sql =
                "UPDATE dossier_medical " +
                "SET nom = ?, prenom = ?, date_naissance = ?, genre = ?, " +
                "    adresse = ?, telephone = ?, courriel = ?, numero_assurance_maladie = ? " +
                "WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, mr.getName());
                ps.setString(2, mr.getFirstName());
                ps.setString(3, mr.getDateOfBirth());
                ps.setString(4, mr.getGender());
                ps.setString(5, mr.getAddress());
                ps.setString(6, mr.getTelephone());
                ps.setString(7, mr.getEmail());
                ps.setString(8, mr.getNAM());
                ps.setInt   (9, mr.getId());
                boolean ok = ps.executeUpdate() > 0;
                conn.commit();
                return ok;
            }
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw e;
        } finally {
            try {
                conn.setAutoCommit(previous);
            } catch (SQLException ignored) {}
        }
    }

    //--------------------
    // Antécédent Médical
    //--------------------

    /**
     * Ajoute un antécédent médical à un dossier existant.
     *
     * @param  dossierId    L'identifiant du dossier médical auquel l'antécédent est associé.
     * @param  mh           L'objet MedicalHistory contenant les informations à insérer.
     * @return              true si l'ajout a été effectué avec succès, sinon false.
     * @throws SQLException si une erreur survient lors de l'accès à la base de données.
     */
    public boolean addMedicalHistory(int dossierId, MedicalHistory mh) throws SQLException {
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            MedicalRecord courant = getDossierById(dossierId, conn);
            if (courant == null)
                throw new SQLException("Dossier introuvable");
            archiverDossier(courant, conn);

            String sql =
                "INSERT INTO antecedent " +
                "(dossier_id, diagnostic, traitement, date_debut, date_fin, medecin) " +
                "VALUES (?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt   (1, dossierId);
                ps.setString(2, mh.getDiagnostic());
                ps.setString(3, mh.getTreatment());
                ps.setString(4, mh.getStartDate());
                ps.setString(5, mh.getEndDate());
                ps.setString(6, mh.getDoctor());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next())
                        mh.setId(keys.getInt(1));
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw e;
        } finally {
            try {
                conn.setAutoCommit(previous);
            } catch (SQLException ignored) {}
        }
    }

    /**
     * Modifie un antécédent médical existant.
     *
     * @param  md           L'objet MedicalHistory contenant les nouvelles données à enregistrer.
     * @return              True si la modification a été effectuée avec succès, sinon false.
     * @throws SQLException si une erreur survient lors de l'accès à la base de données.
     */
    public boolean modifyMedicalHistory(MedicalHistory md) throws SQLException {
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            int dossierId;
            try (PreparedStatement q = conn.prepareStatement(
                "SELECT dossier_id FROM antecedent WHERE id = ?")) {

                q.setInt(1, md.getId());
                try (ResultSet rs = q.executeQuery()) {
                    if (!rs.next())
                        throw new SQLException("Antécédent introuvable");
                    dossierId = rs.getInt("dossier_id");
                }
            }

            MedicalRecord courant = getDossierById(dossierId, conn);
            archiverDossier(courant, conn);

            String sql =
                "UPDATE antecedent " +
                "SET diagnostic = ?, traitement = ?, date_debut = ?, date_fin = ?, medecin = ? " +
                "WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, md.getDiagnostic());
                ps.setString(2, md.getTreatment());
                ps.setString(3, md.getStartDate());
                ps.setString(4, md.getEndDate());
                ps.setString(5, md.getDoctor());
                ps.setInt   (6, md.getId());
                boolean ok = ps.executeUpdate() > 0;
                conn.commit();
                return ok;
            }
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw e;
        } finally {
            try {
                conn.setAutoCommit(previous);
            } catch (SQLException ignored) {}
        }
    }

    /**
     * Supprime un antécédent médical existant.
     *
     * @param  id           L'identifiant unique de l'antécédent médical à supprimer
     * @return              True si la suppression a été effectuée avec succès, sinon false
     * @throws SQLException Ti une erreur survient lors de l'accès à la base de données
     */
    public boolean deleteMedicalHistory(int id) throws SQLException {
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            int dossierId;
            try (PreparedStatement q = conn.prepareStatement(
                "SELECT dossier_id FROM antecedent WHERE id = ?")) {

                q.setInt(1, id);
                try (ResultSet rs = q.executeQuery()) {
                    if (!rs.next())
                        throw new SQLException("Antécédent introuvable");
                    dossierId = rs.getInt("dossier_id");
                }
            }

            MedicalRecord courant = getDossierById(dossierId, conn);
            archiverDossier(courant, conn);

            try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM antecedent WHERE id = ?")) {

                ps.setInt(1, id);
                ps.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw e;
        } finally {
            try {
                conn.setAutoCommit(previous);
            } catch (SQLException ignored) {}
        }
    }

    //-----------------
    // Visite Médicale
    //-----------------

    /**
     * Ajoute une visite médicale à un dossier existant.
     *
     * @param  dossierId    L'identifiant du dossier médical concerné.
     * @param  mv           L'objet MedicalVisit contenant les informations de la visite
     * @return              true si l'ajout a été effectué avec succès, sinon false
     * @throws SQLException si une erreur survient lors de l'accès à la base de données.
     */
    public boolean addMedicalVisit(int dossierId, MedicalVisit mv) throws SQLException {
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            MedicalRecord courant = getDossierById(dossierId, conn);
            if (courant == null)
                throw new SQLException("Dossier introuvable");
            archiverDossier(courant, conn);

            String sql =
                "INSERT INTO visite " +
                "(dossier_id, date_visite, etablissement, diagnostic, traitement, resume, notes, medecin) " +
                "VALUES (?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt   (1, dossierId);
                ps.setString(2, mv.getVisitDate());
                ps.setString(3, mv.getEstablishment());
                ps.setString(4, mv.getDiagnostic());
                ps.setString(5, mv.getTreatment());
                ps.setString(6, mv.getVisitSummary());
                ps.setString(7, mv.getNotes());
                ps.setString(8, mv.getDoctor());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next())
                        mv.setId(keys.getInt(1));
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw e;
        } finally {
            try {
                conn.setAutoCommit(previous);
            } catch (SQLException ignored) {}
        }
    }

    /**
     * Modifie une visite médicale existante.
     *
     * @param mv            L'objet MedicalVisit contenant les nouvelles informations.
     * @return              True si la modification a été effectuée avec succès, sinon false.
     * @throws SQLException si une erreur survient lors de l'accès à la base de données.
     */
    public boolean modifyMedicalVisit(MedicalVisit mv) throws SQLException {
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            int dossierId;
            try (PreparedStatement q = conn.prepareStatement(
                "SELECT dossier_id FROM visite WHERE id = ?")) {

                q.setInt(1, mv.getId());
                try (ResultSet rs = q.executeQuery()) {
                    if (!rs.next())
                        throw new SQLException("Visite introuvable");
                    dossierId = rs.getInt("dossier_id");
                }
            }

            MedicalRecord courant = getDossierById(dossierId, conn);
            archiverDossier(courant, conn);

            String sql =
                "UPDATE visite " +
                "SET date_visite = ?, etablissement = ?, diagnostic = ?, traitement = ?, resume = ?, notes = ?, medecin = ? " +
                "WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, mv.getVisitDate());
                ps.setString(2, mv.getEstablishment());
                ps.setString(3, mv.getDiagnostic());
                ps.setString(4, mv.getTreatment());
                ps.setString(5, mv.getVisitSummary());
                ps.setString(6, mv.getNotes());
                ps.setString(7, mv.getDoctor());
                ps.setInt   (8, mv.getId());
                boolean ok = ps.executeUpdate() > 0;
                conn.commit();
                return ok;
            }
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw e;
        } finally {
            try {
                conn.setAutoCommit(previous);
            } catch (SQLException ignored) {}
        }
    }

    /**
     * Supprime une visite médicale existante.
     *
     * @param  id           L'identifiant unique de la visite médicale à supprimer.
     * @return              True si la suppression a été effectuée avec succès, sinon fales.
     * @throws SQLException Si une erreur survient lors de l'accès à la base de données.
     */
    public boolean deleteMedicalVisit(int id) throws SQLException {
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            int dossierId;
            try (PreparedStatement q = conn.prepareStatement(
                "SELECT dossier_id FROM visite WHERE id = ?")) {

                q.setInt(1, id);
                try (ResultSet rs = q.executeQuery()) {
                    if (!rs.next())
                        throw new SQLException("Visite introuvable");
                    dossierId = rs.getInt("dossier_id");
                }
            }

            MedicalRecord courant = getDossierById(dossierId, conn);
            archiverDossier(courant, conn);

            try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM visite WHERE id = ?")) {

                ps.setInt(1, id);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw e;
        } finally {
            try {
                conn.setAutoCommit(previous);
            } catch (SQLException ignored) {}
        }
    }

    //----------------------
    // Restaurer le dossier
    //----------------------

    /**
     * Restaure la dernière version archivée d'un dossier médical identifié par son numéro d'assurance maladie.
     * Cette opération supprime les antécédents et visites actuels pour les remplacer par ceux de l'archive.
     *
     * @param  NAM          Le numéro d'assurance maladie du patient.
     * @return              true si la restauration a été effectuée avec succès, sinon false
     * @throws SQLException si une erreur survient lors de l'accès ou de la mise à jour de la base de données.
     */
    public boolean restoreLastArchive(String NAM) throws SQLException {
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();
        Integer    archId   = null;
        String     dateArc  = null;

        try {
            conn.setAutoCommit(false);

            String sqlDossier =
                "SELECT id, date_archive, nom, prenom, date_naissance, genre, adresse, telephone, courriel " +
                "FROM archive_dossier " +
                "WHERE numero_assurance_maladie = ? " +
                "ORDER BY date_archive DESC, id DESC " +
                "LIMIT 1";

            try (PreparedStatement ps = conn.prepareStatement(sqlDossier)) {
                ps.setString(1, NAM);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    archId  = rs.getInt("id");
                    dateArc = rs.getString("date_archive");

                    try (PreparedStatement upd = conn.prepareStatement(
                        "UPDATE dossier_medical " +
                        "SET nom=?, prenom=?, date_naissance=?, genre=?, adresse=?, telephone=?, courriel=? " +
                        "WHERE numero_assurance_maladie=?")) {

                        upd.setString(1, rs.getString("nom"));
                        upd.setString(2, rs.getString("prenom"));
                        upd.setString(3, rs.getString("date_naissance"));
                        upd.setString(4, rs.getString("genre"));
                        upd.setString(5, rs.getString("adresse"));
                        upd.setString(6, rs.getString("telephone"));
                        upd.setString(7, rs.getString("courriel"));
                        upd.setString(8, NAM);
                        upd.executeUpdate();
                    }
                }
            }

            int dossierId = getIdByNam(NAM, conn);

            try (PreparedStatement delAnt = conn.prepareStatement(
                "DELETE FROM antecedent WHERE dossier_id=?")) {

                delAnt.setInt(1, dossierId);
                delAnt.executeUpdate();
            }

            try (PreparedStatement delVis = conn.prepareStatement(
                "DELETE FROM visite WHERE dossier_id=?")) {

                delVis.setInt(1, dossierId);
                delVis.executeUpdate();
            }

            try (PreparedStatement psA = conn.prepareStatement(
                "INSERT INTO antecedent (dossier_id, diagnostic, traitement, date_debut, date_fin, medecin) " +
                "SELECT dossier_id, diagnostic, traitement, date_debut, date_fin, medecin " +
                "FROM archive_antecedent WHERE dossier_id=? AND date_archive=?")) {

                psA.setInt(1, dossierId);
                psA.setString(2, dateArc);
                psA.executeUpdate();
            }

            try (PreparedStatement psV = conn.prepareStatement(
                "INSERT INTO visite (dossier_id, date_visite, etablissement, diagnostic, traitement, resume, notes, medecin) " +
                "SELECT dossier_id, date_visite, etablissement, diagnostic, traitement, resume, notes, medecin " +
                "FROM archive_visite WHERE dossier_id=? AND date_archive=?")) {

                psV.setInt(1, dossierId);
                psV.setString(2, dateArc);
                psV.executeUpdate();
            }

            try (PreparedStatement delA = conn.prepareStatement(
                "DELETE FROM archive_antecedent WHERE dossier_id=? AND date_archive=?")) {

                delA.setInt(1, dossierId);
                delA.setString(2, dateArc);
                delA.executeUpdate();
            }

            try (PreparedStatement delV = conn.prepareStatement(
                "DELETE FROM archive_visite WHERE dossier_id=? AND date_archive=?")) {

                delV.setInt(1, dossierId);
                delV.setString(2, dateArc);
                delV.executeUpdate();
            }

            try (PreparedStatement delD = conn.prepareStatement(
                "DELETE FROM archive_dossier WHERE id=?")) {

                delD.setInt(1, archId);
                delD.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw e;
        } finally {
            try {
                conn.setAutoCommit(previous);
            } catch (SQLException ignored) {}
        }
    }

    /**
     * Reconstruit un dossier médical tel qu'il était à une date donnée à partir des archives.
     *
     * @param  NAM  Le numéro d'assurance maladie du patient.
     * @param  date La date limite (inclusivement) à laquelle le dossier doit être reconstruit, au format attendu par la base.
     * @return Un objet MedicalRecord reconstruit avec ses antécédents et visites correspondants,
     *         ou null si aucune archive ne correspond.
     */
    public MedicalRecord reconstructRecordAtDate(String NAM, String date) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            MedicalRecord dossier = null;
            String sql = "SELECT * FROM archive_dossier WHERE numero_assurance_maladie=? AND date_archive<=? " +
                "ORDER BY date_archive DESC LIMIT 1";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, NAM);
                ps.setString(2, date);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next())
                        return null;
                    dossier = new MedicalRecord();
                    dossier.setId(getIdByNam(NAM, conn));
                    dossier.setName(rs.getString("nom"));
                    dossier.setFirstName(rs.getString("prenom"));
                    dossier.setDateOfBirth(rs.getString("date_naissance"));
                    dossier.setGender(rs.getString("genre"));
                    dossier.setAddress(rs.getString("adresse"));
                    dossier.setTelephone(rs.getString("telephone"));
                    dossier.setEmail(rs.getString("courriel"));
                    dossier.setNAM(NAM);
                    dossier.setArchiveDate(rs.getString("date_archive"));
                }
            }

            int                  id    = dossier.getId();
            List<MedicalHistory> histo = new ArrayList<>();
            try (PreparedStatement psH = conn.prepareStatement(
                "SELECT * FROM archive_antecedent WHERE dossier_id=? AND date_archive=?")) {

                psH.setInt(1, id);
                psH.setString(2, dossier.getArchiveDate());
                try (ResultSet rs = psH.executeQuery()) {
                    while (rs.next()) {
                        MedicalHistory a = new MedicalHistory(
                            rs.getString("diagnostic"),
                            rs.getString("traitement"),
                            rs.getString("medecin"),
                            rs.getString("date_debut"),
                            rs.getString("date_fin")
                        );
                        histo.add(a);
                    }
                }
            }

            dossier.setMedicalHistory(histo);
            List<MedicalVisit> visites = new ArrayList<>();
            try (PreparedStatement psV = conn.prepareStatement(
                "SELECT * FROM archive_visite WHERE dossier_id=? AND date_archive=?")) {

                psV.setInt(1, id);
                psV.setString(2, dossier.getArchiveDate());
                try (ResultSet rs = psV.executeQuery()) {
                    while (rs.next()) {
                        MedicalVisit v = new MedicalVisit(
                            rs.getString("etablissement"),
                            rs.getString("medecin"),
                            rs.getString("date_visite"),
                            rs.getString("diagnostic"),
                            rs.getString("traitement"),
                            rs.getString("resume"),
                            rs.getString("notes")
                        );
                        visites.add(v);
                    }
                }
            }
            dossier.setMedicalVisit(visites);
            return dossier;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //----------------------------
    // Ajoute/Supprime un Patient
    //----------------------------

    /**
     * Ajoute un nouveau dossier médical dans la base de données.
     *
     * @param  mr           L'objet MedicalRecord contenant toutes les informations à insérer.
     * @return              True si l'ajout a été effectué avec succès, sinon false.
     * @throws SQLException Si une erreur survient lors de l'insertion dans la base.
     */
    public boolean addMedicalRecord(MedicalRecord mr) throws SQLException {
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            String sql =
                "INSERT INTO dossier_medical " +
                "(nom, prenom, date_naissance, genre, parents_connu, ville_naissance, adresse, telephone, courriel, numero_assurance_maladie) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, mr.getName());
                ps.setString(2, mr.getFirstName());
                ps.setString(3, mr.getDateOfBirth());
                ps.setString(4, mr.getGender());
                ps.setString(5, mr.getKnownParents());
                ps.setString(6, mr.getCityOfBirth());
                ps.setString(7, mr.getAddress());
                ps.setString(8, mr.getTelephone());
                ps.setString(9, mr.getEmail());
                ps.setString(10, mr.getNAM());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next())
                        mr.setId(rs.getInt(1));
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw e;
        } finally {
            try {
                conn.setAutoCommit(previous);
            } catch (SQLException ignored) {}
        }
    }

    /**
     * Supprime définitivement un dossier médical identifié par son ID.
     *
     * @param id            L'identifiant unique du dossier médical à supprimer.
     * @return              true si la suppression a été effectuée avec succès, sinon false.
     * @throws SQLException si une erreur survient lors de la suppression dans la base.
     */
    public boolean deleteMedicalRecord(int id) throws SQLException {
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();
        try (PreparedStatement ps = conn.prepareStatement(
            "DELETE FROM dossier_medical WHERE id = ?")) {

            ps.setInt(1, id);
            int updated = ps.executeUpdate();

            if (!previous)
                try {
                    conn.commit();
                } catch (SQLException ignored) {}
            return updated > 0;
        } catch (SQLException e) {
            if (!previous)
                try {
                    conn.rollback();
                } catch (SQLException ignored) {}
            throw e;
        } finally {
            if (!previous)
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {}
        }
    }

    //------
    // Util
    //------

     /**
     * Met à jour un champ spécifique d'un dossier médical identifié par son numéro d'assurance maladie.
     *
     * @param  NAM          Le numéro d'assurance maladie du patient
     * @param  field        Le nom du champ à mettre à jour (doit correspondre à un champ valide en base)
     * @param  val          La nouvelle valeur à assigner au champ
     * @return              True si la mise à jour a été effectuée avec succès, sinon false
     * @throws SQLException Si une erreur survient lors de la mise à jour
     */
    public boolean updateDossierField(String NAM, String field, String val) throws SQLException {
        if (!ALLOWED_DOSSIER_COLUMNS.contains(field))
            throw new SQLException("Colonne non autorisée: " + field);

        String     sql      = "UPDATE dossier_medical SET " + field + " = ? WHERE numero_assurance_maladie = ?";
        Connection conn     = DatabaseConnection.getConnection();
        boolean    previous = conn.getAutoCommit();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (previous) {
                ps.setString(1, val);
                ps.setString(2, NAM);
                return ps.executeUpdate() > 0;
            } else {
                conn.setAutoCommit(false);
                ps.setString(1, val);
                ps.setString(2, NAM);
                int updated = ps.executeUpdate();
                conn.commit();
                return updated > 0;
            }
        } catch (SQLException e) {
            if (!previous)
                try {
                    conn.rollback();
                } catch (SQLException ignore) {}
            throw e;
        } finally {
            if (!previous)
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignore) {}
        }
    }
}
