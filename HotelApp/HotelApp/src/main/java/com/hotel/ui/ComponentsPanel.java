package com.hotel.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Страница «Компоненты»: заявка на бронирование с разными компонентами Swing.
// Кнопка Submit собирает все данные и показывает их в JOptionPane.
public class ComponentsPanel extends JPanel {

    // --- компоненты ---
    private final JComboBox<String> roomBox =
            new JComboBox<>(new String[]{"Стандарт — 25000 тг", "Полулюкс — 40000 тг", "Люкс — 65000 тг"});
    private final JSpinner nightsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));  // 1..30 ночей
    private final JSpinner guestsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 4, 1));   // 1..4 гостя

    private final JCheckBox breakfastBox = new JCheckBox("Завтрак (5000 тг)");
    private final JCheckBox transferBox = new JCheckBox("Трансфер из аэропорта (8000 тг)");
    private final JCheckBox spaBox = new JCheckBox("СПА (15000 тг)");

    private final JRadioButton cashRadio = new JRadioButton("Наличные", true);
    private final JRadioButton cardRadio = new JRadioButton("Банковская карта");
    private final JRadioButton kaspiRadio = new JRadioButton("Kaspi QR");

    private final JTextArea commentArea = new JTextArea(6, 30);
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JTabbedPane tabs = new JTabbedPane();

    // цены номеров (в том же порядке, что и в JComboBox)
    private final int[] roomPrices = {25000, 40000, 65000};

    public ComponentsPanel() {
        setLayout(new BorderLayout(0, 15));
        setBackground(AppStyle.BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // заголовок
        JLabel title = new JLabel("Заявка на бронирование");
        AppStyle.styleTitle(title);
        add(title, BorderLayout.NORTH);

        // вкладки
        AppStyle.styleTabs(tabs);
        tabs.addTab("Номер", createRoomTab());
        tabs.addTab("Услуги и оплата", createServicesTab());
        tabs.addTab("Комментарий", createCommentTab());
        add(tabs, BorderLayout.CENTER);

        // низ: прогресс заполнения + кнопки
        add(createBottom(), BorderLayout.SOUTH);

        addListeners();
        updateProgress();
    }

    // ================= ВКЛАДКА 1: номер =================

    private JPanel createRoomTab() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 15));
        AppStyle.styleCard(panel);

        AppStyle.styleComboBox(roomBox);
        AppStyle.styleSpinner(nightsSpinner);
        AppStyle.styleSpinner(guestsSpinner);

        panel.add(createLabel("Тип номера (JComboBox):"));
        panel.add(roomBox);
        panel.add(createLabel("Количество ночей (JSpinner):"));
        panel.add(nightsSpinner);
        panel.add(createLabel("Количество гостей (JSpinner):"));
        panel.add(guestsSpinner);

        return wrap(panel);
    }

    // ================= ВКЛАДКА 2: услуги и оплата =================

    private JPanel createServicesTab() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        AppStyle.styleCard(panel);

        // услуги — можно выбрать несколько (JCheckBox)
        JPanel services = new JPanel(new GridLayout(4, 1, 0, 8));
        services.setOpaque(false);
        services.add(createLabel("Доп. услуги (JCheckBox):"));
        for (JCheckBox box : new JCheckBox[]{breakfastBox, transferBox, spaBox}) {
            AppStyle.styleCheckBox(box);
            services.add(box);
        }

        // оплата — можно выбрать только один вариант (JRadioButton + ButtonGroup)
        JPanel payment = new JPanel(new GridLayout(4, 1, 0, 8));
        payment.setOpaque(false);
        payment.add(createLabel("Способ оплаты (JRadioButton):"));
        ButtonGroup group = new ButtonGroup();
        for (JRadioButton rb : new JRadioButton[]{cashRadio, cardRadio, kaspiRadio}) {
            AppStyle.styleRadioButton(rb);
            group.add(rb);
            payment.add(rb);
        }

        panel.add(services);
        panel.add(payment);
        return wrap(panel);
    }

    // ================= ВКЛАДКА 3: комментарий =================

    private JPanel createCommentTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        AppStyle.styleCard(panel);

        AppStyle.styleTextArea(commentArea);
        JScrollPane scroll = new JScrollPane(commentArea);
        AppStyle.styleScrollPane(scroll);

        panel.add(createLabel("Пожелания гостя (JTextArea):"), BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return wrap(panel);
    }

    // ================= НИЗ: прогресс и кнопки =================

    private JPanel createBottom() {
        JPanel bottom = new JPanel(new BorderLayout(15, 0));
        bottom.setOpaque(false);

        JPanel progressPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        progressPanel.setOpaque(false);
        progressPanel.add(createLabel("Заполнено (JProgressBar):"));
        AppStyle.styleProgressBar(progressBar);
        progressPanel.add(progressBar);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton clearBtn = new JButton("Clear");
        JButton submitBtn = new JButton("Submit");
        AppStyle.styleButton(clearBtn, AppStyle.TEXT_GRAY);
        AppStyle.styleButton(submitBtn, AppStyle.ACCENT);
        clearBtn.addActionListener(e -> clearForm());
        submitBtn.addActionListener(e -> submit());
        buttons.add(clearBtn);
        buttons.add(submitBtn);

        bottom.add(progressPanel, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);
        return bottom;
    }

    // ================= ПРОГРЕСС ЗАПОЛНЕНИЯ =================

    // При любом изменении в форме пересчитываем прогресс
    private void addListeners() {
        roomBox.addActionListener(e -> updateProgress());
        nightsSpinner.addChangeListener(e -> updateProgress());
        guestsSpinner.addChangeListener(e -> updateProgress());
        breakfastBox.addActionListener(e -> updateProgress());
        transferBox.addActionListener(e -> updateProgress());
        spaBox.addActionListener(e -> updateProgress());
        cashRadio.addActionListener(e -> updateProgress());
        cardRadio.addActionListener(e -> updateProgress());
        kaspiRadio.addActionListener(e -> updateProgress());
        // JTextArea: проверяем при каждом отпускании клавиши
        commentArea.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                updateProgress();
            }
        });
    }

    // 4 шага по 25%: номер, ночи > 1 или гостей > 1, услуги, комментарий
    private void updateProgress() {
        int progress = 25; // тип номера выбран всегда
        if ((int) nightsSpinner.getValue() > 1 || (int) guestsSpinner.getValue() > 1) progress += 25;
        if (breakfastBox.isSelected() || transferBox.isSelected() || spaBox.isSelected()) progress += 25;
        if (!commentArea.getText().trim().isEmpty()) progress += 25;
        progressBar.setValue(progress);
    }

    // ================= SUBMIT =================

    private void submit() {
        String room = (String) roomBox.getSelectedItem();
        int nights = (int) nightsSpinner.getValue();
        int guests = (int) guestsSpinner.getValue();

        // выбранные услуги и их сумма
        String services = "";
        int servicesSum = 0;
        if (breakfastBox.isSelected()) {
            services += "Завтрак; ";
            servicesSum += 5000 * nights; // завтрак каждый день
        }
        if (transferBox.isSelected()) {
            services += "Трансфер; ";
            servicesSum += 8000;
        }
        if (spaBox.isSelected()) {
            services += "СПА; ";
            servicesSum += 15000;
        }
        if (services.isEmpty()) services = "нет";

        // способ оплаты
        String payment = "Наличные";
        if (cardRadio.isSelected()) payment = "Банковская карта";
        if (kaspiRadio.isSelected()) payment = "Kaspi QR";

        String comment = commentArea.getText().trim();
        if (comment.isEmpty()) comment = "нет";

        int total = roomPrices[roomBox.getSelectedIndex()] * nights + servicesSum;

        String message = "Тип номера: " + room + "\n"
                + "Ночей: " + nights + "\n"
                + "Гостей: " + guests + "\n"
                + "Услуги: " + services + "\n"
                + "Оплата: " + payment + "\n"
                + "Комментарий: " + comment + "\n"
                + "Заполнено: " + progressBar.getValue() + "%\n\n"
                + "Итого к оплате: " + total + " тг";

        JOptionPane.showMessageDialog(this, message, "Данные заявки", JOptionPane.INFORMATION_MESSAGE);
    }

    // Очистить форму
    private void clearForm() {
        roomBox.setSelectedIndex(0);
        nightsSpinner.setValue(1);
        guestsSpinner.setValue(1);
        breakfastBox.setSelected(false);
        transferBox.setSelected(false);
        spaBox.setSelected(false);
        cashRadio.setSelected(true);
        commentArea.setText("");
        tabs.setSelectedIndex(0);
        updateProgress();
    }

    // ================= ВСПОМОГАТЕЛЬНЫЕ =================

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        AppStyle.styleLabel(label);
        return label;
    }

    // Карточка внутри вкладки с отступами вокруг
    private JPanel wrap(JPanel card) {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(AppStyle.BACKGROUND);
        outer.setBorder(new EmptyBorder(15, 15, 15, 15));
        outer.add(card, BorderLayout.NORTH);
        return outer;
    }
}
