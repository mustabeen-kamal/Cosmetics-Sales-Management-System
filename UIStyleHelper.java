/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;


import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UIStyleHelper {

    public static final Color LIGHT_GRAY = new Color(248, 249, 250);
    public static final Color WHITE = Color.WHITE;
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_FIELD = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);

    private UIStyleHelper() {}

    public static void stylePanel(JPanel panel, Color bg) {
        panel.setBackground(bg);
    }

    public static void styleTextField(JTextField tf) {
        tf.setFont(FONT_FIELD);
        tf.setBackground(WHITE);
        tf.setBorder(BorderFactory.createLineBorder(new Color(233, 236, 239), 2));
        tf.setForeground(new Color(44,44,44));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_FIELD);
        combo.setBackground(WHITE);
    }

    public static void stylePrimaryButton(JButton btn) {
        btn.setFont(FONT_BUTTON);
        btn.setBackground(new Color(225,48,108)); // pink
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
    }

    public static void styleEditButton(JButton btn) {
        btn.setFont(FONT_BUTTON);
        btn.setBackground(new Color(40,167,69)); // green
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
    }

    public static void styleDeleteButton(JButton btn) {
        btn.setFont(FONT_BUTTON);
        btn.setBackground(new Color(220,53,69)); // red
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
    }

    public static void styleTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setFont(FONT_FIELD);
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(44,44,44));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }
    
    
    public static void styleSecondaryButton(JButton btn) {
    btn.setFont(FONT_BUTTON);
    btn.setBackground(new Color(44, 44, 44)); // dark gray
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
}
}