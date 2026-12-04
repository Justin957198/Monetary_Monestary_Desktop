package com.justin957198.DatabaseManager;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.flywaydb.core.Flyway;

public class databaseStartup {

    public static void migrate(String url, String user, String password) throws FileNotFoundException, IOException, Exception {
        Properties creds = new Properties();
        Path mainDirectory = Path.of(System.getProperty("user.home"), "monestary_folder");
        Files.createDirectories(mainDirectory);
        Path credFile = mainDirectory.resolve("db_credentials.txt");
        if (Files.notExists(credFile)) {

            try (BufferedWriter writer = Files.newBufferedWriter(credFile)) {

                writer.write("DATABASE_URL=" + url + "\n");
                writer.write("DATABASE_USER=" + user + "\n");
                writer.write("DATABASE_PASS=" + password + "\n");

            }
        }
        try(FileInputStream input = new FileInputStream(credFile.toFile())) {
            creds.load(input);
            Flyway startup = Flyway.configure()
            .dataSource(creds.getProperty("DATABASE_URL"), creds.getProperty("DATABASE_USER"), creds.getProperty("DATABASE_PASS"))
            .defaultSchema("bank_db")
            .load();
            startup.repair();
            startup.migrate();
            DatabaseQueries.createAdmin();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            throw new FileNotFoundException("Error could not find file db_credentials.txt, must be ouside of src");
        } catch (IOException e) {
            e.printStackTrace();
            throw new IOException("Error in reading database credentials");
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("Database migration failed");
        }
    }

    
}
