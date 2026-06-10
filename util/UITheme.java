package util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * UITheme.java
 * Central color palette and style factory.
 * Import this in every GUI form to keep the look consistent.
 */
public class UITheme {

    // ── Primary Palette ─────────────────────────────────────────────────
    public static final Color PRIMARY       = new Color(0x1A237E);  // deep indigo
    public static final Color PRIMARY_DARK  = new Color(0x0D1257);
    public static final Color PRIMARY_LIGHT = new Color(0x534BAE);
    public static final Color ACCENT        = new Color(0x00BCD4);  // cyan accent
    public static final Color ACCENT2       = new Color(0xFF6F00);  // amber accent

    // ── Semantic Colors ──────────────────────────────────────────────────
    public static final Color SUCCESS  = new Color(0x2E7D32);  // green
    public static final Color DANGER   = new Color(0xC62828);  // red
    public static final Color WARNING  = new Color(0xF57F17);  // yellow
    public static final Color INFO     = new Color(0x0277BD);  // blue

    // ── Backgrounds ─────────────────────────────────────────────────────
    public static final Color BG_MAIN   = new Color(0xF5F7FA);
    public static final Color BG_CARD   = Color.WHITE;
    public static final Color BG_HEADER = PRIMARY;
    public static final Color BG_SIDEBAR= new Color(0x1A237E);
    public static final Color BG_ROW_ALT= new Color(0xE8EAF6);  // table row alt

    // ── Text ─────────────────────────────────────────────────────────────
    public static final Color TEXT_LIGHT = Color.WHITE;
    public static final Color TEXT_DARK  = new Color(0x212121);
    public static final Color TEXT_MUTED = new Color(0x757575);

    // ── Fonts ────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD,  14);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_INPUT  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BTN    = new Font("Segoe UI", Font.BOLD,  13);

    // ── Border ───────────────────────────────────────────────────────────
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xE0E0E0), 1),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );
    }

    // ── Factory Methods ───────────────────────────────────────────────────

    /** A styled primary button */
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BTN);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** A styled danger/delete button */
    public static JButton dangerButton(String text) {
        JButton btn = primaryButton(text);
        btn.setBackground(DANGER);
        return btn;
    }

    /** A styled success button */
    public static JButton successButton(String text) {
        JButton btn = primaryButton(text);
        btn.setBackground(SUCCESS);
        return btn;
    }

    /** A styled text field */
    public static JTextField styledTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(FONT_INPUT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBDBDBD), 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return tf;
    }

    /** A styled password field */
    public static JPasswordField styledPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        pf.setFont(FONT_INPUT);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBDBDBD), 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return pf;
    }

    /** Style a JTable to look professional */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(FONT_HEADER);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBorder(
            BorderFactory.createEmptyBorder(8, 10, 8, 10));
        table.setSelectionBackground(new Color(0xC5CAE9));
        table.setSelectionForeground(TEXT_DARK);
    }

    /** Alternating row colors in a table model */
    public static Color getRowColor(int row) {
        return (row % 2 == 0) ? BG_CARD : BG_ROW_ALT;
    }
}