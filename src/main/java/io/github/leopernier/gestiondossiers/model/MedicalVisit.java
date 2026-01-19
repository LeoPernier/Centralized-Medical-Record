package io.github.leopernier.gestiondossiers.model;

public class MedicalVisit {
    private int    id;
    private String establishment;
    private String doctor;
    private String visitDate; // ISO 8601
    private String diagnostic;
    private String treatment;
    private String visitSummary;
    private String notes;

    //--------------
    // Constructors
    //--------------

    public MedicalVisit() {}

    public MedicalVisit(String establishment, String doctor, String visitDate, String diagnostic, String treatment, String visitSummary, String notes) {
        this.establishment = establishment;
        this.doctor        = doctor;
        this.visitDate     = visitDate;
        this.diagnostic    = diagnostic;
        this.treatment     = treatment;
        this.visitSummary  = visitSummary;
        this.notes         = notes;
    }

    //---------
    // Getters
    //---------

    public int getId() { return id; }

    public String getEstablishment() { return establishment; }

    public String getDoctor() { return doctor; }

    public String getVisitDate() { return visitDate; }

    public String getDiagnostic() { return diagnostic; }

    public String getTreatment() { return treatment; }

    public String getVisitSummary() { return visitSummary; }

    public String getNotes() { return notes; }

    //---------
    // Setters
    //---------

    public void setId(int id) { this.id = id; }

    public void setEstablishment(String establishment) { this.establishment = establishment; }

    public void setDoctor(String doctor) { this.doctor = doctor; }

    public void setVisitDate(String visitDate) { this.visitDate = visitDate; }

    public void setDiagnostic(String diagnostic) { this.diagnostic = diagnostic; }

    public void setTreatment(String treatment) { this.treatment = treatment; }

    public void setVisitSummary(String visitSummary) { this.visitSummary = visitSummary; }

    public void setNotes(String notes) { this.notes = notes; }

    //-------
    // Utils
    //-------

    @Override
    public String toString() {
        return "MedicalVisit{"       +
                "establishment = '"  + establishment + '\'' +
                ", doctor = '"       + doctor        + '\'' +
                ", visitDate = '"    + visitDate     + '\'' +
                ", diagnostic = '"   + diagnostic    + '\'' +
                ", treatment = '"    + treatment     + '\'' +
                ", visitSummary = '" + visitSummary  + '\'' +
                ", notes = '"        + notes         + '\'' +
                '}';
    }
}
