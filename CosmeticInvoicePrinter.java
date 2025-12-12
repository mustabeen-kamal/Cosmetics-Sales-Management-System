
package cosmetics_sales_management_system;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CosmeticInvoicePrinter extends JPanel {
    private Sale sale;
    private static final int RECEIPT_WIDTH = 350;

    public CosmeticInvoicePrinter(Sale sale) {
        this.sale = sale;
        setPreferredSize(new Dimension(RECEIPT_WIDTH, calculateHeight()));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }

    private int calculateHeight() {
        int baseHeight = 250; // للعناصر الثابتة
        int itemHeight = sale.getItems().size() * 25;
        return baseHeight + itemHeight;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawReceipt(g2d);
    }

    private void drawReceipt(Graphics2D g2d) {
        int x = 20;
        int y = 30;

        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        String title = "COSMETIC RECEIPT";
        int titleWidth = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, (getWidth() - titleWidth) / 2, y);
        y += 25;

        String description = "Thank you for shopping with us!";
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        int descWidth = g2d.getFontMetrics().stringWidth(description);
        g2d.drawString(description, (getWidth() - descWidth) / 2, y);
        y += 30;

        g2d.drawLine(x, y, getWidth() - x, y);
        y += 30;

        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("Receipt No : " + sale.getSaleId(), x, y);
        y += 20;

        String timestamp = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        g2d.drawString("Date/Time: " + timestamp, x, y);
        y += 20;

        g2d.drawLine(x, y, getWidth() - x, y);
        y += 20;

        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("Item x Qty", x, y);
        g2d.drawString("Price ($)", getWidth() - x - 50, y);
        y += 20;

        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        for (SaleItem item : sale.getItems()) {
            String itemText = item.getProductName() + " x " + item.getQuantity();
            if (itemText.length() > 25) itemText = itemText.substring(0, 22) + "...";
            g2d.drawString(itemText, x, y);
            g2d.drawString(String.format("%.2f $", item.getSubtotal()), getWidth() - x - 50, y);
            y += 25;
        }

        y += 10;
        g2d.drawLine(x, y, getWidth() - x, y);
        y += 20;

        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("Total", x, y);
        g2d.drawString(String.format("%.2f $", sale.getTotalAmount()), getWidth() - x - 50, y);
        y += 30;

        g2d.drawLine(x, y, getWidth() - x, y);
        y += 30;

        g2d.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 10));
        String lastLine = " \" NO RETURN. NO EXCHANGE. \" ";
        int strWidth = g2d.getFontMetrics().stringWidth(lastLine);
        g2d.drawString(lastLine, (getWidth() - strWidth) / 2, y);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(RECEIPT_WIDTH, calculateHeight());
    }
}