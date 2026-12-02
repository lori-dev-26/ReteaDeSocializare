
//proiectul devine modul, ca in demogui
module socialnetwork {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens controller to javafx.fxml;

    exports app;
}
