
import javax.swing.*;
import java.awt.*;

public class InventoryDialog extends JDialog {

    private JTextField tfName = new JTextField(20);
    private JTextField tfPrice = new JTextField(10);
    private JTextField tfStock = new JTextField(10);
    
    private boolean succeeded = false;
    private InventoryItem item;

    public InventoryDialog(Frame parent, InventoryItem item) {
        super(parent, (item == null ? "Add Item" : "Edit Item"), true);
        this.item = (item == null ? new InventoryItem() : item);

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JLabel("Item Name:")); p.add(tfName);
        p.add(new JLabel("Price:")); p.add(tfPrice);
        p.add(new JLabel("Stock Quantity:")); p.add(tfStock);

        if (item != null) {
            tfName.setText(item.getName());
            tfPrice.setText(String.valueOf(item.getPrice()));
            tfStock.setText(String.valueOf(item.getStockQuantity()));
        }

        JButton btnOk = new JButton("Save");
        btnOk.setBackground(new Color(200, 230, 255));
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBackground(new Color(230, 230, 230));

        btnOk.addActionListener(e -> {
            try {
                String name = tfName.getText().trim();
                if (name.isEmpty()) throw new Exception("Name is required.");
                
                double price = Double.parseDouble(tfPrice.getText().trim());
                int stock = Integer.parseInt(tfStock.getText().trim());
                
                if (price <= 0 || stock < 0) {
                    throw new Exception("Price must be positive and stock cannot be negative.");
                }
                
                this.item.setName(name);
                this.item.setPrice(price);
                this.item.setStockQuantity(stock);
                
                succeeded = true;
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(InventoryDialog.this, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnCancel.addActionListener(e -> { succeeded = false; dispose(); });

        JPanel bp = new JPanel();
        bp.add(btnOk);
        bp.add(btnCancel);
        getContentPane().add(p, BorderLayout.CENTER);
        getContentPane().add(bp, BorderLayout.PAGE_END);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    public boolean isSucceeded() { return succeeded; }
    public InventoryItem getItem() { return item; }
}