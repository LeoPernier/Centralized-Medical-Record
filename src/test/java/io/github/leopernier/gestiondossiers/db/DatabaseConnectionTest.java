package io.github.leopernier.gestiondossiers.db;

import org.junit.jupiter.api.*;
import java.nio.file.*;
import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe DatabaseConnection.
 * 
 * Ces tests valident:
 * - Le comportement Singleton de la connexion à la base SQLite
 * - L'application correcte des paramètres PRAGMA
 * - La fermeture et la recréation de la connexion après un  close().
 */
class DatabaseConnectionTest {
    private static final Path DB_FILE = Paths.get("gestiondossiers.db");

    /**
     * Supprime le fichier de base de données avant chaque test et
     * ferme toute connexion persistante.
     *
     * @throws Exception si une erreur survient lors de la suppression.
     */
    @BeforeEach
    void cleanDbFile() throws Exception {
        DatabaseConnection.close();
        Files.deleteIfExists(DB_FILE);
    }

    /**
     * Ferme la connexion à la base de données après chacun des test.
     */
    @AfterEach
    void tearDown() {
        DatabaseConnection.close();
    }

    /**
     * Vérifie que getConnection():
     * - Retourne toujours la même instance (pattern Singleton)
     * - Applique correctement les paramètres PRAGMA pour:
     *      - journal_mode = WAL.
     *      - busy_timeout = 5000 ms.
     *
     * @throws Exception Si une erreur survient lors de la connexion ou des requêtes.
     */
    @Test
    void getConnection_returnsSingleton_andAppliesPragmas() throws Exception {
        Connection c1 = DatabaseConnection.getConnection();
        assertNotNull(c1);
        Connection c2 = DatabaseConnection.getConnection();
        assertSame(c1, c2, "Devrait etre la meme connection Singleton");

        try (Statement s = c1.createStatement();
            ResultSet rs1 = s.executeQuery("PRAGMA journal_mode;")) {
            assertTrue(rs1.next());
            assertEquals("wal", rs1.getString(1).toLowerCase());
        }

        try (Statement s = c1.createStatement();
            ResultSet rs2 = s.executeQuery("PRAGMA busy_timeout;")) {
            assertTrue(rs2.next());
            assertEquals(5000, rs2.getInt(1));
        }
    }

    /**
     * Vérifie que :
     * - lose() ferme et remet à null la connexion Singleton
     * - Un nouvel appel à getConnection() après fermeture
     *       crée une instance totalement nouvelle
     *
     * @throws Exception si une erreur survient pendant de la connexion
     */
    @Test
    void close_closesAndNullsSingleton_nextCallCreatesNewConnection() throws Exception {
        Connection before = DatabaseConnection.getConnection();
        DatabaseConnection.close();
        Connection after  = DatabaseConnection.getConnection();
        assertNotSame(before, after, "Apres close(), getConnection() doit creer une nouvelle instance");
    }
}
