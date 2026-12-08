package com.hotel.model;

// Номер отеля (строка из таблицы rooms)
public class Room {
    private final int id;
    private final String number;
    private final String type;
    private final double price; // цена за ночь

    public Room(int id, String number, String type, double price) {
        this.id = id;
        this.number = number;
        this.type = type;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public String getType() {
        return type;
    }

    public double getPrice() {
        return price;
    }

    // Так номер показывается в JComboBox
    @Override
    public String toString() {
        return "№" + number + " — " + (int) price + " тг/ночь";
    }
}
