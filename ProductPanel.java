/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;

import javax.swing.*;
import java.awt.*;

public class ProductPanel extends JPanel {

    public ProductPanel() {
        setLayout(new BorderLayout(8,8));
        UIStyleHelper.stylePanel(this, UIStyleHelper.LIGHT_GRAY);

        JTable table = new JTable();
        UIStyleHelper.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(5,2,6,6));
        UIStyleHelper.stylePanel(form, UIStyleHelper.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Products"));

        form.add(new JLabel("Name:")); form.add(new JTextField());
        form.add(new JLabel("Category:")); form.add(new JTextField());
        form.add(new JLabel("Price:")); form.add(new JTextField());
        form.add(new JLabel("Quantity:")); form.add(new JTextField());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton bAdd = new JButton("Add Product"); UIStyleHelper.stylePrimaryButton(bAdd);
        JButton bRefresh = new JButton("Refresh"); UIStyleHelper.stylePrimaryButton(bRefresh);
        actions.add(bAdd); actions.add(bRefresh);

        add(form, BorderLayout.SOUTH);
        add(actions, BorderLayout.NORTH);
    }
}