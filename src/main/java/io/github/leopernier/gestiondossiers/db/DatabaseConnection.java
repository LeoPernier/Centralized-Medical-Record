package io.github.leopernier.gestiondossiers.db;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestionnaire Singleton de la connexion à la base de données SQLite.
 * Fournit une connexion unique à la base de données gestiondossiers.db
 * et configure certains paramètres pour améliorer la concurrence et la gestion des conflits.
 */
public class DatabaseConnection {

    private static final String     URL = "jdbc:sqlite:gestiondossiers.db";
    private static       Connection target, proxy;

    /**
     * Constructeur privé pour empêcher l'instanciation directe.
     * Utiliser getConnection() pour obtenir la connexion.
     */
    private DatabaseConnection() {}

    /**
     * Retourne la connexion unique (proxy) à la base de données SQLite
     *
     * - Si aucune connexion réelle n'existe encore ou si elle a été fermée,
     *      une nouvelle connexion est créée et configurée avec les paramètres PRAGMA nécessaires
     * - Un proxy est construit pour intercepter les appels à close()
     *      afin qu'ils ne ferment pas réellement la connexion.
     *
     * @return              Une instance de Connection (proxy) vers la base de données,
     *                      toujours réutilisée entre les appels.
     * @throws SQLException Si l'ouverture ou la configuration de la connexion échoue.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (target == null || target.isClosed()) {
            target = DriverManager.getConnection(URL);
            try (Statement pragma = target.createStatement()) {
                pragma.execute("PRAGMA journal_mode=WAL;");
                pragma.execute("PRAGMA busy_timeout=5000;");
            }

            proxy = (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (obj, method, args) -> {
                    String name = method.getName();

                    if ("close".equals(name))
                        return null;

                    if ("isClosed".equals(name))
                        return (target == null) || target.isClosed();

                    if ("unwrap".equals(name)) {
                        Class<?> iface = (Class<?>) args[0];
                        if (iface.isInstance(target))
                            return iface.cast(target);
                    }

                    if ("isWrapperFor".equals(name)) {
                        Class<?> iface = (Class<?>) args[0];
                        return iface.isInstance(target);
                    }

                    if (target == null)
                        throw new SQLException("La connexion a ete fermee.");

                    try {
                        return method.invoke(target, args);
                    } catch (InvocationTargetException e) {
                        Throwable cause = e.getTargetException();
                        if (cause instanceof SQLException)
                            throw (SQLException) cause;
                        throw e;
                    }
                }
            );
        }
        return proxy;
    }

    /**
     * Ferme la connexion réelle à la base de données et réinitialise le proxy
     *
     * Cette méthode doit être appelée uniquement lors de l'arrêt de l'application.
     * Après son exécution, un nouvel appel à getConnection() fera la création
     * d'une nouvelle connexion physique.
     */
    public static synchronized void close() {
        if (target != null)
            try { target.close(); } catch (SQLException e) {
                System.err.println("Erreur fermeture connexion: " + e.getMessage());
            } finally {
                target = null;
                proxy  = null;
            }
    }
}
