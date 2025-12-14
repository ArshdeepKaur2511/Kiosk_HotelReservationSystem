module com.senecacollege.hotelabc {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
    requires java.sql;
    requires java.desktop;

    opens com.hotelabc.controller to javafx.fxml;
    opens com.hotelabc.model to javafx.fxml;
    opens com.hotelabc.util to javafx.fxml;
    opens com.hotelabc to javafx.fxml;
    exports com.hotelabc;
    exports com.hotelabc.controller;
    exports com.hotelabc.model;
    exports com.hotelabc.util;
}