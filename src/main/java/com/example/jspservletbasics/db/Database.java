package com.example.jspservletbasics.db;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class Database {
    private static final Path DATA_DIRECTORY = Paths.get(System.getProperty("user.dir"), "data");
    private static final Path DATABASE_FILE = DATA_DIRECTORY.resolve("products-db");
    private static final String JDBC_URL = "jdbc:h2:file:" + DATABASE_FILE.toAbsolutePath() + ";DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    public static synchronized void initialize() {
        try {
            Files.createDirectories(DATA_DIRECTORY);
            executeSchema();
            seedDataIfEmpty();
        } catch (IOException | SQLException exception) {
            throw new IllegalStateException("Failed to initialize H2 database", exception);
        }
    }

    private static void executeSchema() throws IOException, SQLException {
        String schemaSql;
        try (InputStream inputStream = Database.class.getClassLoader().getResourceAsStream("schema.sql")) {
            if (inputStream == null) {
                throw new IOException("schema.sql resource not found");
            }
            schemaSql = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }

        List<String> statements = new ArrayList<>();
        for (String statement : schemaSql.split(";")) {
            String trimmed = statement.trim();
            if (!trimmed.isEmpty()) {
                statements.add(trimmed);
            }
        }

        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        }
    }

    private static void seedDataIfEmpty() throws SQLException {
        String countSql = "SELECT COUNT(*) FROM products";
        String insertSql = "INSERT INTO products (name, category, price) VALUES (?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement countStatement = connection.prepareStatement(countSql);
             ResultSet resultSet = countStatement.executeQuery()) {

            resultSet.next();
            if (resultSet.getInt(1) > 0) {
                return;
            }

            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertProduct(insertStatement, "Notebook", "Stationery", new BigDecimal("3.50"));
                insertProduct(insertStatement, "Coffee Mug", "Kitchen", new BigDecimal("8.99"));
                insertProduct(insertStatement, "USB-C Cable", "Electronics", new BigDecimal("12.75"));
                insertStatement.executeBatch();
            }
        }
    }

    private static void insertProduct(PreparedStatement statement, String name, String category, BigDecimal price) throws SQLException {
        statement.setString(1, name);
        statement.setString(2, category);
        statement.setBigDecimal(3, price);
        statement.addBatch();
    }
}

