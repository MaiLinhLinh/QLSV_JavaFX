module org.example.demoqlsv {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.demoqlsv to javafx.fxml;
    exports org.example.demoqlsv;
}