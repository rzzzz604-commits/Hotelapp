package com.hotel.service;

import com.hotel.db.BookingDAO;
import com.hotel.model.Booking;
import com.hotel.model.Room;
import com.hotel.model.Service;
import com.hotel.pricing.PriceStrategy;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// Бизнес-логика бронирования: расчёт цены и проверки перед сохранением.
// Окно (BookingPanel) только собирает данные и вызывает эти методы.
public class BookingService {

    private final HotelService hotelService;

    public BookingService(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    // Сумма выбранных услуг
    public double servicesSum(List<Service> chosen) {
        double sum = 0;
        for (Service s : chosen) {
            sum += s.getPrice();
        }
        return sum;
    }

    // Стоимость по выбранному тарифу (Strategy): окно не знает, как именно считается скидка
    public double calculatePrice(Room room, int nights, List<Service> chosen, PriceStrategy strategy) {
        return strategy.calculate(room.getPrice(), nights, servicesSum(chosen));
    }

    // Простые проверки данных бронирования (без обращения к базе)
    public void check(Booking booking) {
        if (booking.getGuest() == null) {
            throw new IllegalArgumentException("Выберите гостя.");
        }
        if (booking.getRoom() == null) {
            throw new IllegalArgumentException("Нет свободного номера — выберите другие даты или тип номера.");
        }
        if (booking.getCheckIn().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Дата заезда не может быть в прошлом.");
        }
    }

    // Проверки и сохранение. Возвращает id новой брони
    public int book(Booking booking) throws SQLException {
        check(booking);
        // повторная проверка прямо перед сохранением: номер могли занять, пока заполняли форму
        if (!hotelService.isRoomFree(booking.getRoom(), booking.getCheckIn(), booking.getNights())) {
            throw new IllegalArgumentException("Номер №" + booking.getRoom().getNumber()
                    + " уже занят на эти даты. Нажмите «Обновить» и выберите другой.");
        }
        return BookingDAO.saveBooking(booking);
    }
}
