package com.hotel.db;

import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.model.Service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Работа с базой для страницы «Новое бронирование»:
// читает номера, гостей и услуги в виде объектов и сохраняет бронирование.
public class BookingDAO {

    private static Connection connect() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }

    // Все номера -> List<Room>
    public static List<Room> getRooms() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        try (Connection c = connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, number, type, price FROM rooms ORDER BY number")) {
            while (rs.next()) {
                rooms.add(new Room(rs.getInt("id"), rs.getString("number"),
                        rs.getString("type"), rs.getDouble("price")));
            }
        }
        return rooms;
    }

    // Все гости -> List<Guest>
    public static List<Guest> getGuests() throws SQLException {
        List<Guest> guests = new ArrayList<>();
        try (Connection c = connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, full_name, phone FROM guests ORDER BY full_name")) {
            while (rs.next()) {
                guests.add(new Guest(rs.getInt("id"), rs.getString("full_name"), rs.getString("phone")));
            }
        }
        return guests;
    }

    // Все услуги -> List<Service>
    public static List<Service> getServices() throws SQLException {
        List<Service> services = new ArrayList<>();
        try (Connection c = connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name, price FROM services ORDER BY name")) {
            while (rs.next()) {
                services.add(new Service(rs.getInt("id"), rs.getString("name"), rs.getDouble("price")));
            }
        }
        return services;
    }

    // ID номеров, которые заняты на эти даты -> Set<Integer> (Set — потому что ID не повторяются).
    // Номер занят, если его бронь пересекается с нашими датами:
    // она начинается раньше нашего выезда И заканчивается позже нашего заезда.
    public static Set<Integer> getBusyRoomIds(Date checkIn, Date checkOut) throws SQLException {
        Set<Integer> busy = new HashSet<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT room_id FROM bookings WHERE check_in < ? AND check_out > ?")) {
            ps.setDate(1, checkOut);
            ps.setDate(2, checkIn);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    busy.add(rs.getInt("room_id"));
                }
            }
        }
        return busy;
    }

    // Сохраняет бронирование и его услуги.
    // Используется транзакция: либо сохраняется всё, либо ничего.
    public static int saveBooking(Booking booking) throws SQLException {
        try (Connection c = connect()) {
            c.setAutoCommit(false); // начало транзакции
            try {
                int bookingId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO bookings (guest_id, room_id, check_in, check_out) VALUES (?, ?, ?, ?) RETURNING id")) {
                    ps.setInt(1, booking.getGuest().getId());
                    ps.setInt(2, booking.getRoom().getId());
                    ps.setDate(3, Date.valueOf(booking.getCheckIn()));
                    ps.setDate(4, Date.valueOf(booking.getCheckOut()));
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        bookingId = rs.getInt(1); // id новой брони
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO booking_services (booking_id, service_id, quantity) VALUES (?, ?, 1)")) {
                    for (Service s : booking.getServices()) {
                        ps.setInt(1, bookingId);
                        ps.setInt(2, s.getId());
                        ps.executeUpdate();
                    }
                }

                c.commit(); // всё прошло успешно — сохраняем
                return bookingId;
            } catch (SQLException e) {
                c.rollback(); // ошибка — отменяем все изменения
                throw e;
            }
        }
    }
}
