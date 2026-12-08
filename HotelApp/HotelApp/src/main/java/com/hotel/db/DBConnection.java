package com.hotel.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Подключение к базе данных.
// Паттерн Singleton: настройки читаются из файла db.properties ОДИН раз,
// и во всей программе используется один и тот же объект DBConnection.
// Пароль хранится в db.properties, а не в коде, — этот файл не загружается на GitHub (.gitignore).
public class DBConnection {

    public static final String DB_NAME = "hotel_db";

    private static DBConnection instance; // единственный объект

    private final String host;
    private final String port;
    private final String user;
    private final String password;

    // конструктор закрыт — создать объект можно только через getInstance()
    private DBConnection() {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            props.load(in);
        } catch (IOException e) {
            System.out.println("Файл db.properties не найден — используются настройки по умолчанию.");
        }
        host = props.getProperty("db.host", "localhost");
        port = props.getProperty("db.port", "5432");
        user = props.getProperty("db.user", "postgres");
        password = props.getProperty("db.password", "");
    }

    // synchronized — потому что к базе обращаются и главный поток, и фоновые потоки
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    // Подключение к нашей базе hotel_db
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(DB_NAME), user, password);
    }

    // Подключение к стандартной базе postgres (нужно только чтобы создать hotel_db)
    public Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(url("postgres"), user, password);
    }

    private String url(String database) {
        return "jdbc:postgresql://" + host + ":" + port + "/" + database;
    }
}
