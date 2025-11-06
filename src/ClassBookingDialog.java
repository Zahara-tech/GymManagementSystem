
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.List;
import java.util.Vector;
import java.util.stream.Collectors;

public class ClassBookingDialog extends JDialog {

    private GymClass gymClass;
    private DataStore store;
    private JComboBox<Member> cbMembers;
    private BookingTableModel tableModel;
    private JTable table;
    private JLabel lblSlots;

    public ClassBookingDialog(Frame parent, GymClass gymClass, DataStore store) {
        super(parent, "Manage Bookings: " + gymClass.getName(), true);
        this.gymClass = gymClass;
        this.store = store;
        
        setSize(600, 500);
        setLayout(new BorderLayout(10, 10));

        // --- Top Panel: Add Member ---
        JPanel addPanel = new JPanel(new BorderLayout(10, 10));
        addPanel.setBorder(BorderFactory.createTitledBorder("Add Member to Class"));
        
        lblSlots = new JLabel(gymClass.getSlotsAvailable());
        lblSlots.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        
        cbMembers = new JComboBox<>(new Vector<>(store.getMembers()));
        JButton btnBook = new JButton("Book");
        btnBook.setBackground(new Color(160, 255, 160));
        
        addPanel.add(new JLabel("Select Member:"), BorderLayout.WEST);
        addPanel.add(cbMembers, BorderLayout.CENTER);
        addPanel.add(btnBook, BorderLayout.EAST);
        addPanel.add(lblSlots, BorderLayout.NORTH);

        // --- Center Panel: Enrolled Members ---
        tableModel = new BookingTableModel(gymClass.getClassId(), store);
        table = new JTable(tableModel);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Enrolled Members"));
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Bottom Panel: Remove ---
        JPanel bottomPanel = new JPanel();
        JButton btnRemove = new JButton("Remove Selected Member");
        btnRemove.setBackground(new Color(255, 180, 180));
        bottomPanel.add(btnRemove);
        
        // --- Add Listeners ---
        btnBook.addActionListener(e -> bookMember());
        btnRemove.addActionListener(e -> removeMember());

        // --- Layout ---
        add(addPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        setLocationRelativeTo(parent);
    }
    
    private void bookMember() {
        Member m = (Member) cbMembers.getSelectedItem();
        if (m == null) return;
        
        // Check if already booked
        if (store.getClassBookings().stream().anyMatch(b -> b.getClassId().equals(gymClass.getClassId()) && b.getMemberId().equals(m.getId()))) {
            JOptionPane.showMessageDialog(this, "Member is already booked for this class.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if class is full
        if (gymClass.isFull()) {
            JOptionPane.showMessageDialog(this, "Class is full.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 1. Add booking
        ClassBooking booking = new ClassBooking(gymClass.getClassId(), m.getId(), gymClass.getName(), m.getName());
        store.addClassBooking(booking);
        // 2. Increment class count
        gymClass.addMember();
        // 3. Refresh
        refreshUi();
    }
    
    private void removeMember() {
        int sel = table.getSelectedRow();
        if (sel < 0) return;
        
        ClassBooking booking = tableModel.getBookingAt(sel);
        
        // 1. Remove booking
        store.removeClassBooking(booking);
        // 2. Decrement class count
        gymClass.removeMember();
        // 3. Refresh
        refreshUi();
    }
    
    private void refreshUi() {
        tableModel.refresh();
        lblSlots.setText(gymClass.getSlotsAvailable());
    }

    // --- Inner Table Model Class ---
    private static class BookingTableModel extends AbstractTableModel {
        private final String[] cols = {"Member Name", "Member ID"};
        private List<ClassBooking> bookings;
        private String classId;
        private DataStore store;

        public BookingTableModel(String classId, DataStore store) {
            this.classId = classId;
            this.store = store;
            refresh();
        }

        public void refresh() {
            this.bookings = store.getClassBookings().stream()
                .filter(log -> log.getClassId().equals(classId))
                .collect(Collectors.toList());
            fireTableDataChanged();
        }
        
        public ClassBooking getBookingAt(int row) {
            return bookings.get(row);
        }
        
        public int getRowCount() { return bookings.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            ClassBooking log = bookings.get(r);
            switch(c) {
                case 0: return log.getMemberName();
                case 1: return log.getMemberId().substring(0, 6);
                default: return "";
            }
        }
    }
}