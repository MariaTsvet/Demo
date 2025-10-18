package nntc.tsvetkova.isip.demotsvetkova;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.image.Image;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.prefs.Preferences;


public class DatabaseManager {
    private static String URL;
    private static String USER;
    private static String PASSWORD;
    private static String SCHEMA;

    private Preferences prefs;

    private Connection connection;

    // конструктор
    // создали для инициализации prefs на уровне всего класса
    public DatabaseManager() {
        prefs = Preferences.userNodeForPackage(DesktopApplication.class);
    }

    // Метод для подключения к базе данных
    public void connect() throws SQLException {

        URL = String.format(
                "jdbc:postgresql://%s:%s/%s?currentSchema=%s",
                prefs.get("subdAddress", "localhost"),
                prefs.get("subdPort", "5432"),
                prefs.get("subdDbname", "postgres"),
                prefs.get("subdSchema", "demo")
        );
        USER = prefs.get("subdUser", "postgres");
        PASSWORD = prefs.get("subdPassword", "0000");
        SCHEMA = prefs.get("subdSchema", "demo");

        connection = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("Успешно подключено к базе данных.");
    }

    // Метод для отключения от базы данных
    public void disconnect() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Соединение с базой данных закрыто.");
            } catch (SQLException e) {
                System.out.println("Ошибка при закрытии соединения: " + e.getMessage());
                // Показываем модальное окно с ошибкой
                Platform.runLater(() -> ErrorDialog.showError("Ошибка при закрытии соединения: ", e.getMessage()));
            }
        }
    }

    // Метод развёртывания таблиц базы данных
    public void ensureTablesExists() {
        String ddlQueries = String.format("""
                CREATE TABLE IF NOT EXISTS %s."order" (
                  	orderid serial4 NOT NULL,
                  	orderstatus text NOT NULL,
                  	orderdeliverydate timestamp NOT NULL,
                  	orderpickuppoint text NOT NULL,
                  	CONSTRAINT order_pkey PRIMARY KEY (orderid)
                  );

                  CREATE TABLE IF NOT EXISTS %s.product (
                  	productarticlenumber varchar(100) NOT NULL,
                  	productname text NOT NULL,
                  	productdescription text NOT NULL,
                  	productcategory text NOT NULL,
                  	productphoto bytea NOT NULL,
                  	productmanufacturer text NOT NULL,
                  	productcost numeric(19, 4) NOT NULL,
                  	productdiscountamount int2 NULL,
                  	productquantityinstock int4 NOT NULL,
                  	productstatus text NOT NULL,
                  	CONSTRAINT product_pkey PRIMARY KEY (productarticlenumber)
                  );
                
                  CREATE TABLE IF NOT EXISTS %s."role" (
                  	roleid int4 NOT NULL,
                  	rolename varchar(100) NOT NULL,
                  	CONSTRAINT role_pkey PRIMARY KEY (roleid)
                  );
 
                  CREATE TABLE IF NOT EXISTS %s."user" (
                  	userid serial4 NOT NULL,
                  	usersurname varchar(100) NOT NULL,
                  	username varchar(100) NOT NULL,
                  	userpatronymic varchar(100) NOT NULL,
                  	userlogin varchar(100) NOT NULL,
                  	userpassword varchar(100) NOT NULL,
                  	userrole int4 NOT NULL,
                  	CONSTRAINT user_pkey PRIMARY KEY (userid),
                  	CONSTRAINT user_userrole_fkey FOREIGN KEY (userrole) REFERENCES %s."role"(roleid)
                  );
                
                
                """, SCHEMA, SCHEMA, SCHEMA, SCHEMA, SCHEMA);


        try (Statement statement = connection.createStatement()) {
            statement.execute(ddlQueries);
            // statement.execute(dmlQueries); // Если нужно, то можно и DML запросы здесь запустить
            System.out.println("Проверка структуры базы данных завершена.");
        } catch (SQLException e) {
            System.out.println("Ошибка при проверке/создании таблицы: " + e.getMessage());
            // Показываем модальное окно с ошибкой
            Platform.runLater(() -> ErrorDialog.showError("Ошибка при проверке/создании таблицы: ", e.getMessage()));
        }
    }

    public void productsInsertData(String articleNumber, String name, String category, String description, int price) {
        String query = String.format("INSERT INTO %s (productarticlenumber, productname, productcategory, productdescription, productcost) VALUES (?, ?, ?, ?, ?)", SCHEMA.concat(".product"));

        try (var preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, articleNumber);
            preparedStatement.setString(2, name);
            preparedStatement.setString(3, category);
            preparedStatement.setString(4, description);
            preparedStatement.setInt(5, price);

            int rowsInserted = preparedStatement.executeUpdate();
            System.out.println("Добавлено строк: " + rowsInserted);
        } catch (SQLException e) {
            System.out.println("Ошибка при вставке данных: " + e.getMessage());
            // Показываем модальное окно с ошибкой
            Platform.runLater(() -> ErrorDialog.showError("Ошибка при вставке данных: ", e.getMessage()));
        }
    }


    public void productsUpdateData(String id, String name, String category, String description, int price) {
        String query = String.format("UPDATE %s SET productname=?, productcost=?, productcategory=?, productdescription=? WHERE productarticlenumber=?", SCHEMA.concat(".product"));

        System.out.println("QUERY:");
        System.out.println(query);

        try (var preparedStatement = connection.prepareStatement(query)) {
            // Устанавливаем параметры запроса
            preparedStatement.setString(1, name);
            preparedStatement.setInt(2, price);
            preparedStatement.setString(3, category);
            preparedStatement.setString(4, description);
            preparedStatement.setString(5, id);

            int rowsUpdated = preparedStatement.executeUpdate();
            System.out.println("Обновлено строк: " + rowsUpdated);
        } catch (SQLException e) {
            System.out.println("Ошибка при изменении данных: " + e.getMessage());
            // Показываем модальное окно с ошибкой
            Platform.runLater(() -> ErrorDialog.showError("Ошибка при изменении данных: ", e.getMessage()));
        }
    }

    public void productsDeleteData(String id) {
        String query = String.format("DELETE FROM %s WHERE productarticlenumber=?", SCHEMA.concat(".product"));

        try (var preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, id);
            int rowsDeleted = preparedStatement.executeUpdate();
            System.out.println("Удалено строк: " + rowsDeleted);
        } catch (SQLException e) {
            System.out.println("Ошибка при удалении данных: " + e.getMessage());
            // Показываем модальное окно с ошибкой
            Platform.runLater(() -> ErrorDialog.showError("Ошибка при удалении данных: ", e.getMessage()));
        }
    }

    public ObservableList<Product> productsSearchByName(String searchTerm) {
        ObservableList<Product> re = FXCollections.observableArrayList();

        // SQL-запрос с использованием LIKE для поиска по productname
        String query = String.format("SELECT productarticlenumber, productname, productcategory, productdescription, productcost FROM %s WHERE productname LIKE ?", SCHEMA.concat(".product"));

        try (var preparedStatement = connection.prepareStatement(query)) {
            // Устанавливаем параметр для поиска
            preparedStatement.setString(1, "%" + searchTerm + "%"); // Добавляем символы % для поиска

            try (var resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    re.add(new Product(
                            resultSet.getString("productarticlenumber"),
                            resultSet.getString("productname"),
                            resultSet.getString("productcategory"),
                            resultSet.getString("productdescription"),
                            resultSet.getInt("productcost")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Ошибка при выполнении запроса: " + e.getMessage());
            // Показываем модальное окно с ошибкой
            Platform.runLater(() -> ErrorDialog.showError("Ошибка при выполнении запроса: ", e.getMessage()));
        }

        return re;
    }


    // Пример: Получение данных
    public ObservableList<Product> productsFetchData() {

        ObservableList<Product> re = FXCollections.observableArrayList();

        String query = String.format("SELECT productarticlenumber, productname, productcategory, productdescription, productcost FROM %s", SCHEMA.concat(".product"));

        try (var preparedStatement = connection.prepareStatement(query);
             var resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                re.add(new Product(resultSet.getString("productarticlenumber"), resultSet.getString("productname"),  resultSet.getString("productcategory"),
                        resultSet.getString("productdescription"), resultSet.getInt("productcost")));
            }

        } catch (SQLException e) {
            System.out.println("Ошибка при выполнении запроса: " + e.getMessage());
            // Показываем модальное окно с ошибкой
            Platform.runLater(() -> ErrorDialog.showError("Ошибка при выполнении запроса: ", e.getMessage()));
        }
        return re;
    }


    public boolean saveProductImage(File file, String productId) {
        String query = "UPDATE " + SCHEMA.concat(".product") + " SET productphoto = ? WHERE productarticlenumber = ?";
        try (
                InputStream inputStream = new FileInputStream(file);
                var preparedStatement = connection.prepareStatement(query)
        ) {
            preparedStatement.setBinaryStream(1, inputStream, (int) file.length());
            preparedStatement.setString(2, productId); // productId должен быть строкой
            int affectedRows = preparedStatement.executeUpdate();
            return affectedRows > 0;
        } catch (Exception e) {
            System.out.println("Ошибка при обновлении изображения: " + e.getMessage());
            // Показываем модальное окно с ошибкой
            Platform.runLater(() -> ErrorDialog.showError("Ошибка при обновлении изображения: ", e.getMessage()));
        }
        return false;
    }

    public Image getProductImage(String productId) {
        String query = "SELECT productphoto FROM " + SCHEMA.concat(".product") + " WHERE productarticlenumber = ?";
        try (var preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, productId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                InputStream inputStream = resultSet.getBinaryStream("productphoto");
                if (inputStream != null) {
                    return new Image(inputStream);
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка при получении изображения: " + e.getMessage());
            // Показываем модальное окно с ошибкой
            Platform.runLater(() -> ErrorDialog.showError("Ошибка при получении изображения: ", e.getMessage()));
        }
        InputStream defaultImageStream = getClass().getResourceAsStream("/noimage.jpg");
        return new Image(Objects.requireNonNull(defaultImageStream));
    }
}
