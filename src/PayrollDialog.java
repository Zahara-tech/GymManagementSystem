
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class PayrollDialog extends JDialog {

    private JTextField tfStartDate = new JTextField(10);
    private JTextField tfEndDate = new JTextField(10);
    private boolean succeeded = false;

    public PayrollDialog(Frame parent) {
        super(parent, "Generate Payroll", true);

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        p.add(new JLabel("Pay Period Start (YYYY-MM-DD):"));
        tfStartDate.setText(LocalDate.now().withDayOfMonth(1).toString());
        p.add(tfStartDate);
        
        p.add(new JLabel("Pay Period End (YYYY-MM-DD):"));
        tfEndDate.setText(LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()).toString());
        p.add(tfEndDate);
        
        JButton btnRun = new JButton("Run Payroll");
        btnRun.setBackground(new Color(160, 255, 160));
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBackground(new Color(230, 230, 230));
        
        btnRun.addActionListener(e -> {
            try {
                // Validate dates
                getStartDate();
                getEndDate();
                succeeded = true;
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(PayrollDialog.this, "Invalid date format. Please use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnCancel.addActionListener(e -> { succeeded = false; dispose(); });
        
        JPanel bp = new JPanel();
        bp.add(btnRun);
        bp.add(btnCancel);
        getContentPane().add(p, BorderLayout.CENTER);
        getContentPane().add(bp, BorderLayout.PAGE_END);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }
    
    public boolean isSucceeded() { return succeeded; }
    public LocalDate getStartDate() { return LocalDate.parse(tfStartDate.getText().trim()); }
    public LocalDate getEndDate() { return LocalDate.parse(tfEndDate.getText().trim()); }
}