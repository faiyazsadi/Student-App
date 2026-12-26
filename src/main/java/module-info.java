module org.example.studentapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens org.example.studentapp to javafx.fxml;
    exports org.example.studentapp;
}
