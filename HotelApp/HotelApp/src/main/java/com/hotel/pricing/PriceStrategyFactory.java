package com.hotel.pricing;

// Паттерн Factory: создаёт нужный тариф по его названию из JComboBox.
// Окно не знает про классы тарифов — оно знает только название (меньше связанность).
// Чтобы добавить новый тариф (OCP), нужен новый класс и одна строка здесь — окно не меняется.
public class PriceStrategyFactory {

    // Названия тарифов для JComboBox
    public static final String[] NAMES = {"Обычный", "Постоянный гость", "Долгое проживание"};

    public static PriceStrategy create(String name) {
        switch (name) {
            case "Постоянный гость":
                return new RegularGuestPrice();
            case "Долгое проживание":
                return new LongStayPrice();
            default:
                return new StandardPrice();
        }
    }
}
