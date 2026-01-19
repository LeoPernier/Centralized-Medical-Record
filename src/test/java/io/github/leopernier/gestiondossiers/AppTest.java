package io.github.leopernier.gestiondossiers;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitaire pour la classe App
 * Ce test valide que les ressources FXML nécessaires à l'application
 * sont bien présentes dans le classpath au chemin attendu
 */
class AppTest {

    /**
     * Vérifie que le fichier Dashboard.fxml est présent dans le classpath
     * sous le chemin exact:
     * /io/github/leopernier/gestiondossiers/ui/Dashboard.fxml
     * 
     * Ce test garantit que l'interface utilisateur principale peut être chargée
     * correctement lors de l'exécution de l'application
     */
    @Test
    void dashboardFXML_isOnClasspath_underExpectedPath() {
        String resource = "/io/github/leopernier/gestiondossiers/ui/Dashboard.fxml";
        assertNotNull(App.class.getResource(resource), "Dashboard.fxml must exist at " + resource);
    }
}
