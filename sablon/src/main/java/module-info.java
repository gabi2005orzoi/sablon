module com.example.sablon {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.sablonpractic to javafx.fxml;
    exports org.example.sablonpractic;
}