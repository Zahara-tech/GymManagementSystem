
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class ExpenseDialog extends JDialog {

    // Back to using a simple JTextField
    private JTextField tfDate; 
    private JTextField tfAmount = new JTextField(10);
    private JComboBox<Expense.ExpenseCategory> cbCategory = new JComboBox<>(Expense.ExpenseCategory.values());
    private JTextArea taDescription = new JTextArea(3, 20);
    
    private boolean succeeded = false;
    private Expense expense;

    public ExpenseDialog(Frame parent, Expense ex) {
        super(parent, (ex == null ? "Add Expense" : "Edit Expense"), true);
        this.expense = (ex == null ? new Expense() : ex);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        // Ask the user for the format
        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Date (YYYY-MM-DD):"), c);
        // Initialize the text field with the expense's date
        tfDate = new JTextField(expense.getDate().toString(), 10);
        c.gridx = 1; c.gridy = 0; p.add(tfDate, c);

        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Amount:"), c);
        c.gridx = 1; c.gridy = 1; p.add(tfAmount, c);
        
        c.gridx = 0; c.gridy = 2; p.add(new JLabel("Category:"), c);
        c.gridx = 1; c.gridy = 2; p.add(cbCategory, c);

        c.gridx = 0; c.gridy = 3; c.anchor = GridBagConstraints.NORTHWEST;
        p.add(new JLabel("Description:"), c);
        c.gridx = 1; c.gridy = 3; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(new JScrollPane(taDescription), c);

        if (ex != null) {
            tfAmount.setText(String.valueOf(ex.getAmount()));
            cbCategory.setSelectedItem(ex.getCategory());
            taDescription.setText(ex.getDescription());
        }

        JButton btnOk = new JButton("Save");
        btnOk.setBackground(new Color(200, 230, 255));
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBackground(new Color(230, 230, 230));

        btnOk.addActionListener(e -> {
            try {
                // Parse the date from the text field
                LocalDate date = LocalDate.parse(tfDate.getText().trim());
                
                double amount = Double.parseDouble(tfAmount.getText().trim());
                if (amount <= 0) throw new Exception("Amount must be positive.");
                
                expense.setDate(date);
                expense.setAmount(amount);
                expense.setCategory((Expense.ExpenseCategory) cbCategory.getSelectedItem());
                expense.setDescription(taDescription.getText().trim());
                succeeded = true;
                dispose();
            } catch (Exception ex1) {
                // This will catch bad date formats (like "12/05/2025") or bad numbers
                JOptionPane.showMessageDialog(ExpenseDialog.this, "Invalid input: " + ex1.getMessage() + "\nPlease use YYYY-MM-DD format for date.", "Error", JOptionPane.ERROR_MESSAGE);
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
    public Expense getExpense() { return expense; }
}