package nntc.tsvetkova.isip.demotsvetkova;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.Optional;

import static java.lang.Integer.parseInt;

public class ProductsController {

    @FXML
    public ImageView imageView;

    @FXML
    public Button imageUploadButton;

    @FXML
    private TableView<Product> tableView;
    @FXML
    private TableColumn<Product, String> idColumn;
    @FXML
    private TableColumn<Product, String> nameColumn;
    @FXML
    private TableColumn<Product, String> categoryColumn;
    @FXML
    private TableColumn<Product, String> descriptionColumn;
    @FXML
    private TableColumn<Product, Integer> priceColumn;

    @FXML
    public TextField fieldID;

    @FXML
    public TextField fieldName;

    @FXML
    public TextField fieldPrice;

    @FXML
    public TextField fieldCategory;

    @FXML
    public TextField fieldDescription;

    @FXML
    public TextField searchField;

    @FXML
    public Button btnEdit;

    @FXML
    public Button btnDelete;

    private Boolean disableEditOrDeleteBtnsFlag = true;


    // private Stage primaryStage; // Ссылка на главное окно
    private DatabaseManager primaryDatabaseManager;

    public void setPrimaryDatabaseManager(DatabaseManager dm) {
        this.primaryDatabaseManager = dm;
    }

    private boolean showConfirmationDialog(String message) {
        // Создаем диалог подтверждения
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение действия");
        alert.setHeaderText(message);
        // alert.setContentText("Все несохраненные данные будут потеряны.");

        // Ожидание ответа пользователя
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    @FXML
    public void updateTable() {
        ObservableList<Product> data = primaryDatabaseManager.productsFetchData();
        idColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("category"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("description"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<Product, Integer>("price"));
        tableView.setItems(data);
    }

    @FXML
    public void searchByName() {
        String searchTerm = searchField.getText();
        ObservableList<Product> data = primaryDatabaseManager.productsSearchByName(searchTerm);

        idColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("category"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("description"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<Product, Integer>("price"));

        tableView.setItems(data);
    }

    @FXML
    public void addRow() {
        primaryDatabaseManager.productsInsertData(fieldID.getText(), fieldName.getText(), fieldCategory.getText(), fieldDescription.getText(), Integer.parseInt(fieldPrice.getText()));
        updateTable();
        fieldID.clear();
        fieldName.clear();
        fieldCategory.clear();
        fieldDescription.clear();
        fieldPrice.clear();
    }

    @FXML
    public void editRow() {
        try {
            String id = fieldID.getText().trim();
            String name = fieldName.getText().trim();
            String category = fieldCategory.getText().trim();
            String description = fieldDescription.getText().trim();
            int price = Integer.parseInt(fieldPrice.getText().trim());

            primaryDatabaseManager.productsUpdateData(id, name, category, description, price);
            updateTable();

            fieldID.clear();
            fieldName.clear();
            fieldCategory.clear();
            fieldDescription.clear();
            fieldPrice.clear();
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка ввода");
            alert.setHeaderText("Неверный формат данных");
            alert.setContentText("Пожалуйста, проверьте введенные данные.");
            alert.showAndWait();
        }
    }

    @FXML
    public void deleteRow() {
        if (showConfirmationDialog(String.format("Действительно удалить запись %s с ID=%s и ценой %s?", fieldName.getText(), fieldID.getText(), fieldPrice.getText()))) {
            primaryDatabaseManager.productsDeleteData(fieldID.getText());
            updateTable();
            fieldID.clear();
            fieldName.clear();
            fieldCategory.clear();
            fieldDescription.clear();
            fieldPrice.clear();
        }
    }

    // Обработчик для клика по строкам в TableView
    @FXML
    private void onRowClick(MouseEvent event) {
        if (event.getClickCount() == 1) {  // Обработка одиночного клика
            Product selectedProduct = tableView.getSelectionModel().getSelectedItem();
            if (selectedProduct != null) {
                fieldID.setText(selectedProduct.getId());
                fieldName.setText(selectedProduct.getName());
                fieldCategory.setText(selectedProduct.getCategory());
                fieldDescription.setText(selectedProduct.getDescription());
                fieldPrice.setText(String.format("%d",selectedProduct.getPrice()));

                // Если метод loadImageFromDatabase принимает productarticlenumber как String
                loadImageFromDatabase(fieldID.getText().trim());
            }
        }
    }


    // Запустить updateTable() сразу после отрисовки fxml-разметки
    @FXML
    private void initialize() {
        Platform.runLater(() -> {
            System.out.println("TableView был отрисован.");
            btnEdit.setDisable(disableEditOrDeleteBtnsFlag);
            btnDelete.setDisable(disableEditOrDeleteBtnsFlag);
            updateTable();
        });

        // Добавляем слушатель на изменение текста в TextField
        fieldID.textProperty().addListener((observable, oldValue, newValue) -> {
            // Если поле не пустое, активируем кнопку, иначе деактивируем
            disableEditOrDeleteBtnsFlag = (newValue.trim().isEmpty() && fieldName.getText().isEmpty());
            btnEdit.setDisable(disableEditOrDeleteBtnsFlag);
            btnDelete.setDisable(disableEditOrDeleteBtnsFlag);
        });

        fieldName.textProperty().addListener((observable, oldValue, newValue) -> {
            // Если поле не пустое, активируем кнопку, иначе деактивируем
            disableEditOrDeleteBtnsFlag = (newValue.trim().isEmpty() && fieldID.getText().isEmpty());
            btnEdit.setDisable(disableEditOrDeleteBtnsFlag);
            btnDelete.setDisable(disableEditOrDeleteBtnsFlag);
        });

        fieldPrice.textProperty().addListener((observable, oldValue, newValue) -> {
            // Если поле не пустое, активируем кнопку, иначе деактивируем
            disableEditOrDeleteBtnsFlag = (newValue.trim().isEmpty() && fieldID.getText().isEmpty());
            btnEdit.setDisable(disableEditOrDeleteBtnsFlag);
            btnDelete.setDisable(disableEditOrDeleteBtnsFlag);
        });

        imageUploadButton.setOnAction(event -> openFileChooser());

    }



    private void openFileChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        File file = fileChooser.showOpenDialog(null);

        if (file != null && !fieldID.getText().isEmpty()) {
            displayImage(file);

            String productId = fieldID.getText().trim(); // Изменено на String
            saveImageToDatabase(file, productId); // Передаем productId как String
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Информация!");
            alert.setHeaderText("Для установки изображения выберите товар");
            alert.showAndWait();
        }
    }

    private void displayImage(File file) {
        Image image = new Image(file.toURI().toString());
        imageView.setImage(image);
    }

    private void saveImageToDatabase(File file, String productId) {
        primaryDatabaseManager.saveProductImage(file, productId); // Убедитесь, что передаете String
    }

    private void loadImageFromDatabase(String productId) {
        imageView.setImage(primaryDatabaseManager.getProductImage(productId));
    }


}