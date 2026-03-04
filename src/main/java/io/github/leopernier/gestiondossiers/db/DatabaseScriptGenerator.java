package io.github.leopernier.gestiondossiers.db;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

/**
 * Generates SQL scripts to initialize the application's SQLite database.
 *
 * Modes:
 *  - --schema            : generate schema only (empty DB, tables created)
 *  - --seed <N>          : generate schema + N fake dossiers (and related data)
 *
 * Optional:
 *  - --reset             : prepend DROP TABLE statements (wipe & rebuild)
 *
 * Output:
 *  - src/main/resources/schema.sql
 *  - src/main/resources/seed.sql
 */
public class DatabaseScriptGenerator {

    private static final String SCHEMA_PATH = "src/main/resources/schema.sql";
    private static final String SEED_PATH   = "src/main/resources/seed.sql";

    public static void main(String[] args) throws IOException {
        Cli cli = Cli.parse(args);

        if (cli == null) {
            printUsage();
            System.exit(2);
            return;
        }

        if (cli.mode == Mode.SCHEMA_ONLY) {
            try (FileWriter writer = new FileWriter(SCHEMA_PATH)) {
                if (cli.reset) writeDrops(writer);
                writeSchema(writer, cli.reset);
            }
            System.out.println("Schema script generated: " + SCHEMA_PATH);
            System.out.println("Next command: sqlite3 gestiondossiers.db < " + SCHEMA_PATH);
            return;
        }

        try (FileWriter writer = new FileWriter(SEED_PATH)) {
            if (cli.reset) writeDrops(writer);
            writeSchema(writer, cli.reset);
            writeSeedData(writer, cli.seedCount);
        }

        try (FileWriter writer = new FileWriter(SCHEMA_PATH)) {
            if (cli.reset) writeDrops(writer);
            writeSchema(writer, cli.reset);
        }

        System.out.println("Seed script generated: " + SEED_PATH + " (" + cli.seedCount + " dossiers)");
        System.out.println("Schema script generated: " + SCHEMA_PATH);
        System.out.println("Next command: sqlite3 gestiondossiers.db < " + SEED_PATH);
    }

    private static void printUsage() {
        System.out.println("""
            Usage:
              --schema [--reset]
                Generate schema only (empty database, tables created)

              --seed <N> [--reset]
                Generate schema + N fake dossiers

            Output scripts:
              src/main/resources/schema.sql
              src/main/resources/seed.sql
            """);
    }

    private static void writeDrops(FileWriter writer) throws IOException {
        writer.write("DROP TABLE IF EXISTS visite;\n");
        writer.write("DROP TABLE IF EXISTS antecedent;\n");
        writer.write("DROP TABLE IF EXISTS dossier_medical;\n\n");
        writer.write("DROP TABLE IF EXISTS archive_dossier;\n");
        writer.write("DROP TABLE IF EXISTS archive_antecedent;\n");
        writer.write("DROP TABLE IF EXISTS archive_visite;\n\n");
    }

    private static void writeSchema(FileWriter writer, boolean reset) throws IOException {
        String ifNotExists = reset ? "" : "IF NOT EXISTS ";

        writer.write("CREATE TABLE " + ifNotExists + "dossier_medical (\n" +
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

        writer.write("CREATE TABLE " + ifNotExists + "archive_dossier (\n" +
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

        writer.write("CREATE TABLE " + ifNotExists + "antecedent (\n" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
            "    dossier_id INTEGER NOT NULL,\n" +
            "    diagnostic TEXT,\n" +
            "    traitement TEXT,\n" +
            "    medecin TEXT,\n" +
            "    date_debut TEXT,\n" +
            "    date_fin TEXT,\n" +
            "    FOREIGN KEY(dossier_id) REFERENCES dossier_medical(id)\n" +
            ");\n\n");

        writer.write("CREATE TABLE " + ifNotExists + "archive_antecedent (\n" +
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

        writer.write("CREATE TABLE " + ifNotExists + "visite (\n" +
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

        writer.write("CREATE TABLE " + ifNotExists + "archive_visite (\n" +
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
    }

    private static void writeSeedData(FileWriter writer, int nbreDossiers) throws IOException {
        Random rand = new Random();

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
    }

    private enum Mode { SCHEMA_ONLY, SEED }

    private static final class Cli {
        private final Mode mode;
        private final int seedCount;
        private final boolean reset;

        private Cli(Mode mode, int seedCount, boolean reset) {
            this.mode = mode;
            this.seedCount = seedCount;
            this.reset = reset;
        }

        static Cli parse(String[] args) {
            if (args == null || args.length == 0) return null;

            boolean reset = false;
            for (String a : args) {
                if ("--reset".equalsIgnoreCase(a)) reset = true;
            }

            if ("--schema".equalsIgnoreCase(args[0])) {
                return new Cli(Mode.SCHEMA_ONLY, 0, reset);
            }

            if ("--seed".equalsIgnoreCase(args[0])) {
                if (args.length < 2) return null;
                int n;
                try {
                    n = Integer.parseInt(args[1]);
                } catch (NumberFormatException e) {
                    return null;
                }
                if (n <= 0) return null;
                return new Cli(Mode.SEED, n, reset);
            }

            return null;
        }
    }
}