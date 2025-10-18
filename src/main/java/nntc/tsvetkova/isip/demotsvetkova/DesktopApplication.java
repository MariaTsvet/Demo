package nntc.tsvetkova.isip.demotsvetkova;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Dialog;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.prefs.Preferences;

public class DesktopApplication extends Application {

    private static final double MIN_WIDTH = 1000.0;
    private static final double MIN_HEIGHT = 600.0;

    @Override
    public void start(Stage stage) throws IOException {

        DatabaseManager dbManager = new DatabaseManager();

        try {
            showMainWindow(stage, dbManager);
        } catch (Exception e) {

            System.out.println(e.getMessage());

            showLoginWindow();
        }
    }


    private void showLoginWindow() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("login-view.fxml"));
        VBox infoContent = fxmlLoader.load();

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Настройки доступа к СУБД");
        dialog.getDialogPane().setContent(infoContent);
        Stage stageLogin = (Stage) dialog.getDialogPane().getScene().getWindow();
        stageLogin.getIcons().add(new Image(getClass().getResourceAsStream("/logo.png")));

        stageLogin.setOnCloseRequest(event -> {
            System.out.println("Закрытие окна настроек доступа к СУБД...");
            dialog.close();
        });

        dialog.showAndWait();
    }

    private void showMainWindow(Stage stage, DatabaseManager dbManager) throws IOException, SQLException {

        dbManager.connect();
        dbManager.ensureTablesExists();

        FXMLLoader fxmlLoader = new FXMLLoader(DesktopApplication.class.getResource("main.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);

        // Получаем контроллер и передаем Stage
        DesktopController controller = fxmlLoader.getController();
        controller.setPrimaryStage(stage);

        controller.setPrimaryDatabaseManager(dbManager);

        // Получаем настройки
        Preferences prefs = Preferences.userNodeForPackage(DesktopApplication.class);

        // Загружаем сохраненные параметры окна
        double x = prefs.getDouble("windowX", 100);
        double y = prefs.getDouble("windowY", 100);
        double width = prefs.getDouble("windowWidth", 800);
        double height = prefs.getDouble("windowHeight", 600);

        // Устанавливаем размеры и положение окна
        stage.setX(x);
        stage.setY(y);
        stage.setWidth(width);
        stage.setHeight(height);

        // Устанавливаем минимальный размер окна
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);

        stage.setTitle("Спортивные товары");
        stage.setScene(scene);
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/logo.png")));

        // Событие при закрытии окна: сохраняем параметры
        stage.setOnCloseRequest(event -> {
            event.consume(); // предотвращаем закрытие по умолчанию
            controller.handleMenuClose(null); // вызываем коллбэк закрытия из меню
        });

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}