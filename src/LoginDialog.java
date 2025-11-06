
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Optional;

public class LoginDialog extends JDialog {
    private JTextField tfUser;
    private JPasswordField pfPassword;
    private boolean succeeded;
    private User loggedInUser; // Store the whole user object
    private DataStore store;

    public LoginDialog(Frame parent, DataStore store) {
        super(parent, "Gym Login", true);
        this.store = store;
        setUndecorated(true);

        // Main gradient background panel
        JPanel background = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c1 = new Color(58,123,213);
                Color c2 = new Color(58,96,115);
                GradientPaint gp = new GradientPaint(0,0,c1,0,getHeight(),c2);
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        background.setLayout(new GridBagLayout());

        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 8, 5, 8);

        // --- Start of Corrected Layout ---

        // 1. Title (at gridy = 0)
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        c.fill = GridBagConstraints.NONE;
        JLabel title = new JLabel("Gym Management Login");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        card.add(title, c);

        // 2. Username Label (at gridy = 1)
        c.gridy = 1;
        c.gridx = 0;
        c.gridwidth = 1;
        c.anchor = GridBagConstraints.EAST;
        JLabel lUser = new JLabel("Username:");
        lUser.setForeground(Color.WHITE);
        card.add(lUser, c);

        // 3. Username Text Field (at gridy = 1)
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        tfUser = new JTextField(15);
        card.add(tfUser, c);

        // 4. Password Label (at gridy = 2)
        c.gridy = 2;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        c.fill = GridBagConstraints.NONE;
        card.add(new JLabel("Password:"), c);

        // 5. Password Text Field (at gridy = 2)
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        pfPassword = new JPasswordField(15);
        card.add(pfPassword, c);

        // 6. Buttons (at gridy = 3)
        c.gridy = 3;
        c.gridx = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(10, 0, 0, 0);
        
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btns.setOpaque(false);
        JButton btnLogin = new RoundedButton("Login", 18);
        btnLogin.setBackground(new Color(160,220,255));
        JButton btnCancel = new RoundedButton("Cancel", 18);
        btnCancel.setBackground(new Color(230,230,230));
        btns.add(btnLogin);
        btns.add(btnCancel);
        card.add(btns, c);
        
        // --- End of Corrected Layout ---

        background.add(card);
        getContentPane().add(background);

        // --- Login Logic (Unchanged) ---
        btnLogin.addActionListener((ActionEvent e) -> {
            String user = tfUser.getText().trim();
            String pass = new String(pfPassword.getPassword());

            // Find user in datastore
            Optional<User> matchingUser = store.getUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(user) && u.getPassword().equals(pass)) // Case-insensitive user, case-sensitive pass
                .findFirst();

            if (matchingUser.isPresent()) {
                succeeded = true;
                loggedInUser = matchingUser.get();
                dispose();
            } else {
                JOptionPane.showMessageDialog(LoginDialog.this, "Invalid credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                tfUser.setText(""); pfPassword.setText(""); tfUser.requestFocusInWindow();
            }
        });

        btnCancel.addActionListener(e -> { succeeded = false; dispose(); });
        
        pack();
        setSize(420,260);
        setLocationRelativeTo(parent);
    }

    public boolean isSucceeded() { return succeeded; }
    public User getLoggedInUser() { return loggedInUser; }
}