module com.justin957198 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires io.github.cdimascio.dotenv.java;
    requires java.sql;
    requires mysql.connector.j;
    requires bcrypt;

    opens com.justin957198 to javafx.fxml;
    exports com.justin957198;
}
