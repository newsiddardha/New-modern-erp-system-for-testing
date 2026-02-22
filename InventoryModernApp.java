/* Fixed version: string literals and Timer class corrected */

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class InventoryModernApp {
    private static final String[] COLUMN_NAMES = {
            "SKU", "Item Name", "Quantity", "Cost Price", "Selling Price",
            "Category", "Location", "Min Stock Threshold"
    };

    private JFrame frame;
    private DefaultTableModel model;
    private JTable inventoryTable;
    private TableRowSorter<DefaultTableModel> sorter;
    private java.util.List<SaleRecord> salesLog = new ArrayList<>();
    private int skuCounter = 1;

    private CardLayout mainCards = new CardLayout();
    private JPanel mainPanel = new JPanel(mainCards);

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(new FlatDarkLaf()); }
        catch (Exception ex) { System.err.println("FlatLaf failed"); }
        SwingUtilities.invokeLater(() -> new InventoryModernApp().createAndShowGUI());
    }

    private void createAndShowGUI() {
        frame = new JFrame("Inventory — Modern UI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 720);

        model = new DefaultTableModel(COLUMN_NAMES, 0);
        inventoryTable = new JTable(model);
        sorter = new TableRowSorter<>(model);
        inventoryTable.setRowSorter(sorter);

        mainPanel.add(buildInventoryPanel(), "INVENTORY");
        mainCards.show(mainPanel, "INVENTORY");
        frame.add(mainPanel);
        frame.setVisible(true);
    }

    private JPanel buildInventoryPanel(){
        JPanel container = new JPanel(new BorderLayout());
        JTextArea out = new JTextArea();
        container.add(new JScrollPane(out), BorderLayout.CENTER);

        JButton test = new JButton("Test Report");
        test.addActionListener(e -> {
            int total = model.getRowCount();
            double value = 0;
            StringBuilder low = new StringBuilder();

            for (int i=0;i<model.getRowCount();i++){
                int q = Integer.parseInt(model.getValueAt(i,2).toString());
                double c = Double.parseDouble(model.getValueAt(i,3).toString());
                int mn = Integer.parseInt(model.getValueAt(i,7).toString());
                value += q*c;
                if (q<=mn) low.append(model.getValueAt(i,0)).append(" - ")
                        .append(model.getValueAt(i,1)).append("\n");
            }

            out.setText(
                    "Total items: " + total + "\n" +
                    "Total inventory value: $" + String.format("%.2f", value) + "\n" +
                    "Low stock:\n" +
                    (low.length()==0 ? "None" : low.toString())
            );
        });

        container.add(test, BorderLayout.SOUTH);
        return container;
    }

    private void showAnimatedDialog(String title, String message){
        JDialog d = new JDialog(frame, title, true);
        JTextArea ta = new JTextArea(message);
        d.add(ta);
        d.pack();
        d.setLocationRelativeTo(frame);

        Timer t = new Timer(12, null);
        final float[] op = {0f};
        t.addActionListener(ev -> {
            op[0]+=0.06f;
            if(op[0]>=1f){ d.setOpacity(1f); t.stop(); }
            else d.setOpacity(op[0]);
        });
        t.start();
        d.setVisible(true);
    }

    private static class SaleRecord{
        String sku,name,category,timestamp; int quantity; double sellingPrice;
        SaleRecord(String sku,String name,String category,int quantity,double sellingPrice,String timestamp){
            this.sku=sku; this.name=name; this.category=category; this.quantity=quantity; this.sellingPrice=sellingPrice; this.timestamp=timestamp;
        }
    }
}
