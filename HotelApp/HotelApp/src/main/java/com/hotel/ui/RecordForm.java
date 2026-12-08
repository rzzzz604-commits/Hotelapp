package com.hotel.ui;

import com.hotel.model.Model;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;

// Форма добавления / изменения записи и проверка введённых данных.
// Вынесена из Dashboard в отдельный класс, чтобы Dashboard не разрастался (SRP).
public class RecordForm {

    // Показывает форму. old — старые значения (для Edit) или null (для Add).
    // Возвращает проверенные значения или null, если нажали «Отмена».
    public static Object[] show(Component parent, Model model, String title, Object[] old) {
        int n = model.labels.length;
        JPanel form = new JPanel(new GridLayout(n, 2, 10, 10));
        JTextField[] fields = new JTextField[n];
        for (int i = 0; i < n; i++) {
            JLabel label = new JLabel(model.labels[i] + (model.types[i] == 'o' ? "" : " *"));
            AppStyle.styleLabel(label);
            fields[i] = new JTextField(20);
            AppStyle.styleTextField(fields[i]);
            if (old != null && old[i] != null) {
                fields[i].setText(old[i].toString()); // заполняем текущими данными
            }
            form.add(label);
            form.add(fields[i]);
        }

        // показываем форму, пока данные не будут правильными или пока не нажмут «Отмена»
        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }
            Object[] values = validate(parent, model, fields);
            if (values != null) {
                return values;
            }
        }
    }

    // Проверяет поля формы. При ошибке показывает сообщение и возвращает null
    private static Object[] validate(Component parent, Model model, JTextField[] fields) {
        Object[] values = new Object[fields.length];
        for (int i = 0; i < fields.length; i++) {
            String text = fields[i].getText().trim();
            String name = model.labels[i];
            char type = model.types[i];

            if (text.isEmpty() && type != 'o') {
                error(parent, "Поле «" + name + "» не может быть пустым.");
                return null;
            }
            try {
                switch (type) {
                    case 's', 'o' -> values[i] = text;
                    case 'i' -> {
                        int number = Integer.parseInt(text);
                        if (number <= 0) {
                            error(parent, "Поле «" + name + "» должно быть больше 0.");
                            return null;
                        }
                        values[i] = number;
                    }
                    case 'n' -> {
                        BigDecimal number = new BigDecimal(text.replace(',', '.'));
                        if (number.compareTo(BigDecimal.ZERO) <= 0) {
                            error(parent, "Поле «" + name + "» должно быть больше 0.");
                            return null;
                        }
                        values[i] = number;
                    }
                    case 'd' -> values[i] = Date.valueOf(text);
                }
            } catch (NumberFormatException e) {
                error(parent, "В поле «" + name + "» нужно ввести число.");
                return null;
            } catch (IllegalArgumentException e) {
                error(parent, "В поле «" + name + "» неверная дата.\nФормат: ГГГГ-ММ-ДД, например 2026-11-20.");
                return null;
            }
        }

        // для бронирований: дата выезда должна быть позже даты заезда
        if (model.table.equals("bookings")) {
            Date checkIn = (Date) values[2];
            Date checkOut = (Date) values[3];
            if (!checkOut.after(checkIn)) {
                error(parent, "Дата выезда должна быть позже даты заезда.");
                return null;
            }
        }
        return values;
    }

    private static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
