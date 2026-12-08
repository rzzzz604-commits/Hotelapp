package com.hotel.model;

// Описание одной таблицы базы для CRUD-экрана:
// как её показывать в окне и какие поля есть в форме добавления/изменения
public class Model {
    public final String title;      // название раздела в окне
    public final String table;      // имя таблицы в базе
    public final String select;     // запрос для вывода в JTable (без ORDER BY)
    public final String search;     // по какому полю искать
    public final String[] labels;   // подписи полей формы
    public final String[] columns;  // поля таблицы в базе (в том же порядке)
    public final char[] types;      // тип поля: 's' — текст, 'o' — текст необязательный,
                       // 'n' — число (цена), 'i' — целое число, 'd' — дата

    Model(String title, String table, String select, String search,
          String[] labels, String[] columns, char[] types) {
        this.title = title;
        this.table = table;
        this.select = select;
        this.search = search;
        this.labels = labels;
        this.columns = columns;
        this.types = types;
    }

    // Все таблицы приложения
    public static final Model[] ALL = {
        new Model("Номера", "rooms",
            "SELECT id AS \"ID\", number AS \"Номер\", type AS \"Тип\", price AS \"Цена за ночь\" FROM rooms",
            "type",
            new String[]{"Номер комнаты", "Тип (Стандарт / Полулюкс / Люкс)", "Цена за ночь, тг"},
            new String[]{"number", "type", "price"},
            new char[]{'s', 's', 'n'}),

        new Model("Гости", "guests",
            "SELECT id AS \"ID\", full_name AS \"ФИО\", phone AS \"Телефон\", email AS \"Email\" FROM guests",
            "full_name",
            new String[]{"ФИО", "Телефон", "Email"},
            new String[]{"full_name", "phone", "email"},
            new char[]{'s', 'o', 'o'}),

        new Model("Услуги", "services",
            "SELECT id AS \"ID\", name AS \"Название\", price AS \"Цена\" FROM services",
            "name",
            new String[]{"Название услуги", "Цена, тг"},
            new String[]{"name", "price"},
            new char[]{'s', 'n'}),

        new Model("Бронирования", "bookings",
            "SELECT b.id AS \"ID\", g.full_name AS \"Гость\", r.number AS \"Номер\", " +
            "b.check_in AS \"Заезд\", b.check_out AS \"Выезд\" " +
            "FROM bookings b " +
            "JOIN guests g ON b.guest_id = g.id " +
            "JOIN rooms r ON b.room_id = r.id",
            "g.full_name",
            new String[]{"ID гостя", "ID номера", "Дата заезда (ГГГГ-ММ-ДД)", "Дата выезда (ГГГГ-ММ-ДД)"},
            new String[]{"guest_id", "room_id", "check_in", "check_out"},
            new char[]{'i', 'i', 'd', 'd'}),

        new Model("Услуги в бронировании", "booking_services",
            "SELECT bs.id AS \"ID\", bs.booking_id AS \"Бронь\", g.full_name AS \"Гость\", " +
            "s.name AS \"Услуга\", bs.quantity AS \"Кол-во\", s.price * bs.quantity AS \"Сумма\" " +
            "FROM booking_services bs " +
            "JOIN bookings b ON bs.booking_id = b.id " +
            "JOIN guests g ON b.guest_id = g.id " +
            "JOIN services s ON bs.service_id = s.id",
            "g.full_name",
            new String[]{"ID бронирования", "ID услуги", "Количество"},
            new String[]{"booking_id", "service_id", "quantity"},
            new char[]{'i', 'i', 'i'}),
    };

    // ---- SQL-запросы, собранные из описания таблицы ----

    public String insertSql() {   // INSERT INTO rooms (number, type, price) VALUES (?, ?, ?)
        String marks = "?, ".repeat(columns.length - 1) + "?";
        return "INSERT INTO " + table + " (" + String.join(", ", columns) + ") VALUES (" + marks + ")";
    }

    public String updateSql() {   // UPDATE rooms SET number = ?, type = ?, price = ? WHERE id = ?
        return "UPDATE " + table + " SET " + String.join(" = ?, ", columns) + " = ? WHERE id = ?";
    }

    public String deleteSql() {   // DELETE FROM rooms WHERE id = ?
        return "DELETE FROM " + table + " WHERE id = ?";
    }

    public String findByIdSql() { // SELECT number, type, price FROM rooms WHERE id = ?
        return "SELECT " + String.join(", ", columns) + " FROM " + table + " WHERE id = ?";
    }
}
