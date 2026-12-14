module cl.duoc.bluemovilidad {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.bluemovilidad to javafx.fxml;
    opens cl.duoc.bluemovilidad.controller to javafx.fxml;
    opens cl.duoc.bluemovilidad.model to javafx.base;

    exports cl.duoc.bluemovilidad;
    exports cl.duoc.bluemovilidad.controller;
    exports cl.duoc.bluemovilidad.model;
    exports cl.duoc.bluemovilidad.repository;
    exports cl.duoc.bluemovilidad.dao;
}

