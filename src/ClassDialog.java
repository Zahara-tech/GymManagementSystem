
import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Vector;

public class ClassDialog extends JDialog {

    private JTextField tfName = new JTextField(20);
    private JComboBox<Trainer> cbTrainer;
    private JTextField tfDateTime = new JTextField(16); // YYYY-MM-DD HH:MM
    private JSpinner spinCapacity;
    private boolean succeeded = false;
    private GymClass gymClass;
    
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ClassDialog(Frame parent, GymClass gc, List<Trainer> trainers) {
        super(parent, (gc == null ? "Add Class" : "Edit Class"), true);
        this.gymClass = (gc == null ? new GymClass() : gc);
        
        cbTrainer = new JComboBox<>(new Vector<>(trainers));
        spinCapacity = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JLabel("Class Name:")); p.add(tfName);
        p.add(new JLabel("Trainer:")); p.add(cbTrainer);
        p.add(new JLabel("Date/Time (YYYY-MM-DD HH:MM):")); p.add(tfDateTime);
        p.add(new JLabel("Max Capacity:")); p.add(spinCapacity);

        if (gc != null) {
            tfName.setText(gc.getName());
            tfDateTime.setText(gc.getDateTimeFormatted());
            spinCapacity.setValue(gc.getMaxCapacity());
            for (Trainer t : trainers) {
                if (t.getId().equals(gc.getTrainerId())) {
                    cbTrainer.setSelectedItem(t);
                    break;
                }
            }
        } else {
            tfDateTime.setText(LocalDateTime.now().plusDays(1).format(dtf));
        }

        JButton btnOk = new JButton("Save");
        btnOk.setBackground(new Color(200, 230, 255));
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBackground(new Color(230, 230, 230));

        btnOk.addActionListener(e -> {
            try {
                String name = tfName.getText().trim();
                if (name.isEmpty()) throw new Exception("Name is required.");
                
                Trainer t = (Trainer) cbTrainer.getSelectedItem();
                if (t == null) throw new Exception("Trainer is required.");
                
                LocalDateTime dateTime = LocalDateTime.parse(tfDateTime.getText().trim(), dtf);
                int capacity = (Integer) spinCapacity.getValue();
                
                gymClass.setName(name);
                gymClass.setTrainerId(t.getId());
                gymClass.setTrainerName(t.getName());
                gymClass.setDateTime(dateTime);
                gymClass.setMaxCapacity(capacity);
                
                succeeded = true;
                dispose();
            } catch (DateTimeParseException dtp) {
                JOptionPane.showMessageDialog(ClassDialog.this, "Invalid date/time format. Please use YYYY-MM-DD HH:MM", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(ClassDialog.this, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
    public GymClass getGymClass() { return gymClass; }
}