package com.hotel.controller;

import javax.swing.table.DefaultTableModel;

// Паттерн Observer: «подписчик» на изменения данных.
// Controller сообщает всем подписчикам, что данные загрузились или изменились.
// Подписчики: Dashboard (обновляет таблицу) и BookingPanel (обновляет списки гостей и номеров).
public interface DataListener {

    // Началась загрузка (можно показать «Загрузка...»)
    default void onLoadingStarted() {
    }

    // Данные загружены: таблица и числа для карточек статистики
    void onDataChanged(DefaultTableModel model, String[] stats);

    // Произошла ошибка
    default void onError(String message) {
    }
}
