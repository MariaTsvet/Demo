module nntc.tsvetkova.isip.demotsvetkova {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires java.prefs;


    opens nntc.tsvetkova.isip.demotsvetkova to javafx.fxml;
    exports nntc.tsvetkova.isip.demotsvetkova;
}