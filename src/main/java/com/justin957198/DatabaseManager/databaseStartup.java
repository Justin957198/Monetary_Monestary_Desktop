package com.justin957198.DatabaseManager;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

import org.flywaydb.core.Flyway;

public class databaseStartup {

    public static void migrate() throws FileNotFoundException, IOException, Exception {
        Properties creds = new Properties();
        try(FileInputStream input = new FileInputStream("mm_desktop/db_credentials.txt")) {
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
