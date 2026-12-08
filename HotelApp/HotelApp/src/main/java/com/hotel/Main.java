package com.hotel;

import com.formdev.flatlaf.FlatLightLaf;
import com.hotel.controller.Controller;
import com.hotel.db.DAO;
import com.hotel.service.BookingService;
import com.hotel.service.HotelService;
import com.hotel.ui.AppStyle;
import com.hotel.ui.Dashboard;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// Запуск приложения: создаём все части и соединяем их между собой
public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup(); // современный внешний вид окон
        AppStyle.setup();     // единая розовая тема

        SwingUtilities.invokeLater(() -> {
            try {
                DAO.createTablesIfNeeded(); // проверяем подключение и создаём таблицы при первом запуске
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Не удалось подключиться к базе данных:\n" + e.getMessage()
                                + "\n\nПроверьте, что PostgreSQL запущен и пароль в файле db.properties верный.",
                        "Ошибка подключения", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // зависимости создаются здесь и передаются через конструкторы (DIP)
            HotelService hotelService = new HotelService();
            BookingService bookingService = new BookingService(hotelService);
            Controller controller = new Controller();

            new Dashboard(controller, hotelService, bookingService).setVisible(true);
        });
    }
}
