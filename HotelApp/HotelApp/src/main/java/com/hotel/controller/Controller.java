package com.hotel.controller;

import com.hotel.db.DAO;
import com.hotel.model.Model;

import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Логика CRUD. Не знает ничего про кнопки и окна:
// получает данные от Dashboard, работает с базой через DAO
// и сообщает подписчикам (Observer) о результате.
public class Controller {

    private final List<DataListener> listeners = new ArrayList<>(); // подписчики
    private Model current = Model.ALL[0]; // какая таблица сейчас открыта
    private String search = "";           // текст поиска
    private int loadNumber = 0;           // номер последней загрузки

    // ================= OBSERVER: подписка и оповещение =================

    public void addListener(DataListener listener) {
        listeners.add(listener);
    }

    void finishLoad(int number, DefaultTableModel table, String[] stats) {
        if (number != loadNumber) {
            return; // пришёл результат старой загрузки — он уже не нужен
        }
        for (DataListener l : listeners) {
            l.onDataChanged(table, stats);
        }
    }

    void notifyError(String message) {
        for (DataListener l : listeners) {
            l.onError(message);
        }
    }

    // ================= ТЕКУЩАЯ ТАБЛИЦА =================

    public Model getCurrent() {
        return current;
    }

    public void setCurrent(Model model) {
        current = model;
    }

    // ================= load() — загрузка в отдельном потоке =================

    public void load(String searchText) {
        search = searchText.trim();
        loadNumber++;
        for (DataListener l : listeners) {
            l.onLoadingStarted();
        }
        Thread thread = new Thread(new LoadTask(this, current, search, loadNumber), "LoadTask");
        thread.setDaemon(true); // поток закроется вместе с программой
        thread.start();
    }

    // Перезагрузить с тем же поиском (после добавления, изменения, удаления, бронирования)
    public void reload() {
        load(search);
    }

    // ================= add / edit / delete =================

    // Добавление. values — проверенные значения из формы
    public boolean add(Object[] values) {
        try {
            DAO.update(current.insertSql(), values);
            reload();
            return true;
        } catch (SQLException e) {
            notifyError("Не удалось добавить запись:\n" + e.getMessage());
            return false;
        }
    }

    // Текущие значения записи — чтобы заполнить форму редактирования
    public Object[] findById(int id) {
        try {
            return DAO.findById(current.findByIdSql(), id);
        } catch (SQLException e) {
            notifyError("Не удалось прочитать запись:\n" + e.getMessage());
            return null;
        }
    }

    // Редактирование выбранной записи
    public boolean edit(int id, Object[] values) {
        // к значениям формы добавляем id в конец — для WHERE id = ?
        Object[] params = new Object[values.length + 1];
        System.arraycopy(values, 0, params, 0, values.length);
        params[values.length] = id;
        try {
            DAO.update(current.updateSql(), params);
            reload();
            return true;
        } catch (SQLException e) {
            notifyError("Не удалось изменить запись:\n" + e.getMessage());
            return false;
        }
    }

    // Удаление выбранной записи
    public boolean delete(int id) {
        try {
            DAO.update(current.deleteSql(), id);
            reload();
            return true;
        } catch (SQLException e) {
            notifyError("Не удалось удалить запись:\n" + e.getMessage());
            return false;
        }
    }

    // Сброс базы к тестовым данным
    public boolean reset() {
        try {
            DAO.createTables();
            load("");
            return true;
        } catch (Exception e) {
            notifyError("Ошибка: " + e.getMessage());
            return false;
        }
    }
}
