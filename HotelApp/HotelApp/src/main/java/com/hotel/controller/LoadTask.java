package com.hotel.controller;

import com.hotel.db.DAO;
import com.hotel.model.Model;

import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;

// Многопоточность: загрузка таблицы из базы в ОТДЕЛЬНОМ потоке (Runnable).
// Пока идёт запрос к базе, окно не «зависает» — можно двигать его и нажимать кнопки.
public class LoadTask implements Runnable {

    private final Controller controller;
    private final Model model;
    private final String search;
    private final int number; // номер загрузки — чтобы старый результат не затёр новый

    public LoadTask(Controller controller, Model model, String search, int number) {
        this.controller = controller;
        this.model = model;
        this.search = search;
        this.number = number;
    }

    @Override
    public void run() {
        try {
            DefaultTableModel table;
            if (search.isEmpty()) {
                table = DAO.select(model.select + " ORDER BY 1");
            } else {
                table = DAO.select(model.select + " WHERE " + model.search + " ILIKE ? ORDER BY 1",
                        "%" + search + "%");
            }
            String[] stats = DAO.getStats();

            // Swing-компоненты можно менять только в главном потоке (EDT),
            // поэтому результат передаём туда через invokeLater
            SwingUtilities.invokeLater(() -> controller.finishLoad(number, table, stats));
        } catch (SQLException e) {
            SwingUtilities.invokeLater(() ->
                    controller.notifyError("Не удалось загрузить данные:\n" + e.getMessage()));
        }
    }
}
