package com.hotel.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Новое бронирование: кто, какой номер, когда и какие услуги.
// Создаётся на странице «Новое бронирование» и сохраняется в базу через BookingService.
public class Booking {
    private final Guest guest;
    private final Room room;
    private final LocalDate checkIn;
    private final int nights;
    private final List<Service> services; // выбранные услуги

    public Booking(Guest guest, Room room, LocalDate checkIn, int nights, List<Service> services) {
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.nights = nights;
        this.services = new ArrayList<>(services); // копия, чтобы список нельзя было изменить снаружи
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    // Дата выезда = дата заезда + количество ночей
    public LocalDate getCheckOut() {
        return checkIn.plusDays(nights);
    }

    public int getNights() {
        return nights;
    }

    public List<Service> getServices() {
        return services;
    }
}
