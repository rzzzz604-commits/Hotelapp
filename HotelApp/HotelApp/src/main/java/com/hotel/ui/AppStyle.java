package com.hotel.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Единый дизайн всего приложения (розовая тема).
// Все цвета, шрифты и оформление компонентов задаются только здесь.
public class AppStyle {

    // ================= ЦВЕТА =================
    public static final Color BACKGROUND = new Color(253, 242, 247);  // фон окна — светло-розовый
    public static final Color ACCENT = new Color(232, 84, 140);       // основной цвет — розовый
    public static final Color SIDEBAR = new Color(122, 31, 82);       // боковое меню — сливовый
    public static final Color TEXT = new Color(60, 30, 45);           // основной цвет текста
    public static final Color TEXT_GRAY = new Color(160, 110, 135);   // приглушённый текст
    public static final Color TEXT_LIGHT = new Color(245, 200, 222);  // светлый текст в меню
    public static final Color DANGER = new Color(192, 38, 61);        // кнопка Delete
    public static final Color LIGHT_PINK = new Color(250, 221, 234);  // заголовок таблицы
    public static final Color BORDER = new Color(240, 200, 220);      // рамки
    public static final Color WHITE = Color.WHITE;

    // ================= ШРИФТЫ =================
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font LOGO_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font TEXT_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font BIG_NUMBER_FONT = new Font("Segoe UI", Font.BOLD, 22);

    // Общие настройки темы (вызываются один раз в Main)
    public static void setup() {
        UIManager.put("Component.focusColor", ACCENT);
        UIManager.put("Component.focusedBorderColor", ACCENT);
        UIManager.put("TextComponent.selectionBackground", LIGHT_PINK);
        UIManager.put("CheckBox.icon.selectedBackground", ACCENT);
        UIManager.put("RadioButton.icon.selectedBackground", ACCENT);
        UIManager.put("TabbedPane.underlineColor", ACCENT);
        UIManager.put("TabbedPane.hoverColor", LIGHT_PINK);
    }

    // ================= ЗАГОЛОВКИ И ТЕКСТ =================

    public static void styleTitle(JLabel label) {
        label.setFont(TITLE_FONT);
        label.setForeground(SIDEBAR);
    }

    public static void styleLabel(JLabel label) {
        label.setFont(TEXT_FONT);
        label.setForeground(TEXT);
    }

    // ================= КНОПКИ =================

    // Обычная кнопка (Add, Edit, Submit и т.д.)
    public static void styleButton(JButton b, Color color) {
        b.setFont(BOLD_FONT);
        b.setBackground(color);
        b.setForeground(WHITE);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(110, 34));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // Кнопка бокового меню
    public static void styleMenuButton(JButton b) {
        b.setFont(TEXT_FONT);
        b.setForeground(WHITE);
        b.setBackground(SIDEBAR);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // Подсветка выбранного пункта меню
    public static void setMenuButtonActive(JButton b, boolean active) {
        b.setBackground(active ? ACCENT : SIDEBAR);
    }

    // ================= КАРТОЧКИ =================

    // Карточка статистики: подпись сверху, большое число снизу
    public static JPanel createCard(String name, JLabel value) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        styleCard(card);
        JLabel label = new JLabel(name);
        label.setFont(TEXT_FONT);
        label.setForeground(TEXT_GRAY);
        value.setFont(BIG_NUMBER_FONT);
        value.setForeground(SIDEBAR);
        card.add(label);
        card.add(value);
        return card;
    }

    // Белая карточка с розовой рамкой
    public static void styleCard(JPanel panel) {
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(10, 15, 10, 15)));
    }

    // ================= ТАБЛИЦЫ =================

    public static void styleTable(JTable table) {
        table.setFont(TEXT_FONT);
        table.setRowHeight(28);
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(WHITE);
        table.setGridColor(BORDER);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        // заголовок таблицы
        table.getTableHeader().setFont(BOLD_FONT);
        table.getTableHeader().setBackground(LIGHT_PINK);
        table.getTableHeader().setForeground(SIDEBAR);
    }

    // ================= ТЕКСТОВЫЕ ПОЛЯ =================

    public static void styleTextField(JTextField field) {
        field.setFont(TEXT_FONT);
        field.setForeground(TEXT);
        field.setBackground(WHITE);
    }

    // ================= ComboBox, CheckBox, RadioButton =================

    public static void styleComboBox(JComboBox<?> box) {
        box.setFont(TEXT_FONT);
        box.setForeground(TEXT);
        box.setBackground(WHITE);
    }

    public static void styleCheckBox(JCheckBox box) {
        box.setFont(TEXT_FONT);
        box.setForeground(TEXT);
        box.setOpaque(false);
        box.setFocusPainted(false);
    }

    public static void styleRadioButton(JRadioButton rb) {
        rb.setFont(TEXT_FONT);
        rb.setForeground(TEXT);
        rb.setOpaque(false);
        rb.setFocusPainted(false);
    }

    // ================= Spinner, TextArea, ProgressBar =================

    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(TEXT_FONT);
        spinner.setPreferredSize(new Dimension(80, 30));
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(TEXT_FONT);
        area.setForeground(TEXT);
        area.setBackground(WHITE);
        area.setLineWrap(true);       // перенос длинных строк
        area.setWrapStyleWord(true);  // перенос по словам
        area.setBorder(new EmptyBorder(8, 8, 8, 8));
    }

    public static void styleProgressBar(JProgressBar bar) {
        bar.setFont(SMALL_FONT);
        bar.setForeground(ACCENT);
        bar.setBackground(LIGHT_PINK);
        bar.setStringPainted(true);   // показывать проценты
        bar.setPreferredSize(new Dimension(300, 22));
    }

    // ================= ВКЛАДКИ И ПРОКРУТКА =================

    public static void styleTabs(JTabbedPane tabs) {
        tabs.setFont(BOLD_FONT);
        tabs.setForeground(SIDEBAR);
        tabs.setBackground(WHITE);
    }

    public static void styleScrollPane(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16); // плавная прокрутка
    }
}
