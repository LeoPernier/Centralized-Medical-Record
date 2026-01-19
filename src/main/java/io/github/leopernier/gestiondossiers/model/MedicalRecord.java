package io.github.leopernier.gestiondossiers.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;

public class MedicalRecord {
    private int    id;
    private String name;
    private String firstName;
    private String dateOfBirth; // ISO 8601
    private String gender;
    private String knownParents;
    private String cityOfBirth;
    private String address;
    private String telephone;
    private String email;
    private String NAM;         // Numero Assurance Maladie
    private String archiveDate;

    private List<MedicalHistory> medicalHistory;
    private List<MedicalVisit>   medicalVisit;

    //-------------
    // Constructor
    //-------------

    public MedicalRecord() {
        this.medicalHistory = new ArrayList<>();
        this.medicalVisit   = new ArrayList<>();
    }

    //---------
    // Getters
    //---------

    public int getId() { return id; }

    public String getName() { return name; }

    public String getFirstName() { return firstName; }

    public String getDateOfBirth() { return dateOfBirth; }

    public String getGender() { return gender; }

    public String getKnownParents() { return knownParents; }

    public String getCityOfBirth() { return cityOfBirth; }

    public String getAddress() { return address; }

    public String getTelephone() { return telephone; }

    public String getEmail() { return email; }

    public String getNAM() { return NAM; }

    public String getArchiveDate() { return archiveDate; }

    public List<MedicalHistory> getMedicalHistory() { return medicalHistory; }

    public List<MedicalVisit> getMedicalVisit() { return medicalVisit; }

    //---------
    // Setters
    //---------

    public void setId(int id) { this.id = id; }

    public void setName(String name) { this.name = name; }

    public void setFirstName(String firstName) { this.firstName = firstName; }

    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public void setGender(String gender) { this.gender = gender; }

    public void setKnownParents(String knownParents) { this.knownParents = knownParents; }

    public void setCityOfBirth(String cityOfBirth) { this.cityOfBirth = cityOfBirth; }

    public void setAddress(String address) { this.address = address; }

    public void setTelephone(String telephone) { this.telephone = telephone; }

    public void setEmail(String email) { this.email = email; }

    public void setNAM(String NAM) { this.NAM = NAM; }

    public void setArchiveDate(String archiveDate) { this.archiveDate = archiveDate; }

    public void setMedicalHistory(List<MedicalHistory> medicalHistory) { this.medicalHistory = medicalHistory; }

    public void setMedicalVisit(List<MedicalVisit> medicalVisit) { this.medicalVisit = medicalVisit; }

    //--------
    // Create
    //--------

    /**
     * Ajoute un antécédent médical à la liste.
     *
     * @param medicalHistory l'antécédent médical à ajouter
     */
    public void addMedicalHistory(MedicalHistory medicalHistory) {
        this.medicalHistory.add(medicalHistory);
    }

    /**
     * Ajoute une visite médicale à la liste.
     *
     * @param visite la visite médicale à ajouter
     */
    public void addMedicalVisit(MedicalVisit visite) {
        this.medicalVisit.add(visite);
    }

    //------
    // Read
    //------

    /**
     * Recherche un antécédent médical par diagnostic.
     *
     * @param diagnostic le diagnostic recherché.
     * @return           l'antécédent correspondant, ou null si aucun trouvé.
     */
    public MedicalHistory searchMedicalHistoryByDiagnostic(String diagnostic) {
        for (MedicalHistory mh : medicalHistory) {
            if (mh.getDiagnostic() != null && mh.getDiagnostic().equalsIgnoreCase(diagnostic)) {
                return mh;
            }
        }
        return null;
    }

    /**
     * Recherche une visite médicale par date.
     *
     * @param  date la date recherchée
     * @return      la visite correspondante, ou null si aucune trouvée
     */
    public MedicalVisit rechercherVisiteParDate(String date) {
        for (MedicalVisit mv : medicalVisit) {
            if (mv.getVisitDate() != null && mv.getVisitDate().equals(date)) {
                return mv;
            }
        }
        return null;
    }

    //--------
    // Modify
    //--------

    /**
     * Remplace l'antécédent associé à un diagnostic par une nouvelle instance.
     * La comparaison du diagnostic est insensible à la casse.
     *
     * @param diagnostic        le diagnostic à rechercher
     * @param newMedicalHistory la nouvelle valeur à remplacer
     * @return                  true si un élément a été remplacé,sinon false
     */
    public boolean modifyMedicalHistory(String diagnostic, MedicalHistory newMedicalHistory) {
        for (int i = 0; i < medicalHistory.size(); i++) {
            if (medicalHistory.get(i).getDiagnostic() != null &&
                medicalHistory.get(i).getDiagnostic().equalsIgnoreCase(diagnostic)) {
                medicalHistory.set(i, newMedicalHistory);
                return true;
            }
        }
        return false;
    }

    /**
     * Remplace la visite médicale associée à une date par une nouvelle instance.
     *
     * @param  visitDate       La date de la visite à rechercher.
     * @param  newMedicalVisit La nouvelle visite à remplacer.
     * @return                 True si un élément a été remplacé sinon false.
     */
    public boolean modifyMedicalVisits(String visitDate, MedicalVisit newMedicalVisit) {
        for (int i = 0; i < medicalVisit.size(); i++) {
            if (medicalVisit.get(i).getVisitDate() != null &&
                medicalVisit.get(i).getVisitDate().equals(visitDate)) {
                medicalVisit.set(i, newMedicalVisit);
                return true;
            }
        }
        return false;
    }

    //--------
    // Delete
    //--------


    /**
     * Supprime le premier antécédent correspondant au diagnostic fourni.
     *
     * @param diagnostic le diagnostic ciblé pour suppression
     * @return           true si un élément a été supprimé, sinon false
     */
    public boolean deleteMedicalHistory(String diagnostic) {
        Iterator<MedicalHistory> it = medicalHistory.iterator();
        while (it.hasNext()) {
            MedicalHistory mh = it.next();
            if (mh.getDiagnostic() != null && mh.getDiagnostic().equalsIgnoreCase(diagnostic)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    /**
     * Supprime la première visite médicale correspondant à la date fournie.
     *
     * @param visitDate la date de la visite à supprimer
     * @return          true si un élément a été supprimé, sinon false
     */
    public boolean deleteMedicalVisit(String visitDate) {
        Iterator<MedicalVisit> mvIterator = medicalVisit.iterator();
        while (mvIterator.hasNext()) {
            MedicalVisit md = mvIterator.next();
            if (md.getVisitDate() != null && md.getVisitDate().equals(visitDate)) {
                mvIterator.remove();
                return true;
            }
        }
        return false;
    }

    //-------
    // Utils
    //-------

    @Override
    public String toString() {
        return name + " " + firstName + " (" + NAM + ")";
    }
}
