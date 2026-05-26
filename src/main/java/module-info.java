module com.boardr {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires javafx.graphics;

    opens com.boardr to javafx.fxml;
    opens com.boardr.controller to javafx.fxml;
    opens com.boardr.model to javafx.fxml;
    opens com.boardr.util to javafx.fxml;

    exports com.boardr;
    exports com.boardr.controller;
    exports com.boardr.model;
    exports com.boardr.util;
}
