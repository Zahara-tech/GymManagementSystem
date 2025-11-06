
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Vector;

public class ReviewDialog extends JDialog {

    private JComboBox<Member> cbMember;
    private JComboBox<Trainer> cbTrainer;
    private JComboBox<Integer> cbRating = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
    private JTextArea taComment = new JTextArea(5, 20);
    private boolean succeeded = false;
    private Review review = new Review();

    public ReviewDialog(Frame parent, List<Member> members, List<Trainer> trainers) {
        super(parent, "Add Review", true);

        // Prevent error if lists are empty
        cbMember = new JComboBox<>(new Vector<>(members));
        cbTrainer = new JComboBox<>(new Vector<>(trainers));
        
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel("Member:"), c);
        c.gridx = 1; c.gridy = 0; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(cbMember, c);

        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel("Trainer:"), c);
        c.gridx = 1; c.gridy = 1; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(cbTrainer, c);

        c.gridx = 0; c.gridy = 2; c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel("Rating (1-5):"), c);
        c.gridx = 1; c.gridy = 2; c.fill = GridBagConstraints.HORIZONTAL;
        cbRating.setSelectedItem(5);
        p.add(cbRating, c);

        c.gridx = 0; c.gridy = 3; c.anchor = GridBagConstraints.NORTHWEST;
        p.add(new JLabel("Comment:"), c);
        c.gridx = 1; c.gridy = 3; c.fill = GridBagConstraints.BOTH;
        p.add(new JScrollPane(taComment), c);

        JButton btnOk = new JButton("Save");
        btnOk.setForeground(Color.BLACK);
        btnOk.setBackground(new Color(200, 230, 255));
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setForeground(Color.BLACK);
        btnCancel.setBackground(new Color(230, 230, 230));

        btnOk.addActionListener(e -> {
            Member m = (Member) cbMember.getSelectedItem();
            Trainer t = (Trainer) cbTrainer.getSelectedItem();
            if (m == null || t == null) {
                JOptionPane.showMessageDialog(ReviewDialog.this, "Please select a member and a trainer.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            review.setMemberId(m.getId());
            review.setMemberName(m.getName());
            review.setTrainerId(t.getId());
            review.setTrainerName(t.getName());
            review.setRating((Integer) cbRating.getSelectedItem());
            review.setComment(taComment.getText().trim());
            succeeded = true;
            dispose();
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
    public Review getReview() { return review; }
}