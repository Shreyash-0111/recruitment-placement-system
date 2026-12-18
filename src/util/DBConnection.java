package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gives the DAO classes a JDBC Connection.
 * Settings are read once from db.properties (project root folder).
 * Each call to getConnection() returns a NEW connection, so callers
 * must close it (use try-with-resources).
 */
public class DBConnection {

    private static final String CONFIG_FILE = "db.properties";
    private static final Properties props = new Properties();

    static {
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(
                "Cannot read " + CONFIG_FILE + ". Copy db.properties.example to "
                + CONFIG_FILE + " in the project root and fill in your values.", e);
        }
    }

    private DBConnection() { }   // utility class, no objects

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }
}
