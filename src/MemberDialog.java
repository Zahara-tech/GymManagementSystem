
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Vector;

public class MemberDialog extends JDialog {
    private JTextField tfName = new JTextField(20);
    private JTextField tfAge = new JTextField(4);
    private JTextField tfWeight = new JTextField(6);
    private JTextField tfHeight = new JTextField(6);
    private JComboBox<MembershipPlan> cbPlan = new JComboBox<>(MembershipPlan.values());
    private JComboBox<Trainer> cbTrainer; // New field
    private boolean succeeded = false;
    private Member member;
    private DataStore store; // Need store to log payment

    public MemberDialog(Frame parent, Member m, List<Trainer> trainers, DataStore store) {
        super(parent, (m==null?"Add Member":"Edit Member"), true);
        this.member = (m==null? new Member() : m);
        this.store = store; // Save store instance
        
        // Init trainer combo box
        cbTrainer = new JComboBox<>(new Vector<>(trainers)); // Use Vector for JComboBox
        
        JPanel p = new JPanel(new GridLayout(0,2,6,6));
        p.add(new JLabel("Name:")); p.add(tfName);
        p.add(new JLabel("Age:")); p.add(tfAge);
        p.add(new JLabel("Weight (kg):")); p.add(tfWeight);
        p.add(new JLabel("Height (cm):")); p.add(tfHeight);
        p.add(new JLabel("Plan:")); p.add(cbPlan);
        p.add(new JLabel("Assign Trainer:")); p.add(cbTrainer); // Add to panel

        if (m != null) {
            tfName.setText(m.getName());
            tfAge.setText(String.valueOf(m.getAge()));
            tfWeight.setText(String.valueOf(m.getWeightKg()));
            tfHeight.setText(String.valueOf(m.getHeightCm()));
            cbPlan.setSelectedItem(m.getPlan());
            
            // Set selected trainer
            if (m.getAssignedTrainerId() != null) {
                for (Trainer t : trainers) {
                    if (t.getId().equals(m.getAssignedTrainerId())) {
                        cbTrainer.setSelectedItem(t);
                        break;
                    }
                }
            }
        }

    JButton btnOk = new JButton("Save");
    btnOk.setForeground(Color.BLACK);
    btnOk.setBackground(new Color(200, 230, 255));
    JButton btnCancel = new JButton("Cancel");
    btnCancel.setForeground(Color.BLACK);
    btnCancel.setBackground(new Color(230,230,230));
    
        btnOk.addActionListener(e -> {
            try {
                String name = tfName.getText().trim();
                if (name.isEmpty()) {
                    throw new Exception("Name cannot be empty.");
                }
                
                member.setName(name);
                member.setAge(Integer.parseInt(tfAge.getText().trim()));
                member.setWeightKg(Double.parseDouble(tfWeight.getText().trim()));
                member.setHeightCm(Double.parseDouble(tfHeight.getText().trim()));
                
                MembershipPlan plan = (MembershipPlan) cbPlan.getSelectedItem();
                Trainer trainer = (Trainer) cbTrainer.getSelectedItem();

                // Only set expiry/log payment if plan is new or changed
                boolean isNewMember = (member.getPlan() == null);
                if (isNewMember || plan != member.getPlan()) {
                    member.setMembershipExpiry(plan.expiryFrom(LocalDate.now()));
                    // Log payment
                    Payment p1 = new Payment(
                        member.getId(), 
                        member.getName(),
                        plan.getPrice(),
                        LocalDate.now(),
                        "Dialog",
                        plan.name() + " Plan"
                    );
                    store.addPayment(p1);
                }
                member.setPlan(plan);
                
                if (trainer != null) {
                    member.setAssignedTrainerId(trainer.getId());
                    member.setAssignedTrainerName(trainer.getName());
                } else {
                    member.setAssignedTrainerId(null);
                    member.setAssignedTrainerName(null);
                }
                
                succeeded = true;
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(MemberDialog.this, "Please provide valid inputs. " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnCancel.addActionListener(e -> { succeeded = false; dispose(); });

        JPanel bp = new JPanel(); bp.add(btnOk); bp.add(btnCancel);
        getContentPane().add(p, BorderLayout.CENTER);
        getContentPane().add(bp, BorderLayout.PAGE_END);
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        pack(); setResizable(false); setLocationRelativeTo(parent);
    }

    public boolean isSucceeded() { return succeeded; }
    public Member getMember() { return member; }
}