package io.github.leopernier.gestiondossiers.db;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

/**
 * Générateur de script SQL pour une base de données médicale fictive.
 *
 * Ce programme crée un fichier SQL contenant :
 * - La suppression des tables existantes (DROP TABLE)
 * - La création des tables (CREATE TABLE)
 * - L'insertion de données fictives dans les tables et leurs archives
 *
 * Le nombre de dossiers à générer peut être spécifié en argument lors du lancement.
 * Si aucun argument n'est fourni ou s'il est invalide, 20 dossiers sont générés par défaut.
 */
public class RecordGenerator {
    public static void main(String[] args) throws IOException {
        int nbreDossiers = 20;

        if (args.length > 0)
            try {
                nbreDossiers = Integer.parseInt(args[0]);
                if (nbreDossiers <= 0) {
                    System.out.println("Le nombre de dossiers doit être positif. Utilisation de la valeur par défaut : 20.");
                    nbreDossiers = 20;
                }
            } catch (NumberFormatException e) {
                System.out.println("Argument invalide. Utilisation de la valeur par défaut : 20.");
            }

        Random     rand   = new Random();
        FileWriter writer = new FileWriter("src/main/resources/creer_bd_genere.sql");

        writer.write("DROP TABLE IF EXISTS visite;\n");
        writer.write("DROP TABLE IF EXISTS antecedent;\n");
        writer.write("DROP TABLE IF EXISTS dossier_medical;\n\n");
        writer.write("DROP TABLE IF EXISTS archive_dossier;\n");
        writer.write("DROP TABLE IF EXISTS archive_antecedent;\n");
        writer.write("DROP TABLE IF EXISTS archive_visite;\n\n");

        writer.write("CREATE TABLE dossier_medical (\n" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
            "    nom TEXT NOT NULL,\n" +
            "    prenom TEXT NOT NULL,\n" +
            "    date_naissance TEXT NOT NULL,\n" +
            "    genre TEXT NOT NULL,\n" +
            "    parents_connu TEXT,\n" +
            "    ville_naissance TEXT,\n" +
            "    adresse TEXT,\n" +
            "    telephone TEXT,\n" +
            "    courriel TEXT,\n" +
            "    numero_assurance_maladie TEXT NOT NULL UNIQUE\n" +
            ");\n\n");

        writer.write("CREATE TABLE archive_dossier (\n" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
            "    nom TEXT NOT NULL,\n" +
            "    prenom TEXT NOT NULL,\n" +
            "    date_naissance TEXT,\n" +
            "    genre TEXT,\n" +
            "    parents_connu TEXT,\n" +
            "    ville_naissance TEXT,\n" +
            "    adresse TEXT,\n" +
            "    telephone TEXT,\n" +
            "    courriel TEXT,\n" +
            "    numero_assurance_maladie TEXT NOT NULL,\n" +
            "    date_archive TEXT NOT NULL\n" +
            ");\n\n");

        writer.write("CREATE TABLE antecedent (\n" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
            "    dossier_id INTEGER NOT NULL,\n" +
            "    diagnostic TEXT,\n" +
            "    traitement TEXT,\n" +
            "    medecin TEXT,\n" +
            "    date_debut TEXT,\n" +
            "    date_fin TEXT,\n" +
            "    FOREIGN KEY(dossier_id) REFERENCES dossier_medical(id)\n" +
            ");\n\n");

        writer.write("CREATE TABLE archive_antecedent (\n" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
            "    dossier_id INTEGER NOT NULL,\n" +
            "    diagnostic TEXT,\n" +
            "    traitement TEXT,\n" +
            "    medecin TEXT,\n" +
            "    date_debut TEXT,\n" +
            "    date_fin TEXT,\n" +
            "    date_archive TEXT NOT NULL,\n" +
            "    FOREIGN KEY(dossier_id) REFERENCES dossier_medical(id)\n" +
            ");\n\n");

        writer.write("CREATE TABLE visite (\n" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
            "    dossier_id INTEGER NOT NULL,\n" +
            "    etablissement TEXT,\n" +
            "    medecin TEXT,\n" +
            "    date_visite TEXT NOT NULL,\n" +
            "    diagnostic TEXT,\n" +
            "    traitement TEXT,\n" +
            "    resume TEXT,\n" +
            "    notes TEXT,\n" +
            "    FOREIGN KEY(dossier_id) REFERENCES dossier_medical(id)\n" +
            ");\n\n");

        writer.write("CREATE TABLE archive_visite (\n" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
            "    dossier_id INTEGER NOT NULL,\n" +
            "    etablissement TEXT,\n" +
            "    medecin TEXT,\n" +
            "    date_visite TEXT,\n" +
            "    diagnostic TEXT,\n" +
            "    traitement TEXT,\n" +
            "    resume TEXT,\n" +
            "    notes TEXT,\n" +
            "    date_archive TEXT NOT NULL,\n" +
            "    FOREIGN KEY(dossier_id) REFERENCES dossier_medical(id)\n" +
            ");\n\n");

        for (int i = 0; i < nbreDossiers; i++) {
            String nom            = "Client" + i;
            String prenom         = "Prenom" + i;
            String parentsConnu   = "";
            String villeNaissance = "Ville" + i;
            String NAM            = "NAM" + String.format("%06d", i);
            String dateNaiss      = String.format("19%02d-%02d-%02d",
                rand.nextInt(30) + 70,
                rand.nextInt(12) + 1,
                rand.nextInt(28) + 1);
            String genre     = (i % 2 == 0) ? "M" : "F";
            String adresse   = (100 + i) + " Rue Principale";
            String telephone = "514-555-" + String.format("%04d", i);
            String courriel  = "client" + i + "@exemple.com";

            writer.write(String.format(
                "INSERT INTO dossier_medical " +
                "(id, nom, prenom, date_naissance, genre, parents_connu, ville_naissance, adresse, telephone, courriel, numero_assurance_maladie) " +
                "VALUES (%d, '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s');\n",
                i + 1,
                nom,
                prenom,
                dateNaiss,
                genre,
                parentsConnu,
                villeNaissance,
                adresse,
                telephone,
                courriel,
                NAM
            ));

            writer.write(String.format(
                "INSERT INTO archive_dossier " +
                "(nom, prenom, date_naissance, genre, parents_connu, ville_naissance, adresse, telephone, courriel, numero_assurance_maladie, date_archive) " +
                "VALUES ('%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', DATE('now'));\n",
                nom,
                prenom,
                dateNaiss,
                genre,
                parentsConnu,
                villeNaissance,
                adresse,
                telephone,
                courriel,
                NAM
            ));

            int nbAnt = rand.nextInt(11);
            for (int j = 0; j < nbAnt; j++) {
                String diag  = "Diagnostic" + j + "_C" + i;
                String trait = "Traitement" + j + "_C" + i;
                String debut = String.format("20%02d-%02d-%02d",
                    rand.nextInt(10) + 10,
                    rand.nextInt(12) + 1,
                    rand.nextInt(28) + 1);
                String fin = rand.nextBoolean()
                    ? String.format("20%02d-%02d-%02d",
                        rand.nextInt(10) + 12,
                        rand.nextInt(12) + 1,
                        rand.nextInt(28) + 1)
                    : "";
                String med = "Med" + rand.nextInt(10);

                writer.write(String.format(
                    "INSERT INTO antecedent " +
                    "(dossier_id, diagnostic, traitement, medecin, date_debut, date_fin) " +
                    "VALUES (%d, '%s', '%s', '%s', '%s', '%s');\n",
                    i + 1, diag, trait, med, debut, fin
                ));
                writer.write(String.format(
                    "INSERT INTO archive_antecedent " +
                    "(dossier_id, diagnostic, traitement, medecin, date_debut, date_fin, date_archive) " +
                    "VALUES (%d, '%s', '%s', '%s', '%s', '%s', DATE('now'));\n",
                    i + 1, diag, trait, med, debut, fin
                ));
            }

            int nbVis = rand.nextInt(11);
            for (int v = 0; v < nbVis; v++) {
                String dateVisite = String.format("20%02d-%02d-%02d",
                    rand.nextInt(10) + 15,
                    rand.nextInt(12) + 1,
                    rand.nextInt(28) + 1);
                String hopital = "Hopital" + rand.nextInt(5);
                String diag    = "Diag" + v + "_C" + i;
                String trait   = "Trait" + v + "_C" + i;
                String resume  = "Résumé visite " + v + " du client " + i;
                String notes   = "Notes " + v;
                String med     = "Dr. Med" + rand.nextInt(10);

                writer.write(String.format(
                    "INSERT INTO visite " +
                    "(dossier_id, etablissement, medecin, date_visite, diagnostic, traitement, resume, notes) " +
                    "VALUES (%d, '%s', '%s', '%s', '%s', '%s', '%s', '%s');\n",
                    i + 1, hopital, med, dateVisite, diag, trait, resume, notes
                ));
                writer.write(String.format(
                    "INSERT INTO archive_visite " +
                    "(dossier_id, etablissement, medecin, date_visite, diagnostic, traitement, resume, notes, date_archive) " +
                    "VALUES (%d, '%s', '%s', '%s', '%s', '%s', '%s', '%s', DATE('now'));\n",
                    i + 1, hopital, med, dateVisite, diag, trait, resume, notes
                ));
            }
        }
        writer.close();
    }
}
