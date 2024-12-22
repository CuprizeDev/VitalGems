package com.vitaldev.gems.database;

import com.vitaldev.vitallibs.database.DatabaseBuilder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Database extends DatabaseBuilder {

    public Database(String host, int port, String databaseName, String username, String password) {
        super(host, port, databaseName, username, password);
    }

    @Override
    protected void setupTables(Connection connection) throws SQLException {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS gems_balance (" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "gems INT NOT NULL DEFAULT 0);";
        try (PreparedStatement statement = connection.prepareStatement(createTableSQL)) {
            statement.executeUpdate();
        }
    }
}