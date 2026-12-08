package com.hotel.db;

import javax.swing.table.DefaultTableModel;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

// Универсальные CRUD-операции с базой: SELECT, INSERT, UPDATE, DELETE.
// Работают с любой таблицей — SQL-запрос передаётся параметром.
public class DAO {

    // Если базы hotel_db ещё нет — создаём её (другие базы не трогаем)
    public static void createDatabaseIfNeeded() throws SQLException {
        try (Connection c = DBConnection.getInstance().getServerConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1 FROM pg_database WHERE datname = '" + DBConnection.DB_NAME + "'")) {
            if (!rs.next()) {
                st.execute("CREATE DATABASE " + DBConnection.DB_NAME);
            }
        }
    }

    // Если таблиц ещё нет — создаём их из schema.sql
    public static void createTablesIfNeeded() throws SQLException, IOException {
        createDatabaseIfNeeded();
        try (Connection c = DBConnection.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT to_regclass('rooms')")) {
            rs.next();
            if (rs.getString(1) == null) {
                createTables();
            }
        }
    }

    // Создаёт все таблицы заново с тестовыми данными
    public static void createTables() throws SQLException, IOException {
        try (InputStream in = DAO.class.getResourceAsStream("/schema.sql");
             Connection c = DBConnection.getInstance().getConnection();
             Statement st = c.createStatement()) {
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            st.execute(sql);
        }
    }

    // Подставляем значения вместо знаков ?
    private static void setParams(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    // INSERT, UPDATE, DELETE — возвращает число изменённых строк
    public static int update(String sql, Object... params) throws SQLException {
        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            setParams(ps, params);
            return ps.executeUpdate();
        }
    }

    // SELECT — возвращает модель для JTable (колонки + строки)
    public static DefaultTableModel select(String sql, Object... params) throws SQLException {
        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            setParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int cols = md.getColumnCount();

                // названия колонок
                String[] names = new String[cols];
                for (int i = 0; i < cols; i++) {
                    names[i] = md.getColumnLabel(i + 1);
                }

                // модель таблицы, в которой ячейки нельзя редактировать напрямую
                DefaultTableModel model = new DefaultTableModel(names, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }

                    // тип колонки нужен, чтобы числа сортировались как числа
                    @Override
                    public Class<?> getColumnClass(int column) {
                        if (getRowCount() > 0 && getValueAt(0, column) != null) {
                            return getValueAt(0, column).getClass();
                        }
                        return Object.class;
                    }
                };

                // строки
                while (rs.next()) {
                    Object[] row = new Object[cols];
                    for (int i = 0; i < cols; i++) {
                        row[i] = rs.getObject(i + 1);
                        if (row[i] instanceof java.sql.Date) {
                            row[i] = row[i].toString(); // дата в виде 2026-11-20
                        }
                    }
                    model.addRow(row);
                }
                return model;
            }
        }
    }

    // Одна строка таблицы по id (нужна, чтобы заполнить форму редактирования)
    public static Object[] findById(String sql, int id) throws SQLException {
        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int cols = rs.getMetaData().getColumnCount();
                Object[] row = new Object[cols];
                for (int i = 0; i < cols; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                return row;
            }
        }
    }

    // Одно значение (для карточек статистики: COUNT, SUM)
    public static String value(String sql) throws SQLException {
        try (Connection c = DBConnection.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getString(1);
        }
    }

    // Числа для карточек статистики: номеров, гостей, бронирований, доход от услуг
    public static String[] getStats() throws SQLException {
        return new String[]{
                value("SELECT COUNT(*) FROM rooms"),
                value("SELECT COUNT(*) FROM guests"),
                value("SELECT COUNT(*) FROM bookings"),
                value("SELECT COALESCE(SUM(s.price * bs.quantity), 0)::int " +
                      "FROM booking_services bs JOIN services s ON bs.service_id = s.id")
        };
    }
}
