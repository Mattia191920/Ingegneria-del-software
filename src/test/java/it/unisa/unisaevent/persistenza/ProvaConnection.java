package it.unisa.unisaevent.persistenza;

import org.apache.tomcat.jdbc.pool.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Da lanciare a mano per controllare db.properties: deve stampare le categorie. */
public class ProvaConnection {

    public static void main(String[] args) throws SQLException {
        DataSource dataSource = ConPool.crea();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT Nome FROM CATEGORIA ORDER BY Nome");
             ResultSet rs = ps.executeQuery()) {
            System.out.println("Connessione riuscita. Categorie:");
            while (rs.next()) {
                System.out.println("- " + rs.getString("Nome"));
            }
        } finally {
            dataSource.close();
        }
    }
}