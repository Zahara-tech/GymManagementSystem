
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MainFrame extends JFrame {
    
    private User loggedInUser;
    private DataStore store;
    
    // Table models
    private MemberTableModel memberTableModel;
    private TrainerTableModel trainerTableModel;
    private EquipmentTableModel equipmentTableModel;
    private PaymentTableModel paymentTableModel;
    private AttendanceLogTableModel attendanceLogTableModel;
    private ReviewTableModel reviewTableModel;
    private ExpenseTableModel expenseTableModel;
    private ClassTableModel classTableModel;
    private InventoryTableModel inventoryTableModel; // New
    private CartTableModel cartTableModel; // New

    // Table sorters for search
    private TableRowSorter<MemberTableModel> memberSorter;
    private TableRowSorter<TrainerTableModel> trainerSorter;
    private TableRowSorter<EquipmentTableModel> equipmentSorter;
    private TableRowSorter<InventoryTableModel> inventorySorter; // New

    // Panels that need refreshing
    private JPanel dashboardPanel;
    private JTable cartTable; // For POS
    private JLabel posTotalLabel; // For POS

    public MainFrame(User user, DataStore store) {
        super("Gym Management System - (" + user.getUsername() + " - " + user.getRole() + ")");
        this.loggedInUser = user;
        this.store = store;
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800); 

        JTabbedPane tabs = new JTabbedPane();
        
        // --- Create and Add Tabs based on Role ---
        
        dashboardPanel = createDashboardPanel(); 
        tabs.addTab("Dashboard", dashboardPanel);
        
        tabs.addTab("POS", createPOSPanel()); // New
        tabs.addTab("Members", createMembersPanel());
        
        if (loggedInUser.getRole() == User.Role.ADMIN) {
            tabs.addTab("Trainers", createTrainersPanel());
        }

        tabs.addTab("Equipment", createEquipmentPanel());
        tabs.addTab("Classes", createClassesPanel());
        tabs.addTab("Attendance", createAttendancePanel());

        if (loggedInUser.getRole() == User.Role.ADMIN) {
            tabs.addTab("Inventory", createInventoryPanel()); // New
            tabs.addTab("Payments", createPaymentsPanel());
            tabs.addTab("Expenses", createExpensesPanel());
            tabs.addTab("Reporting", createReportingPanel()); // New
        }
        
        tabs.addTab("Reviews", createReviewsPanel());

        getContentPane().add(tabs, BorderLayout.CENTER);

        tabs.addChangeListener(e -> {
            refreshAllDataViews();
        });

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                DataStore.save();
            }
        });
    }

    private void refreshAllDataViews() {
        // Refresh dashboard
        dashboardPanel.removeAll();
        dashboardPanel.add(createDashboardContent(), BorderLayout.CENTER);
        dashboardPanel.revalidate();
        dashboardPanel.repaint();
        
        // Refresh tables
        if (memberTableModel != null) memberTableModel.fireTableDataChanged();
        if (trainerTableModel != null) trainerTableModel.fireTableDataChanged();
        if (equipmentTableModel != null) equipmentTableModel.fireTableDataChanged();
        if (paymentTableModel != null) paymentTableModel.fireTableDataChanged();
        if (attendanceLogTableModel != null) attendanceLogTableModel.fireTableDataChanged();
        if (reviewTableModel != null) reviewTableModel.fireTableDataChanged();
        if (expenseTableModel != null) expenseTableModel.fireTableDataChanged();
        if (classTableModel != null) classTableModel.fireTableDataChanged();
        if (inventoryTableModel != null) inventoryTableModel.fireTableDataChanged();
        
        // Refresh POS (if it exists)
        if (cartTableModel != null) {
            cartTableModel.clear();
            posTotalLabel.setText("Total: $0.00");
        }
    }
    
    // --- ============ DASHBOARD PANEL (HEAVILY MODIFIED) ============ ---
    
    private JPanel createDashboardPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(createDashboardContent(), BorderLayout.CENTER);
        return p;
    }

    // This method now builds the new dashboard with proactive alerts
    private JPanel createDashboardContent() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // --- Top Stats Cards ---
        JPanel top = new JPanel(new GridLayout(1, 4, 10, 10));
        top.add(statCard("Total Members", String.valueOf(store.getMembers().size())));
        
        // Calculate monthly revenue for stats card
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
        double revenue = store.getPayments().stream()
            .filter(pmt -> !pmt.getDate().isBefore(start) && !pmt.getDate().isAfter(end))
            .mapToDouble(Payment::getAmount).sum();
        top.add(statCard("Monthly Revenue", String.format("$%.2f", revenue)));
        
        long expiringSoon = store.getMembers().stream()
            .filter(m -> m.getMembershipExpiry() != null && m.getMembershipExpiry().isAfter(LocalDate.now()) && m.getMembershipExpiry().isBefore(LocalDate.now().plusDays(7)))
            .count();
        top.add(statCard("Memberships Expiring Soon", String.valueOf(expiringSoon)));
        
        long lowStock = store.getInventoryItems().stream()
            .filter(item -> item.getStockQuantity() < 5)
            .count();
        top.add(statCard("Items Low on Stock", String.valueOf(lowStock)));
        
        p.add(top, BorderLayout.NORTH);
        
        // --- Center Panel: Alerts & Activity ---
        JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));
        
        // --- FEATURE 3: Proactive Alerts Panel ---
        center.add(createAlertsPanel());

        // Recent Activity Panel
        JPanel activityPanel = new JPanel(new BorderLayout());
        activityPanel.setBorder(BorderFactory.createTitledBorder("Recent Activity"));
        JTextArea activityLog = new JTextArea();
        activityLog.setEditable(false);
        
        activityLog.append("--- Recent Check-ins ---\n");
        store.getAttendanceLogs().stream()
             .sorted((a1, a2) -> a2.getCheckInTimeFormatted().compareTo(a1.getCheckInTimeFormatted()))
             .limit(5)
             .forEach(log -> activityLog.append(log.getMemberName() + " @ " + log.getCheckInTimeFormatted() + "\n"));

        
        // --- THIS IS THE CORRECTED CODE BLOCK ---
        activityLog.append("\n--- Recent Payments ---\n");
        List<Payment> recentPayments = store.getPayments().stream()
             .sorted((p1, p2) -> p2.getDate().compareTo(p1.getDate()))
             .limit(5)
             .collect(Collectors.toList());

        for (Payment p1 : recentPayments) {
            String name = p1.getMemberName();
            double amount = p1.getAmount();
            String desc = p1.getDescription();
            // This line is now safer
            activityLog.append(String.format("%s ($%.2f) %s\n", name, amount, desc));
        }
        // --- END OF CORRECTION ---
             
        activityPanel.add(new JScrollPane(activityLog), BorderLayout.CENTER);
        center.add(activityPanel);
        
        p.add(center, BorderLayout.CENTER);
        return p;
    }
    
    // --- Helper for new Dashboard ---
    private JPanel createAlertsPanel() {
        JPanel p = new JPanel(new GridLayout(3, 1, 5, 5));
        p.setBorder(BorderFactory.createTitledBorder("Proactive Alerts"));
        
        // 1. Membership Alerts
        DefaultListModel<String> memberAlerts = new DefaultListModel<>();
        store.getMembers().stream()
            .filter(m -> m.getMembershipExpiry() != null && m.getMembershipExpiry().isBefore(LocalDate.now()))
            .forEach(m -> memberAlerts.addElement("[EXPIRED] " + m.getName() + " (Expired: " + m.getMembershipExpiry() + ")"));
        store.getMembers().stream()
            .filter(m -> m.getMembershipExpiry() != null && m.getMembershipExpiry().isAfter(LocalDate.now().minusDays(1)) && m.getMembershipExpiry().isBefore(LocalDate.now().plusDays(7)))
            .forEach(m -> memberAlerts.addElement("[Expiring] " + m.getName() + " (On: " + m.getMembershipExpiry() + ")"));
        
        if(memberAlerts.isEmpty()) memberAlerts.addElement("No membership alerts.");
        p.add(createAlertList("Membership Status", memberAlerts, Color.RED));

        // 2. Equipment Alerts
        DefaultListModel<String> equipAlerts = new DefaultListModel<>();
        store.getEquipments().stream()
            .filter(eq -> eq.getStatus() != Equipment.EquipmentStatus.GOOD)
            .forEach(eq -> equipAlerts.addElement(String.format("[%s] %s (Qty: %d)", eq.getStatus(), eq.getName(), eq.getQuantity())));
            
        if(equipAlerts.isEmpty()) equipAlerts.addElement("All equipment is in good status.");
        p.add(createAlertList("Equipment Status", equipAlerts, Color.ORANGE));
        
        // 3. Inventory Alerts
        DefaultListModel<String> inventoryAlerts = new DefaultListModel<>();
        store.getInventoryItems().stream()
            .filter(item -> item.getStockQuantity() <= 5) // Low stock threshold
            .forEach(item -> inventoryAlerts.addElement(String.format("[LOW STOCK] %s (Only %d left)", item.getName(), item.getStockQuantity())));
            
        if(inventoryAlerts.isEmpty()) inventoryAlerts.addElement("All inventory items are well-stocked.");
        p.add(createAlertList("Inventory Status", inventoryAlerts, Color.BLUE));
        
        return p;
    }
    
    // --- Helper for the helper ---
    private JScrollPane createAlertList(String title, ListModel<String> data, Color titleColor) {
        JList<String> list = new JList<>(data);
        TitledBorder border = BorderFactory.createTitledBorder(title);
        border.setTitleColor(titleColor.darker());
        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setBorder(border);
        return scrollPane;
    }


    private JPanel statCard(String title, String value) {
        JPanel p = new JPanel(new BorderLayout());
        Color darkBlue = new Color(10, 30, 80);
        p.setBackground(darkBlue);
        JLabel l1 = new JLabel(title); l1.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14)); l1.setForeground(Color.WHITE);
        JLabel l2 = new JLabel(value); l2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26)); l2.setForeground(Color.WHITE);
        l1.setBorder(BorderFactory.createEmptyBorder(5,8,0,5));
        l2.setBorder(BorderFactory.createEmptyBorder(0,8,5,5));
        p.add(l1, BorderLayout.NORTH); p.add(l2, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0,0,0,60)),
        BorderFactory.createMatteBorder(0,0,6,0, new Color(58,123,213))));
        return p;
    }

    // --- ============ POS PANEL (NEW - FEATURE 1) ============ ---
    
    private JPanel createPOSPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Left Panel: Item Buttons
        JPanel itemPanel = new JPanel();
        itemPanel.setBorder(BorderFactory.createTitledBorder("Select Items"));
        // Dynamically create buttons for each item
        List<InventoryItem> items = store.getInventoryItems();
        itemPanel.setLayout(new GridLayout(0, 3, 5, 5)); // 3 columns, as many rows as needed
        for (InventoryItem item : items) {
            if (item.getStockQuantity() > 0) { // Only show items in stock
                JButton btn = new JButton(String.format("<html><center>%s<br>($%.2f)</center></html>", item.getName(), item.getPrice()));
                btn.addActionListener(e -> {
                    cartTableModel.addItem(item);
                    updatePOSTotal();
                });
                itemPanel.add(btn);
            }
        }
        
        // Right Panel: Cart and Checkout
        JPanel cartPanel = new JPanel(new BorderLayout(5, 5));
        cartPanel.setBorder(BorderFactory.createTitledBorder("Cart"));
        
        cartTableModel = new CartTableModel();
        cartTable = new JTable(cartTableModel);
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        
        // Bottom cart panel (total + buttons)
        JPanel cartBottom = new JPanel(new BorderLayout());
        posTotalLabel = new JLabel("Total: $0.00");
        posTotalLabel.setFont(posTotalLabel.getFont().deriveFont(Font.BOLD, 16f));
        cartBottom.add(posTotalLabel, BorderLayout.WEST);
        
        JPanel cartButtons = new JPanel(new FlowLayout());
        JButton btnClear = new JButton("Clear");
        btnClear.setBackground(new Color(255, 180, 180));
        JButton btnCheckout = new JButton("Checkout");
        btnCheckout.setBackground(new Color(160, 255, 160));
        cartButtons.add(btnClear);
        cartButtons.add(btnCheckout);
        cartBottom.add(cartButtons, BorderLayout.EAST);
        
        cartPanel.add(cartBottom, BorderLayout.SOUTH);
        
        // --- Listeners ---
        btnClear.addActionListener(e -> {
            cartTableModel.clear();
            updatePOSTotal();
        });
        
        btnCheckout.addActionListener(e -> {
            if (cartTableModel.getRowCount() == 0) return;
            
            // 1. Get cart contents
            Map<InventoryItem, Integer> cart = cartTableModel.getCartContents();
            double total = cartTableModel.getTotal();
            StringBuilder description = new StringBuilder("POS Sale: ");
            
            // 2. Update stock and build description
            for (Map.Entry<InventoryItem, Integer> entry : cart.entrySet()) {
                InventoryItem item = entry.getKey();
                int quantity = entry.getValue();
                item.sell(quantity); // Decrease stock
                description.append(String.format("%dx %s, ", quantity, item.getName()));
            }
            
            // 3. Create a single payment record
            Payment p2 = new Payment(
                "POS_SALE", // Special ID for POS
                "In-Store Customer", 
                total, 
                LocalDate.now(), 
                "POS", 
                description.toString()
            );
            store.addPayment(p2);
            
            // 4. Show success and clear
            JOptionPane.showMessageDialog(this, String.format("Checkout complete. Total: $%.2f", total), "Success", JOptionPane.INFORMATION_MESSAGE);
            cartTableModel.clear();
            updatePOSTotal();
            refreshAllDataViews(); // Refresh inventory and dashboard
        });

        // Layout
        p.add(new JScrollPane(itemPanel), BorderLayout.CENTER); // Main area for items
        p.add(cartPanel, BorderLayout.EAST); // Cart on the side
        cartPanel.setPreferredSize(new Dimension(400, 0)); // Give cart width
        
        return p;
    }
    
    private void updatePOSTotal() {
        posTotalLabel.setText(String.format("Total: $%.2f", cartTableModel.getTotal()));
    }


    // --- ============ MEMBERS PANEL (Unchanged) ============ ---
    private JPanel createMembersPanel() {
        JPanel p = new JPanel(new BorderLayout());
        List<Member> memberList;
        if (loggedInUser.getRole() == User.Role.TRAINER) {
            memberList = store.getMembers().stream()
                .filter(m -> loggedInUser.getLinkedTrainerId().equals(m.getAssignedTrainerId()))
                .collect(Collectors.toList());
        } else {
            memberList = store.getMembers();
        }
        memberTableModel = new MemberTableModel(memberList);
        memberSorter = new TableRowSorter<>(memberTableModel);
        JTable table = new JTable(memberTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(memberSorter);
        JToolBar tb = new JToolBar(); tb.setFloatable(false);
        tb.setBackground(new Color(245,245,250));
        RoundedButton btnAdd = new RoundedButton("Add"); btnAdd.setBackground(new Color(160,220,255));
        RoundedButton btnEdit = new RoundedButton("Edit"); btnEdit.setBackground(new Color(160,220,255));
        RoundedButton btnDelete = new RoundedButton("Delete"); btnDelete.setBackground(new Color(255,180,180));
        RoundedButton btnProgress = new RoundedButton("Progress"); btnProgress.setBackground(new Color(200, 200, 200));
        tb.add(btnAdd); tb.addSeparator(new Dimension(8,0)); 
        tb.add(btnEdit); tb.addSeparator(new Dimension(8,0)); 
        tb.add(btnDelete); tb.addSeparator(new Dimension(8,0));
        tb.add(btnProgress);
        tb.add(Box.createHorizontalGlue());
        tb.add(new JLabel("Search: "));
        JTextField tfSearch = new JTextField(20);
        tfSearch.setMaximumSize(new Dimension(200, 30));
        tb.add(tfSearch);
        if (loggedInUser.getRole() == User.Role.STAFF) {
            btnDelete.setEnabled(false);
        }
        if (loggedInUser.getRole() == User.Role.TRAINER) {
            btnAdd.setEnabled(false);
            btnEdit.setEnabled(false);
            btnDelete.setEnabled(false);
        }
        btnAdd.addActionListener(e -> {
            MemberDialog dlg = new MemberDialog(this, null, store.getTrainers(), store);
            dlg.setVisible(true);
            if (dlg.isSucceeded()) {
                store.addMember(dlg.getMember());
                refreshAllDataViews(); 
            }
        });
        btnEdit.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel>=0) {
                int modelIndex = table.convertRowIndexToModel(sel);
                Member m = memberTableModel.getMemberAt(modelIndex); 
                MemberDialog dlg = new MemberDialog(this, m, store.getTrainers(), store);
                dlg.setVisible(true);
                if (dlg.isSucceeded()) {
                    refreshAllDataViews();
                }
            }
        });
        btnDelete.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel>=0) {
                int modelIndex = table.convertRowIndexToModel(sel);
                Member m = memberTableModel.getMemberAt(modelIndex);
                if (JOptionPane.showConfirmDialog(this, "Delete " + m.getName() + "?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
                    store.removeMember(m);
                    refreshAllDataViews();
                }
            }
        });
        btnProgress.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel>=0) {
                int modelIndex = table.convertRowIndexToModel(sel);
                Member m = memberTableModel.getMemberAt(modelIndex);
                ProgressDialog dlg = new ProgressDialog(this, m, store);
                dlg.setVisible(true);
            }
        });
        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void insertUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String text = tfSearch.getText();
                if (text.trim().length() == 0) {
                    memberSorter.setRowFilter(null);
                } else {
                    memberSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });
        p.add(tb, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    // --- ============ TRAINERS PANEL (Unchanged) ============ ---
    private JPanel createTrainersPanel() {
        JPanel p = new JPanel(new BorderLayout());
        // Use the NEW TrainerTableModel
        trainerTableModel = new TrainerTableModel(store.getTrainers());
        trainerSorter = new TableRowSorter<>(trainerTableModel);
        
        JTable table = new JTable(trainerTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(trainerSorter);

        JToolBar tb = new JToolBar(); tb.setFloatable(false);
        tb.setBackground(new Color(245,245,250));
        RoundedButton btnAdd = new RoundedButton("Add"); btnAdd.setBackground(new Color(160,220,255));
        RoundedButton btnEdit = new RoundedButton("Edit"); btnEdit.setBackground(new Color(160,220,255));
        RoundedButton btnDelete = new RoundedButton("Delete"); btnDelete.setBackground(new Color(255,180,180));
        tb.add(btnAdd); tb.addSeparator(new Dimension(8,0)); tb.add(btnEdit); tb.addSeparator(new Dimension(8,0)); tb.add(btnDelete);
        
        tb.add(Box.createHorizontalGlue());
        tb.add(new JLabel("Search: "));
        JTextField tfSearch = new JTextField(20);
        tfSearch.setMaximumSize(new Dimension(200, 30));
        tb.add(tfSearch);

        btnAdd.addActionListener(e -> {
            TrainerDialog dlg = new TrainerDialog(this, null);
            dlg.setVisible(true);
            if (dlg.isSucceeded()) {
                store.addTrainer(dlg.getTrainer());
                refreshAllDataViews();
            }
        });
        btnEdit.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel>=0) {
                Trainer t = store.getTrainers().get(table.convertRowIndexToModel(sel));
                // Pass the trainer to the updated dialog
                TrainerDialog dlg = new TrainerDialog(this, t);
                dlg.setVisible(true);
                if (dlg.isSucceeded()) trainerTableModel.fireTableDataChanged();
            }
        });
        btnDelete.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel>=0) {
                Trainer t = store.getTrainers().get(table.convertRowIndexToModel(sel));
                if (JOptionPane.showConfirmDialog(this, "Delete " + t.getName() + "?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
                    store.removeTrainer(t);
                    refreshAllDataViews();
                }
            }
        });
        
        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void insertUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String text = tfSearch.getText();
                if (text.trim().length() == 0) {
                    trainerSorter.setRowFilter(null);
                } else {
                    trainerSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        p.add(tb, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    // --- ============ EQUIPMENT PANEL (Unchanged) ============ ---
    private JPanel createEquipmentPanel() {
        JPanel p = new JPanel(new BorderLayout());
        equipmentTableModel = new EquipmentTableModel(store.getEquipments());
        equipmentSorter = new TableRowSorter<>(equipmentTableModel);
        JTable table = new JTable(equipmentTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(3).setCellRenderer(new EquipmentStatusRenderer());
        table.setRowSorter(equipmentSorter);
        JToolBar tb = new JToolBar(); tb.setFloatable(false);
        tb.setBackground(new Color(245,245,250));
        RoundedButton btnAdd = new RoundedButton("Add"); btnAdd.setBackground(new Color(160,220,255));
        RoundedButton btnEdit = new RoundedButton("Edit"); btnEdit.setBackground(new Color(160,220,255));
        RoundedButton btnDelete = new RoundedButton("Delete"); btnDelete.setBackground(new Color(255,180,180));
        tb.add(btnAdd); tb.addSeparator(new Dimension(8,0)); tb.add(btnEdit); tb.addSeparator(new Dimension(8,0)); tb.add(btnDelete);
        if (loggedInUser.getRole() != User.Role.ADMIN) {
            btnAdd.setEnabled(false);
            btnEdit.setEnabled(false);
            btnDelete.setEnabled(false);
        }
        tb.add(Box.createHorizontalGlue());
        tb.add(new JLabel("Search: "));
        JTextField tfSearch = new JTextField(20);
        tfSearch.setMaximumSize(new Dimension(200, 30));
        tb.add(tfSearch);
        btnAdd.addActionListener(e -> {
            EquipmentDialog dlg = new EquipmentDialog(this, null);
            dlg.setVisible(true);
            if (dlg.isSucceeded()) {
                store.addEquipment(dlg.getEquipment());
                refreshAllDataViews();
            }
        });
        btnEdit.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel>=0) {
                Equipment eq = store.getEquipments().get(table.convertRowIndexToModel(sel));
                EquipmentDialog dlg = new EquipmentDialog(this, eq);
                dlg.setVisible(true);
                if (dlg.isSucceeded()) refreshAllDataViews();
            }
        });
        btnDelete.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel>=0) {
                Equipment eq = store.getEquipments().get(table.convertRowIndexToModel(sel));
                if (JOptionPane.showConfirmDialog(this, "Delete " + eq.getName() + "?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
                    store.removeEquipment(eq);
                    refreshAllDataViews();
                }
            }
        });
        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void insertUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String text = tfSearch.getText();
                if (text.trim().length() == 0) {
                    equipmentSorter.setRowFilter(null);
                } else {
                    equipmentSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });
        p.add(tb, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    // --- ============ CLASSES PANEL (Unchanged) ============ ---
    private JPanel createClassesPanel() {
        JPanel p = new JPanel(new BorderLayout());
        classTableModel = new ClassTableModel(store.getGymClasses());
        JTable table = new JTable(classTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JToolBar tb = new JToolBar(); tb.setFloatable(false);
        tb.setBackground(new Color(245, 245, 250));
        RoundedButton btnAdd = new RoundedButton("Add Class"); btnAdd.setBackground(new Color(160,220,255));
        RoundedButton btnEdit = new RoundedButton("Edit Class"); btnEdit.setBackground(new Color(160,220,255));
        RoundedButton btnDelete = new RoundedButton("Delete Class"); btnDelete.setBackground(new Color(255,180,180));
        RoundedButton btnBook = new RoundedButton("Manage Bookings"); btnBook.setBackground(new Color(200, 200, 200));
        tb.add(btnAdd); tb.addSeparator(new Dimension(8,0));
        tb.add(btnEdit); tb.addSeparator(new Dimension(8,0));
        tb.add(btnDelete); tb.addSeparator(new Dimension(8,0));
        tb.add(btnBook);
        if (loggedInUser.getRole() != User.Role.ADMIN) {
            btnAdd.setEnabled(false);
            btnEdit.setEnabled(false);
            btnDelete.setEnabled(false);
        }
        btnAdd.addActionListener(e -> {
            ClassDialog dlg = new ClassDialog(this, null, store.getTrainers());
            dlg.setVisible(true);
            if (dlg.isSucceeded()) {
                store.addGymClass(dlg.getGymClass());
                classTableModel.fireTableDataChanged();
            }
        });
        btnEdit.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel >= 0) {
                GymClass gc = store.getGymClasses().get(table.convertRowIndexToModel(sel));
                ClassDialog dlg = new ClassDialog(this, gc, store.getTrainers());
                dlg.setVisible(true);
                if (dlg.isSucceeded()) {
                    classTableModel.fireTableDataChanged();
                }
            }
        });
        btnDelete.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel >= 0) {
                GymClass gc = store.getGymClasses().get(table.convertRowIndexToModel(sel));
                if (JOptionPane.showConfirmDialog(this, "Delete " + gc.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    store.removeGymClass(gc);
                    classTableModel.fireTableDataChanged();
                }
            }
        });
        btnBook.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel >= 0) {
                GymClass gc = store.getGymClasses().get(table.convertRowIndexToModel(sel));
                ClassBookingDialog dlg = new ClassBookingDialog(this, gc, store);
                dlg.setVisible(true);
                classTableModel.fireTableDataChanged();
            }
        });
        p.add(tb, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }
    
    // --- ============ ATTENDANCE PANEL (Unchanged) ============ ---
    private JPanel createAttendancePanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel checkInPanel = new JPanel(new BorderLayout(10, 10));
        checkInPanel.add(new JLabel("Enter Member ID:"), BorderLayout.WEST);
        JTextField tfMemberId = new JTextField(20);
        checkInPanel.add(tfMemberId, BorderLayout.CENTER);
        JButton btnCheckIn = new JButton("Check-In");
        btnCheckIn.setBackground(new Color(160, 255, 160));
        checkInPanel.add(btnCheckIn, BorderLayout.EAST);
        btnCheckIn.addActionListener(e -> {
            String id = tfMemberId.getText().trim();
            if (id.isEmpty()) return;
            Member m = store.getMembers().stream()
                .filter(mem -> mem.getId().equals(id) || mem.getId().startsWith(id))
                .findFirst()
                .orElse(null);
            if (m == null) {
                JOptionPane.showMessageDialog(this, "Member ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (m.getMembershipExpiry() == null || m.getMembershipExpiry().isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Check-in FAILED: Membership for " + m.getName() + " is EXPIRED.", "Membership Expired", JOptionPane.ERROR_MESSAGE);
                return;
            }
            m.incrementSessions();
            AttendanceLog log = new AttendanceLog(m.getId(), m.getName(), LocalDateTime.now());
            store.addAttendanceLog(log);
            attendanceLogTableModel.fireTableDataChanged();
            if (memberTableModel != null) memberTableModel.fireTableDataChanged();
            JOptionPane.showMessageDialog(this, m.getName() + " checked in!\nTotal sessions: " + m.getSessionsAttended(), "Success", JOptionPane.INFORMATION_MESSAGE);
            tfMemberId.setText("");
        });
        p.add(checkInPanel, BorderLayout.NORTH);
        attendanceLogTableModel = new AttendanceLogTableModel(store.getAttendanceLogs());
        JTable table = new JTable(attendanceLogTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    // --- ============ INVENTORY PANEL (NEW - FEATURE 1) ============ ---
    
    private JPanel createInventoryPanel() {
        JPanel p = new JPanel(new BorderLayout());
        inventoryTableModel = new InventoryTableModel(store.getInventoryItems());
        inventorySorter = new TableRowSorter<>(inventoryTableModel);
        
        JTable table = new JTable(inventoryTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(inventorySorter);

        JToolBar tb = new JToolBar(); tb.setFloatable(false);
        tb.setBackground(new Color(245,245,250));
        RoundedButton btnAdd = new RoundedButton("Add"); btnAdd.setBackground(new Color(160,220,255));
        RoundedButton btnEdit = new RoundedButton("Edit"); btnEdit.setBackground(new Color(160,220,255));
        RoundedButton btnDelete = new RoundedButton("Delete"); btnDelete.setBackground(new Color(255,180,180));
        tb.add(btnAdd); tb.addSeparator(new Dimension(8,0)); tb.add(btnEdit); tb.addSeparator(new Dimension(8,0)); tb.add(btnDelete);
        
        tb.add(Box.createHorizontalGlue());
        tb.add(new JLabel("Search: "));
        JTextField tfSearch = new JTextField(20);
        tfSearch.setMaximumSize(new Dimension(200, 30));
        tb.add(tfSearch);

        btnAdd.addActionListener(e -> {
            InventoryDialog dlg = new InventoryDialog(this, null);
            dlg.setVisible(true);
            if (dlg.isSucceeded()) {
                store.addInventoryItem(dlg.getItem());
                refreshAllDataViews();
            }
        });
        btnEdit.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel>=0) {
                InventoryItem item = store.getInventoryItems().get(table.convertRowIndexToModel(sel));
                InventoryDialog dlg = new InventoryDialog(this, item);
                dlg.setVisible(true);
                if (dlg.isSucceeded()) inventoryTableModel.fireTableDataChanged();
            }
        });
        btnDelete.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel>=0) {
                InventoryItem item = store.getInventoryItems().get(table.convertRowIndexToModel(sel));
                if (JOptionPane.showConfirmDialog(this, "Delete " + item.getName() + "?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
                    store.removeInventoryItem(item);
                    refreshAllDataViews();
                }
            }
        });
        
        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void insertUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String text = tfSearch.getText();
                if (text.trim().length() == 0) {
                    inventorySorter.setRowFilter(null);
                } else {
                    inventorySorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        p.add(tb, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    // --- ============ PAYMENTS PANEL (Unchanged) ============ ---
    private JPanel createPaymentsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        paymentTableModel = new PaymentTableModel(store.getPayments());
        JTable table = new JTable(paymentTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JLabel info = new JLabel("All income from Memberships and POS sales.");
        info.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        p.add(info, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    // --- ============ EXPENSES PANEL (Modified - FEATURE 4) ============ ---
    private JPanel createExpensesPanel() {
        JPanel p = new JPanel(new BorderLayout());
        expenseTableModel = new ExpenseTableModel(store.getExpenses());
        JTable table = new JTable(expenseTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JToolBar tb = new JToolBar(); tb.setFloatable(false);
        tb.setBackground(new Color(245,245,250));
        
        // --- New Payroll Button ---
        RoundedButton btnPayroll = new RoundedButton("Generate Payroll"); 
        btnPayroll.setBackground(new Color(160, 255, 160));
        tb.add(btnPayroll);
        tb.addSeparator(new Dimension(15,0));
        // ---
        
        RoundedButton btnAdd = new RoundedButton("Add Manual Expense"); btnAdd.setBackground(new Color(160,220,255));
        RoundedButton btnEdit = new RoundedButton("Edit Expense"); btnEdit.setBackground(new Color(160,220,255));
        RoundedButton btnDelete = new RoundedButton("Delete Expense"); btnDelete.setBackground(new Color(255,180,180));
        tb.add(btnAdd); tb.addSeparator(new Dimension(8,0));
        tb.add(btnEdit); tb.addSeparator(new Dimension(8,0));
        tb.add(btnDelete);

        // --- Payroll Button Listener ---
        btnPayroll.addActionListener(e -> {
            PayrollDialog dlg = new PayrollDialog(this);
            dlg.setVisible(true);
            if (dlg.isSucceeded()) {
                generatePayroll(dlg.getStartDate(), dlg.getEndDate());
                refreshAllDataViews();
            }
        });
        // ---

        btnAdd.addActionListener(e -> {
            ExpenseDialog dlg = new ExpenseDialog(this, null);
            dlg.setVisible(true);
            if (dlg.isSucceeded()) {
                store.addExpense(dlg.getExpense());
                refreshAllDataViews();
            }
        });
        btnEdit.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel >= 0) {
                Expense ex = store.getExpenses().get(table.convertRowIndexToModel(sel));
                ExpenseDialog dlg = new ExpenseDialog(this, ex);
                dlg.setVisible(true);
                if (dlg.isSucceeded()) {
                    refreshAllDataViews();
                }
            }
        });
        btnDelete.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel >= 0) {
                Expense ex = store.getExpenses().get(table.convertRowIndexToModel(sel));
                if (JOptionPane.showConfirmDialog(this, "Delete this expense?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    store.removeExpense(ex);
                    refreshAllDataViews();
                }
            }
        });

        p.add(tb, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }
    
    // --- Helper logic for Payroll ---
    private void generatePayroll(LocalDate start, LocalDate end) {
        int expensesGenerated = 0;
        double totalPayroll = 0;
        
        for (Trainer t : store.getTrainers()) {
            double pay = 0;
            String description = "";
            
            if (t.getPayType() == Trainer.PayType.SALARY) {
                // Pro-rate monthly salary from annual
                // This is a simple calculation
                pay = (t.getPayRate() / 12.0);
                description = String.format("Monthly Salary for %s (pro-rated)", t.getName());
                
            } else if (t.getPayType() == Trainer.PayType.PER_CLASS) {
                // Count classes taught by this trainer in the date range
                long classCount = store.getGymClasses().stream()
                    .filter(gc -> gc.getTrainerId().equals(t.getId()))
                    .filter(gc -> !gc.getDateTime().toLocalDate().isBefore(start) && !gc.getDateTime().toLocalDate().isAfter(end))
                    .count();
                
                if (classCount > 0) {
                    pay = classCount * t.getPayRate();
                    description = String.format("Pay for %d classes for %s", classCount, t.getName());
                }
            }
            
            if (pay > 0) {
                Expense payrollExpense = new Expense();
                payrollExpense.setAmount(pay);
                payrollExpense.setCategory(Expense.ExpenseCategory.SALARIES);
                payrollExpense.setDate(end); // Log expense at end of pay period
                payrollExpense.setDescription(description);
                store.addExpense(payrollExpense);
                expensesGenerated++;
                totalPayroll += pay;
            }
        }
        
        JOptionPane.showMessageDialog(this, 
            String.format("Payroll run complete for %s to %s.\n\nGenerated %d expense(s) totaling $%.2f.", start, end, expensesGenerated, totalPayroll), 
            "Payroll Complete", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    
    // --- ============ REPORTING PANEL (NEW - FEATURE 2) ============ ---
    
    private JPanel createReportingPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Top Panel: Date Range and Buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        JTextField tfStart = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
        topPanel.add(tfStart);
        topPanel.add(new JLabel("End Date (YYYY-MM-DD):"));
        JTextField tfEnd = new JTextField(LocalDate.now().toString(), 10);
        topPanel.add(tfEnd);
        
        JButton btnRunReport = new JButton("Generate Report");
        btnRunReport.setBackground(new Color(160, 255, 160));
        topPanel.add(btnRunReport);
        
        p.add(topPanel, BorderLayout.NORTH);
        
        // Center: Report Output
        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        p.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        
        // Listener
        btnRunReport.addActionListener(e -> {
            try {
                LocalDate start = LocalDate.parse(tfStart.getText().trim());
                LocalDate end = LocalDate.parse(tfEnd.getText().trim());
                if (start.isAfter(end)) {
                    throw new Exception("Start date must be before end date.");
                }
                
                // --- Run reports and build string ---
                StringBuilder report = new StringBuilder();
                report.append(String.format("===== REPORTS FOR %s to %s =====\n\n", start, end));
                
                // Financial Report
                report.append(generateFinancialReport(start, end));
                // Class Report
                report.append(generateClassReport(start, end));
                // Attendance Report
                report.append(generateAttendanceReport(start, end));
                
                reportArea.setText(report.toString());
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid report criteria: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return p;
    }
    
    // --- Helper for Reporting ---
    private String generateFinancialReport(LocalDate start, LocalDate end) {
        StringBuilder sb = new StringBuilder();
        sb.append("--- FINANCIAL SUMMARY ---\n");
        
        // 1. Revenue
        List<Payment> payments = store.getPayments().stream()
            .filter(p -> !p.getDate().isBefore(start) && !p.getDate().isAfter(end))
            .collect(Collectors.toList());
        double totalRevenue = payments.stream().mapToDouble(Payment::getAmount).sum();
        
        double membershipRevenue = payments.stream()
            .filter(p -> p.getDescription().contains("Plan"))
            .mapToDouble(Payment::getAmount).sum();
        double posRevenue = payments.stream()
            .filter(p -> p.getDescription().contains("POS Sale"))
            .mapToDouble(Payment::getAmount).sum();

        sb.append(String.format("  TOTAL REVENUE:   $%.2f\n", totalRevenue));
        sb.append(String.format("    - Memberships: $%.2f\n", membershipRevenue));
        sb.append(String.format("    - POS Sales:   $%.2f\n", posRevenue));
        
        // 2. Expenses
        List<Expense> expenses = store.getExpenses().stream()
            .filter(ex -> !ex.getDate().isBefore(start) && !ex.getDate().isAfter(end))
            .collect(Collectors.toList());
        double totalExpenses = expenses.stream().mapToDouble(Expense::getAmount).sum();
        
        sb.append(String.format("\n  TOTAL EXPENSES:  $%.2f\n", totalExpenses));
        
        // Group expenses by category
        Map<Expense.ExpenseCategory, Double> expensesByCategory = expenses.stream()
            .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));
            
        for (Map.Entry<Expense.ExpenseCategory, Double> entry : expensesByCategory.entrySet()) {
            sb.append(String.format("    - %-10s: $%.2f\n", entry.getKey(), entry.getValue()));
        }

        // 3. Profit
        double netProfit = totalRevenue - totalExpenses;
        sb.append("----------------------------------\n");
        sb.append(String.format("  NET PROFIT:      $%.2f\n", netProfit));
        sb.append("==================================\n\n");
        return sb.toString();
    }
    
    private String generateClassReport(LocalDate start, LocalDate end) {
        StringBuilder sb = new StringBuilder();
        sb.append("--- CLASS POPULARITY ---\n");
        
        // Get all bookings in the date range
        List<ClassBooking> bookings = store.getClassBookings().stream()
            .filter(b -> !b.getBookingTime().toLocalDate().isBefore(start) && !b.getBookingTime().toLocalDate().isAfter(end))
            .collect(Collectors.toList());
            
        // Group by class name
        Map<String, Long> bookingsByClass = bookings.stream()
            .collect(Collectors.groupingBy(ClassBooking::getClassName, Collectors.counting()));
            
        if (bookingsByClass.isEmpty()) {
            sb.append("  No class bookings in this period.\n");
        } else {
            bookingsByClass.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue())) // Sort descending
                .forEach(entry -> {
                    sb.append(String.format("  %-25s: %d bookings\n", entry.getKey(), entry.getValue()));
                });
        }
        
        sb.append("==================================\n\n");
        return sb.toString();
    }

    private String generateAttendanceReport(LocalDate start, LocalDate end) {
        StringBuilder sb = new StringBuilder();
        sb.append("--- ATTENDANCE SUMMARY ---\n");
        
        List<AttendanceLog> logs = store.getAttendanceLogs().stream()
            .filter(log -> !log.getCheckInTimeFormatted().isBlank())
            .filter(log -> {
                LocalDate logDate = LocalDateTime.parse(log.getCheckInTimeFormatted(), java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).toLocalDate();
                return !logDate.isBefore(start) && !logDate.isAfter(end);
            })
            .collect(Collectors.toList());
            
        long totalCheckins = logs.size();
        sb.append(String.format("  Total check-ins: %d\n\n", totalCheckins));
        
        // Group by Day of Week
        Map<java.time.DayOfWeek, Long> checkinsByDay = logs.stream()
            .collect(Collectors.groupingBy(
                log -> LocalDateTime.parse(log.getCheckInTimeFormatted(), java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).getDayOfWeek(),
                Collectors.counting()
            ));

        sb.append("  Check-ins by Day of Week:\n");
        for (java.time.DayOfWeek day : java.time.DayOfWeek.values()) {
            sb.append(String.format("    - %-10s: %d\n", day, checkinsByDay.getOrDefault(day, 0L)));
        }

        sb.append("==================================\n\n");
        return sb.toString();
    }
    

    // --- ============ REVIEWS PANEL (Unchanged) ============ ---
    private JPanel createReviewsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        reviewTableModel = new ReviewTableModel(store.getReviews());
        JTable table = new JTable(reviewTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JToolBar tb = new JToolBar(); tb.setFloatable(false);
        tb.setBackground(new Color(245,245,250));
        RoundedButton btnAdd = new RoundedButton("Add Review"); btnAdd.setBackground(new Color(160,220,255));
        tb.add(btnAdd);
        btnAdd.addActionListener(e -> {
            ReviewDialog dlg = new ReviewDialog(this, store.getMembers(), store.getTrainers());
            dlg.setVisible(true);
            if (dlg.isSucceeded()) {
                store.addReview(dlg.getReview());
                reviewTableModel.fireTableDataChanged();
            }
        });
        p.add(tb, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }


    // --- ============ Table Models ============ ---
    
    // --- (CartTableModel - NEW) ---
    private static class CartTableModel extends AbstractTableModel {
        private final String[] cols = {"Item", "Qty", "Price"};
        private List<InventoryItem> items = new ArrayList<>();
        
        public void addItem(InventoryItem item) {
            items.add(item);
            fireTableDataChanged();
        }
        
        public void clear() {
            items.clear();
            fireTableDataChanged();
        }
        
        public double getTotal() {
            return items.stream().mapToDouble(InventoryItem::getPrice).sum();
        }
        
        public Map<InventoryItem, Integer> getCartContents() {
            return items.stream()
                .collect(Collectors.groupingBy(item -> item, Collectors.summingInt(item -> 1)));
        }
        
        public int getRowCount() { return items.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            InventoryItem item = items.get(r);
            switch(c) {
                case 0: return item.getName();
                case 1: return 1; // Simple cart, each row is 1 item
                case 2: return String.format("$%.2f", item.getPrice());
                default: return "";
            }
        }
    }

    // --- (MemberTableModel - Unchanged) ---
    private static class MemberTableModel extends AbstractTableModel {
        private final String[] cols = {"ID","Name","Age","Weight","Height","BMI","Plan","Expiry", "Trainer", "Sessions"};
        private List<Member> members;
        public MemberTableModel(List<Member> members) { this.members = members; }
        public int getRowCount() { return members.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Member getMemberAt(int r) { return members.get(r); }
        public Object getValueAt(int r, int c) {
            Member m = members.get(r);
            switch(c) {
                case 0: return m.getId().substring(0,6);
                case 1: return m.getName();
                case 2: return m.getAge();
                case 3: return m.getWeightKg();
                case 4: return m.getHeightCm();
                case 5: return String.format("%.1f", m.getBmi());
                case 6: return m.getPlan();
                case 7: return (m.getMembershipExpiry()==null?"-":m.getMembershipExpiry().toString());
                case 8: return (m.getAssignedTrainerName() == null ? "-" : m.getAssignedTrainerName());
                case 9: return m.getSessionsAttended();
                default: return "";
            }
        }
    }

    // --- (TrainerTableModel - MODIFIED) ---
    private static class TrainerTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Name", "Bio", "Pay Type", "Pay Rate"}; // Added new cols
        private List<Trainer> trainers;
        public TrainerTableModel(List<Trainer> trainers) { this.trainers = trainers; }
        public int getRowCount() { return trainers.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            Trainer t = trainers.get(r);
            switch(c) {
                case 0: return t.getId().substring(0, 6);
                case 1: return t.getName();
                case 2: return t.getBio();
                case 3: return t.getPayType(); // New
                case 4: // New
                    if(t.getPayType() == Trainer.PayType.SALARY) {
                        return String.format("$%.2f /yr", t.getPayRate());
                    } else {
                        return String.format("$%.2f /class", t.getPayRate());
                    }
                default: return "";
            }
        }
    }

    // --- (EquipmentTableModel - Unchanged) ---
    private static class EquipmentTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Name", "Quantity", "Status"};
        private List<Equipment> equipments;
        public EquipmentTableModel(List<Equipment> equipments) { this.equipments = equipments; }
        public int getRowCount() { return equipments.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            Equipment eq = equipments.get(r);
            switch(c) {
                case 0: return eq.getId().substring(0, 6);
                case 1: return eq.getName();
                case 2: return eq.getQuantity();
                case 3: return eq.getStatus();
                default: return "";
            }
        }
    }
    
    // --- (InventoryTableModel - NEW) ---
    private static class InventoryTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Name", "Price", "Stock Quantity"};
        private List<InventoryItem> items;
        public InventoryTableModel(List<InventoryItem> items) { this.items = items; }
        public int getRowCount() { return items.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            InventoryItem item = items.get(r);
            switch(c) {
                case 0: return item.getItemId().substring(0, 6);
                case 1: return item.getName();
                case 2: return String.format("$%.2f", item.getPrice());
                case 3: return item.getStockQuantity();
                default: return "";
            }
        }
    }

    // --- (PaymentTableModel - Unchanged) ---
    private static class PaymentTableModel extends AbstractTableModel {
        private final String[] cols = {"Payment ID", "Date", "Member/Customer", "Amount", "Description", "Method"};
        private List<Payment> payments;
        public PaymentTableModel(List<Payment> payments) { this.payments = payments; }
        public int getRowCount() { return payments.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            // Sort by date descending
            Payment p = payments.get(payments.size() - 1 - r);
            switch(c) {
                case 0: return p.getPaymentId().substring(0, 6);
                case 1: return p.getDate().toString();
                case 2: return p.getMemberName();
                case 3: return String.format("$%.2f", p.getAmount());
                case 4: return p.getDescription();
                case 5: return p.getMethod();
                default: return "";
            }
        }
    }
    
    // --- (AttendanceLogTableModel - Unchanged) ---
    private static class AttendanceLogTableModel extends AbstractTableModel {
        private final String[] cols = {"Log ID", "Member Name", "Check-In Time"};
        private List<AttendanceLog> logs;
        public AttendanceLogTableModel(List<AttendanceLog> logs) { this.logs = logs; }
        public int getRowCount() { return logs.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            AttendanceLog log = logs.get(logs.size() - 1 - r);
            switch(c) {
                case 0: return log.getId().substring(0, 6);
                case 1: return log.getMemberName();
                case 2: return log.getCheckInTimeFormatted();
                default: return "";
            }
        }
    }
    
    // --- (ReviewTableModel - Unchanged) ---
    private static class ReviewTableModel extends AbstractTableModel {
        private final String[] cols = {"Date", "Member", "Trainer", "Rating", "Comment"};
        private List<Review> reviews;
        public ReviewTableModel(List<Review> reviews) { this.reviews = reviews; }
        public int getRowCount() { return reviews.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            Review rev = reviews.get(r);
            switch(c) {
                case 0: return rev.getDate().toString();
                case 1: return rev.getMemberName();
                case 2: return rev.getTrainerName();
                case 3: return "⭐".repeat(rev.getRating());
                case 4: return rev.getComment();
                default: return "";
            }
        }
    }
    
    // --- (ExpenseTableModel - Unchanged) ---
    private static class ExpenseTableModel extends AbstractTableModel {
        private final String[] cols = {"Date", "Amount", "Category", "Description"};
        private List<Expense> expenses;
        public ExpenseTableModel(List<Expense> expenses) { this.expenses = expenses; }
        public int getRowCount() { return expenses.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
             // Sort by date descending
            Expense ex = expenses.get(expenses.size() - 1 - r);
            switch(c) {
                case 0: return ex.getDate().toString();
                case 1: return String.format("$%.2f", ex.getAmount());
                case 2: return ex.getCategory();
                case 3: return ex.getDescription();
                default: return "";
            }
        }
    }
    
    // --- (ClassTableModel - Unchanged) ---
    private static class ClassTableModel extends AbstractTableModel {
        private final String[] cols = {"Class Name", "Trainer", "Date/Time", "Slots"};
        private List<GymClass> classes;
        public ClassTableModel(List<GymClass> classes) { this.classes = classes; }
        public int getRowCount() { return classes.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            GymClass gc = classes.get(r);
            switch(c) {
                case 0: return gc.getName();
                case 1: return gc.getTrainerName();
                case 2: return gc.getDateTimeFormatted();
                case 3: return gc.getSlotsAvailable();
                default: return "";
            }
        }
    }

    // --- ============ Custom Cell Renderers (Unchanged) ============ ---
    
    static class EquipmentStatusRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            Equipment.EquipmentStatus status = (Equipment.EquipmentStatus) value;
            switch (status) {
                case GOOD: c.setBackground(new Color(220, 255, 220)); c.setForeground(Color.BLACK); break;
                case NEEDS_REPAIR: c.setBackground(new Color(255, 255, 200)); c.setForeground(Color.BLACK); break;
                case ORDER_NEW: c.setBackground(new Color(255, 200, 200)); c.setForeground(Color.BLACK); break;
            }
            if (isSelected) {
                c.setBackground(table.getSelectionBackground());
                c.setForeground(table.getSelectionForeground());
            }
            return c;
        }
    }
}