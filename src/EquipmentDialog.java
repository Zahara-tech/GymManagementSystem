
import javax.swing.*;
import java.awt.*;

public class EquipmentDialog extends JDialog {
    private JTextField tfName = new JTextField(20);
    private JTextField tfQuantity = new JTextField(5);
    private JComboBox<Equipment.EquipmentStatus> cbStatus = new JComboBox<>(Equipment.EquipmentStatus.values());
    private boolean succeeded = false;
    private Equipment equipment;

    public EquipmentDialog(Frame parent, Equipment eq) {
        super(parent, (eq == null ? "Add Equipment" : "Edit Equipment"), true);
        this.equipment = (eq == null ? new Equipment() : eq);

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JLabel("Name:")); p.add(tfName);
        p.add(new JLabel("Quantity:")); p.add(tfQuantity);
        p.add(new JLabel("Status:")); p.add(cbStatus);

        if (eq != null) {
            tfName.setText(eq.getName());
            tfQuantity.setText(String.valueOf(eq.getQuantity()));
            cbStatus.setSelectedItem(eq.getStatus());
        } else {
            tfQuantity.setText("1");
            cbStatus.setSelectedItem(Equipment.EquipmentStatus.GOOD);
        }

        JButton btnOk = new JButton("Save");
        btnOk.setForeground(Color.BLACK);
        btnOk.setBackground(new Color(200, 230, 255));
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setForeground(Color.BLACK);
        btnCancel.setBackground(new Color(230, 230, 230));

        btnOk.addActionListener(e -> {
            try {
                String name = tfName.getText().trim();
                if (name.isEmpty()) {
                    throw new Exception("Name cannot be empty.");
                }
                int quantity = Integer.parseInt(tfQuantity.getText().trim());
                if (quantity <= 0) {
                     throw new Exception("Quantity must be positive.");
                }
                
                equipment.setName(name);
                equipment.setQuantity(quantity);
                equipment.setStatus((Equipment.EquipmentStatus) cbStatus.getSelectedItem());
                succeeded = true;
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(EquipmentDialog.this, "Please provide valid inputs: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
    public Equipment getEquipment() { return equipment; }
}