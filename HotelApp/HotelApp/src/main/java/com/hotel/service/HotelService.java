package com.hotel.service;

import com.hotel.db.BookingDAO;
import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.model.Service;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

// Данные отеля в памяти программы (коллекции).
// Загружаются из базы один раз и используются на странице «Новое бронирование».
public class HotelService {

    private List<Room> rooms = new ArrayList<>();                    // List — все номера
    private Map<String, List<Room>> roomsByType = new TreeMap<>();   // Map — тип номера -> номера этого типа
    private Set<String> roomTypes = new TreeSet<>();                 // Set — типы номеров без повторов
    private List<Guest> guests = new ArrayList<>();                  // List — все гости
    private List<Service> services = new ArrayList<>();              // List — все услуги

    // Загрузка из базы. Вызывается в ФОНОВОМ потоке (см. BookingPanel)
    public void reload() throws SQLException {
        List<Room> newRooms = BookingDAO.getRooms();
        List<Guest> newGuests = BookingDAO.getGuests();
        List<Service> newServices = BookingDAO.getServices();
        fill(newRooms, newGuests, newServices);
    }

    // Раскладываем данные по коллекциям.
    // synchronized — чтобы окно не читало коллекции, пока фоновый поток их заполняет
    synchronized void fill(List<Room> newRooms, List<Guest> newGuests, List<Service> newServices) {
        rooms = newRooms;
        guests = newGuests;
        services = newServices;

        roomTypes = new TreeSet<>();
        roomsByType = new TreeMap<>();
        for (Room room : rooms) {                       // перебор for-each
            roomTypes.add(room.getType());              // повтор типа в Set не добавится

            List<Room> list = roomsByType.get(room.getType());
            if (list == null) {                         // такого типа ещё нет в Map — добавляем
                list = new ArrayList<>();
                roomsByType.put(room.getType(), list);
            }
            list.add(room);
        }
    }

    // ================= ПОИСК И ОТОБРАЖЕНИЕ =================

    // Типы номеров для JComboBox (отсортированы по алфавиту благодаря TreeSet)
    public synchronized Set<String> getRoomTypes() {
        return new TreeSet<>(roomTypes);
    }

    public synchronized List<Guest> getGuests() {
        return new ArrayList<>(guests);
    }

    public synchronized List<Service> getServices() {
        return new ArrayList<>(services);
    }

    // Поиск гостей по части ФИО или телефона
    public synchronized List<Guest> findGuests(String text) {
        String query = text.trim().toLowerCase();
        List<Guest> result = new ArrayList<>();
        for (Guest g : guests) {
            String phone = g.getPhone() == null ? "" : g.getPhone();
            if (g.getFullName().toLowerCase().contains(query) || phone.contains(query)) {
                result.add(g);
            }
        }
        return result;
    }

    // Свободные номера нужного типа на даты [checkIn; checkIn + nights)
    public List<Room> getFreeRooms(String type, LocalDate checkIn, int nights) throws SQLException {
        Set<Integer> busy = BookingDAO.getBusyRoomIds(
                Date.valueOf(checkIn), Date.valueOf(checkIn.plusDays(nights)));

        List<Room> result;
        synchronized (this) {
            List<Room> ofType = roomsByType.get(type);
            result = ofType == null ? new ArrayList<>() : new ArrayList<>(ofType);
        }

        // удаляем из списка занятые номера с помощью Iterator
        Iterator<Room> it = result.iterator();
        while (it.hasNext()) {
            Room room = it.next();
            if (busy.contains(room.getId())) {
                it.remove();
            }
        }
        return result;
    }

    // Свободен ли конкретный номер на эти даты
    public boolean isRoomFree(Room room, LocalDate checkIn, int nights) throws SQLException {
        Set<Integer> busy = BookingDAO.getBusyRoomIds(
                Date.valueOf(checkIn), Date.valueOf(checkIn.plusDays(nights)));
        return !busy.contains(room.getId());
    }
}
