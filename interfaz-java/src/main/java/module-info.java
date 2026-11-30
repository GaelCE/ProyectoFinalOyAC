module com.example.interfazproyectoarquitecturacomputadoras {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;


    opens com.example.interfazproyectoarquitecturacomputadoras to javafx.fxml;
    exports com.example.interfazproyectoarquitecturacomputadoras;
    exports com.example.interfazproyectoarquitecturacomputadoras.Vista;
    opens com.example.interfazproyectoarquitecturacomputadoras.Vista to javafx.fxml;
    exports com.example.interfazproyectoarquitecturacomputadoras.Controlador;
    opens com.example.interfazproyectoarquitecturacomputadoras.Controlador to javafx.fxml;
    exports com.example.interfazproyectoarquitecturacomputadoras.Modelo;
    opens com.example.interfazproyectoarquitecturacomputadoras.Modelo to javafx.fxml;
    exports com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion;
    opens com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion to javafx.fxml;
}