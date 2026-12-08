package com.hotel.model;

// Дополнительная услуга отеля (строка из таблицы services)
public class Service {
    private final int id;
    private final String name;
    private final double price;

    public Service(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return name + " (" + (int) price + " тг)";
    }
}
