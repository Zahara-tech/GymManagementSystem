
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ProgressDialog extends JDialog {

    private Member member;
    private DataStore store;
    private ProgressTableModel tableModel;
    private JTable table;

    private JTextField tfWeight = new JTextField(6);
    private JTextField tfBodyFat = new JTextField(6);
    private JTextArea taNotes = new JTextArea(3, 20);

    public ProgressDialog(Frame parent, Member member, DataStore store) {
        super(parent, "Progress for " + member.getName(), true);
        this.member = member;
        this.store = store;
        
        setSize(600, 500);
        setLayout(new BorderLayout(10, 10));
        
        // --- Top Panel: Add New Log ---
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBorder(BorderFactory.createTitledBorder("Add New Log Entry"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        
        c.gridx = 0; c.gridy = 0; addPanel.add(new JLabel("Weight (kg):"), c);
        c.gridx = 1; c.gridy = 0; addPanel.add(tfWeight, c);
        c.gridx = 0; c.gridy = 1; addPanel.add(new JLabel("Body Fat (%):"), c);
        c.gridx = 1; c.gridy = 1; addPanel.add(tfBodyFat, c);
        c.gridx = 0; c.gridy = 2; addPanel.add(new JLabel("Notes:"), c);
        c.gridx = 1; c.gridy = 2; c.fill = GridBagConstraints.HORIZONTAL;
        addPanel.add(new JScrollPane(taNotes), c);
        
        JButton btnAddLog = new JButton("Save Log");
        btnAddLog.setBackground(new Color(160, 255, 160));
        c.gridx = 2; c.gridy = 0; c.gridheight = 3; c.fill = GridBagConstraints.VERTICAL;
        addPanel.add(btnAddLog, c);

        // --- Center Panel: Log History ---
        tableModel = new ProgressTableModel(member.getId(), store);
        table = new JTable(tableModel);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Log History"));
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Add Listeners ---
        btnAddLog.addActionListener(e -> addLogEntry());

        // --- Layout ---
        add(addPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        setLocationRelativeTo(parent);
    }
    
    private void addLogEntry() {
        try {
            double weight = Double.parseDouble(tfWeight.getText().trim());
            double bodyFat = 0;
            if (!tfBodyFat.getText().trim().isEmpty()) {
                bodyFat = Double.parseDouble(tfBodyFat.getText().trim());
            }
            String notes = taNotes.getText().trim();
            
            ProgressLog log = new ProgressLog(member.getId(), LocalDate.now(), weight, bodyFat, notes);
            store.addProgressLog(log);
            tableModel.refresh();
            
            // Clear fields
            tfWeight.setText("");
            tfBodyFat.setText("");
            taNotes.setText("");
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for weight and body fat.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Inner Table Model Class ---
    private static class ProgressTableModel extends AbstractTableModel {
        private final String[] cols = {"Date", "Weight (kg)", "Body Fat %", "Notes"};
        private List<ProgressLog> logs;
        private String memberId;
        private DataStore store;

        public ProgressTableModel(String memberId, DataStore store) {
            this.memberId = memberId;
            this.store = store;
            refresh();
        }

        public void refresh() {
            this.logs = store.getProgressLogs().stream()
                .filter(log -> log.getMemberId().equals(memberId))
                .sorted((l1, l2) -> l2.getDate().compareTo(l1.getDate())) // Show newest first
                .collect(Collectors.toList());
            fireTableDataChanged();
        }
        
        public int getRowCount() { return logs.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            ProgressLog log = logs.get(r);
            switch(c) {
                case 0: return log.getDate().toString();
                case 1: return log.getWeightKg();
                case 2: return log.getBodyFatPercent() == 0 ? "-" : log.getBodyFatPercent();
                case 3: return log.getNotes();
                default: return "";
            }
        }
    }
}