package it.unisa.unisaevent.persistenza;

import org.apache.tomcat.jdbc.pool.DataSource;
import org.apache.tomcat.jdbc.pool.PoolProperties;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Prepara il gruppo di connessioni al database, leggendo i dati di accesso da db.properties. */
public class ConPool {

    private ConPool() {
    }

    /** Da chiamare una volta sola, all'avvio dell'applicazione. */
    public static DataSource crea() {
        Properties config = leggiConfigurazione();

        PoolProperties p = new PoolProperties();
        p.setDriverClassName("com.mysql.cj.jdbc.Driver");
        p.setUrl(config.getProperty("db.url"));
        p.setUsername(config.getProperty("db.user"));
        p.setPassword(config.getProperty("db.password"));

        p.setInitialSize(5);
        p.setMinIdle(5);
        p.setMaxIdle(20);
        p.setMaxActive(20);
        p.setMaxWait(4000);

        // Controlla che la connessione sia ancora valida prima di consegnarla
        p.setTestOnBorrow(true);
        p.setValidationQuery("SELECT 1");

        return new DataSource(p);
    }

    private static Properties leggiConfigurazione() {
        Properties config = new Properties();
        try (InputStream input = ConPool.class.getResourceAsStream("/db.properties")) {
            if (input == null) {
                throw new PersistenzaException("File db.properties non trovato: crealo da db.properties.example");
            }
            config.load(input);
        } catch (IOException e) {
            throw new PersistenzaException("Errore nella lettura di db.properties", e);
        }
        return config;
    }
}