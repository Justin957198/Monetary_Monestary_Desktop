package com.justin957198.DatabaseManager;


import java.io.FileInputStream;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import com.mysql.cj.jdbc.MysqlDataSource;

// A class specifically dedicated to setting up a connection to the database using credentials from a hidden text file, connections originate from here.
public abstract class SourceConnection {

    public static Connection getConnection() {
        Properties env = new Properties();
        MysqlDataSource data;
        try (FileInputStream input = new FileInputStream(Path.of(System.getProperty("user.home"), "monestary_folder", "db_credentials.txt").toFile())) {
            env.load(input);
            data = new MysqlDataSource();
            data.setURL(env.getProperty("DATABASE_URL"));
            data.setUser(env.getProperty("DATABASE_USER"));
            data.setPassword(env.getProperty("DATABASE_PASS"));
            return data.getConnection();
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (IOException e1) {
            System.out.println("File could not be found");
            e1.printStackTrace();
        }
        return null;
    }
    
}
