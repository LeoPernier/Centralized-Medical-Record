package io.github.leopernier.gestiondossiers.controller;

import io.github.leopernier.gestiondossiers.model.MedicalHistory;
import io.github.leopernier.gestiondossiers.model.MedicalRecord;
import io.github.leopernier.gestiondossiers.model.MedicalVisit;
import io.github.leopernier.gestiondossiers.db.RecordDAO;

import java.util.List;

/**
 * Contrôleur métier intermédiaire entre l'UI et le DAO.
 * Centralise les appels au RecordDAO et gère la tolérance aux erreurs
 * en renvoyant des valeurs sûres en cas d'exception.
 */
public class RecordController {
    private final RecordDAO dao;

    //-------------
    // Constructor
    //-------------

    /**
     * Construit un contrôleur avec le DAO donné.
     *
     * @param dao instance de RecordDAO utilisée pour toutes les opérations de persistance
     */
    public RecordController(RecordDAO dao) {
        this.dao = dao;
    }

    /**
     * Récupère la liste de tous les patients.
     * En cas d'erreur, retourne une liste vide.
     *
     * @return liste immuable de dossiers patients ou liste vide si échec
     */
    public List<MedicalRecord> getPatients() {
        try {
            return dao.getAllDossiers();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * Récupère un dossier médical par NAM.
     * En cas d'erreur, retourne null.
     *
     * @param NAM numéro d'assurance maladie du patient
     * @return    dossier médical correspondant, ou null en cas d'erreur.
     */
    public MedicalRecord showRecord(String NAM) {
        try {
            return dao.getDossierParNumeroAssurance(NAM);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Récupère l'historique des versions d'un dossier par NAM.
     * En cas d'erreur, retourne une liste vide.
     *
     * @param NAM Numéro d'assurance maladie du patient
     * @return    Liste de versions archivées, ou liste vide si échec
     */
    public List<MedicalRecord> getHistory(String NAM) {
        try {
            return dao.getHistory(NAM);
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    //------------------
    // Dossier Médicale
    //------------------

    /**
     * Modifie un dossier médical.
     * En cas d'erreur, retourne false.
     *
     * @param mr dossier médical à persister
     * @return   true si la modification a réussi, false sinon.
     */
    public boolean modifyMedicalRecord(MedicalRecord mr) {
        try {
            return dao.modifyMedicalRecord(mr);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //--------------------
    // Antécédent Médical
    //--------------------

    /**
     * Ajoute un antécédent médical au dossier spécifié.
     * En cas d'erreur, retourne false.
     *
     * @param dossierId identifiant du dossier médical parent.
     * @param md        antécédent à ajouter.
     * @return          true si l'ajout a réussi, false sinon.
     */
    public boolean addMedicalHistory(int dossierId, MedicalHistory md) {
        try {
            return dao.addMedicalHistory(dossierId, md);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Modifie un antécédent médical.
     * En cas d'erreur, retourne false.
     *
     * @param md antécédent à modifier
     * @return   true si la modification a réussi, false sinon
     */
    public boolean modifyMedicalHistory(MedicalHistory md) {
        try {
            return dao.modifyMedicalHistory(md);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Supprime un antécédent médical par identifiant.
     * En cas d'erreur, retourne false.
     *
     * @param id identifiant de l'antécédent à supprimer
     * @return   true si la suppression a réussi, false sinon.
     */
    public boolean deleteMedicalHistory(int id) {
        try {
            return dao.deleteMedicalHistory(id);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //-----------------
    // Visite Médicale
    //-----------------

    /**
     * Ajoute une visite médicale au dossier spécifié.
     * En cas d'erreur, retourne false.
     *
     * @param dossierId identifiant du dossier médical parent
     * @param mv        visite médicale à ajouter
     * @return          true si l'ajout a réussi, false sinon
     */
    public boolean addMedicalVisit(int dossierId, MedicalVisit mv) {
        try {
            return dao.addMedicalVisit(dossierId, mv);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Modifie une visite médicale. En cas d'erreur, retourne false.
     *
     * @param mv visite médicale à modifier
     * @return   True si la modification a réussi, false sinon.
     */
    public boolean modifyMedicalVisit(MedicalVisit mv) {
        try {
            return dao.modifyMedicalVisit(mv);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Supprime une visite médicale par identifiant.
     * En cas d'erreur, retourne false.
     *
     * @param id identifiant de la visite à supprimer.
     * @return   true si la suppression a réussi, false sinon.
     */
    public boolean deleteMedicalVisit(int id) {
        try {
            return dao.deleteMedicalVisit(id);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //----------------------
    // Restaurer le dossier
    //----------------------

    /**
     * Annule la dernière modification d'un dossier identifié par NAM
     * en restaurant l'archive précédente si disponible.
     * En cas d'erreur, retourne false.
     *
     * @param NAM numéro d'assurance maladie du patient
     * @return    true si la restauration a réussi, false sinon
     */
    public boolean cancelLastModification(String NAM) {
        try {
            return dao.restoreLastArchive(NAM);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Reconstruit un dossier tel qu'il était à une date donnée.
     * En cas d'erreur, retourne null.
     *
     * @param NAM  numéro d'assurance maladie du patient
     * @param date date limite (incluse) pour la reconstruction, format défini par le DAO
     * @return     dossier reconstruit, ou null si échec ou indisponible.
     */
    public MedicalRecord reconstructRecordAtDate(String NAM, String date) {
        try {
            return dao.reconstructRecordAtDate(NAM, date);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //----------------------------
    // Ajoute/Supprime un Patient
    //----------------------------

    /**
     * Ajoute un nouveau dossier médical.
     * En cas d'erreur, retourne false.
     *
     * @param mr dossier à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    public boolean addMedicalRecord(MedicalRecord mr) {
        try {
            return dao.addMedicalRecord(mr);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Supprime un dossier médical par identifiant. En cas d'erreur, retourne false.
     *
     * @param id Identifiant du dossier à supprimer.
     * @return   True si la suppression a réussi, false sinon.
     */
    public boolean deleteMedicalRecord(int id) {
        try {
            return dao.deleteMedicalRecord(id);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
