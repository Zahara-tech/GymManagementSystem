
import javax.swing.*;
import java.awt.*;

public class TrainerDialog extends JDialog {
    private JTextField tfName = new JTextField(20);
    private JTextArea taBio = new JTextArea(5, 20);
    
    // --- New Fields ---
    private JComboBox<Trainer.PayType> cbPayType = new JComboBox<>(Trainer.PayType.values());
    private JTextField tfPayRate = new JTextField(10);
    
    private boolean succeeded = false;
    private Trainer trainer;

    public TrainerDialog(Frame parent, Trainer t) {
        super(parent, (t == null ? "Add Trainer" : "Edit Trainer"), true);
        this.trainer = (t == null ? new Trainer() : t);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel("Name:"), c);
        c.gridx = 1; c.gridy = 0; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(tfName, c);

        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.NORTHWEST;
        p.add(new JLabel("Bio:"), c);
        c.gridx = 1; c.gridy = 1; c.fill = GridBagConstraints.BOTH;
        p.add(new JScrollPane(taBio), c);
        
        // --- Add New Fields to Dialog ---
        c.gridx = 0; c.gridy = 2; c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel("Pay Type:"), c);
        c.gridx = 1; c.gridy = 2; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(cbPayType, c);
        
        c.gridx = 0; c.gridy = 3; c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel("Pay Rate:"), c);
        c.gridx = 1; c.gridy = 3; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(tfPayRate, c);
        // ---
        
        // Set values from existing trainer
        tfName.setText(trainer.getName());
        taBio.setText(trainer.getBio());
        cbPayType.setSelectedItem(trainer.getPayType());
        tfPayRate.setText(String.valueOf(trainer.getPayRate()));
        
        // Add a small hint text
        c.gridx = 1; c.gridy = 4; c.anchor = GridBagConstraints.WEST;
        JLabel hint = new JLabel("(Rate is annual for SALARY, per-class for PER_CLASS)");
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 10f));
        p.add(hint, c);
        // ---

        JButton btnOk = new JButton("Save");
        btnOk.setForeground(Color.BLACK);
        btnOk.setBackground(new Color(200, 230, 255));
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setForeground(Color.BLACK);
        btnCancel.setBackground(new Color(230, 230, 230));

        btnOk.addActionListener(e -> {
            String name = tfName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(TrainerDialog.this, "Name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                double payRate = Double.parseDouble(tfPayRate.getText().trim());
                if (payRate <= 0) throw new Exception();

                trainer.setName(name);
                trainer.setBio(taBio.getText().trim());
                trainer.setPayType((Trainer.PayType) cbPayType.getSelectedItem());
                trainer.setPayRate(payRate);
                
                succeeded = true;
                dispose();
            } catch (Exception ex) {
                 JOptionPane.showMessageDialog(TrainerDialog.this, "Pay Rate must be a valid positive number.", "Error", JOptionPane.ERROR_MESSAGE);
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
    public Trainer getTrainer() { return trainer; }
}