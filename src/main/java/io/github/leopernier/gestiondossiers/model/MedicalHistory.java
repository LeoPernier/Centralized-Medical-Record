package io.github.leopernier.gestiondossiers.model;

public class MedicalHistory {
    private int    id;
    private String diagnostic;
    private String treatment;
    private String doctor;
    private String startDate;   // ISO 8601
    private String endDate;     // ISO 8601

    //--------------
    // Constructors
    //--------------

    public MedicalHistory() {}

    public MedicalHistory(String diagnostic, String treatment, String doctor, String startDate, String endDate) {
        this.diagnostic = diagnostic;
        this.treatment  = treatment;
        this.doctor     = doctor;
        this.startDate  = startDate;
        this.endDate    = endDate;
    }

    //---------
    // Getters
    //---------

    public int getId() { return id; }

    public String getDiagnostic() { return diagnostic; }

    public String getTreatment() { return treatment; }

    public String getDoctor() { return doctor; }

    public String getStartDate() { return startDate; }

    public String getEndDate() { return endDate; }

    //---------
    // Setters
    //---------

    public void setId(int id) { this.id = id; }

    public void setDiagnostic(String diagnostic) { this.diagnostic = diagnostic; }

    public void setTreatment(String treatment) { this.treatment = treatment; }

    public void setDoctor(String doctor) { this.doctor = doctor; }

    public void setStartDate(String startDate) { this.startDate = startDate; }

    public void setEndDate(String endDate) { this.endDate = endDate; }

    //-------
    // Utils
    //-------

    @Override
    public String toString() {
        return "MedicalHistory{" +
               "diagnostic = '"  + diagnostic + '\'' +
               ", treatment = '" + treatment  + '\'' +
               ", doctor = '"    + doctor     + '\'' +
               ", startDate = '" + startDate  + '\'' +
               ", endDate = '"   + endDate    + '\'' +
               '}';
    }
}
