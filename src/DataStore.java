
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DATA_FILE = "gym_data.ser";

    // --- List Declarations ---
    private List<Member> members;
    private List<Trainer> trainers;
    private List<Equipment> equipments;
    private List<Payment> payments;
    private List<AttendanceLog> attendanceLogs;
    private List<Review> reviews;
    private List<User> users;
    private List<ProgressLog> progressLogs;
    private List<Expense> expenses;
    private List<GymClass> gymClasses;
    private List<ClassBooking> classBookings;
    
    // --- New List ---
    private List<InventoryItem> inventoryItems;

    private static DataStore instance;

    // --- Constructor ---
    private DataStore() {
        members = new ArrayList<>();
        trainers = new ArrayList<>();
        equipments = new ArrayList<>();
        payments = new ArrayList<>();
        attendanceLogs = new ArrayList<>();
        reviews = new ArrayList<>();
        users = new ArrayList<>();
        progressLogs = new ArrayList<>();
        expenses = new ArrayList<>();
        gymClasses = new ArrayList<>();
        classBookings = new ArrayList<>();
        inventoryItems = new ArrayList<>(); // Initialize new list
    }

    public static DataStore load() {
        File f = new File(DATA_FILE);
        if (!f.exists()) {
            instance = new DataStore(); 
            instance.seedInitialData(); 
            return instance;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            instance = (DataStore) ois.readObject();
            
            // --- Null checks for loading old save files ---
            if (instance.members == null) instance.members = new ArrayList<>();
            if (instance.trainers == null) instance.trainers = new ArrayList<>();
            if (instance.equipments == null) instance.equipments = new ArrayList<>();
            if (instance.payments == null) instance.payments = new ArrayList<>();
            if (instance.attendanceLogs == null) instance.attendanceLogs = new ArrayList<>();
            if (instance.reviews == null) instance.reviews = new ArrayList<>();
            if (instance.users == null) instance.users = new ArrayList<>();
            if (instance.progressLogs == null) instance.progressLogs = new ArrayList<>();
            if (instance.expenses == null) instance.expenses = new ArrayList<>();
            if (instance.gymClasses == null) instance.gymClasses = new ArrayList<>();
            if (instance.classBookings == null) instance.classBookings = new ArrayList<>();
            if (instance.inventoryItems == null) instance.inventoryItems = new ArrayList<>(); // Add null check
            
            if (instance.users.isEmpty()) {
                instance.seedInitialUsers();
            }
            
            return instance;
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback
            instance = new DataStore(); 
            instance.seedInitialData();
            return instance;
        }
    }
    
    public static void save() {
        if (instance == null) return;
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(instance);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Getters ---
    public List<Member> getMembers() { return members; }
    public List<Trainer> getTrainers() { return trainers; }
    public List<Equipment> getEquipments() { return equipments; }
    public List<Payment> getPayments() { return payments; }
    public List<AttendanceLog> getAttendanceLogs() { return attendanceLogs; }
    public List<Review> getReviews() { return reviews; }
    public List<User> getUsers() { return users; }
    public List<ProgressLog> getProgressLogs() { return progressLogs; }
    public List<Expense> getExpenses() { return expenses; }
    public List<GymClass> getGymClasses() { return gymClasses; }
    public List<ClassBooking> getClassBookings() { return classBookings; }
    public List<InventoryItem> getInventoryItems() { return inventoryItems; } // New getter

    // --- Add/Remove Methods ---
    public void addMember(Member m) { members.add(m); }
    public void removeMember(Member m) { members.remove(m); }
    public void addTrainer(Trainer t) { trainers.add(t); }
    public void removeTrainer(Trainer t) { trainers.remove(t); }
    public void addEquipment(Equipment e) { equipments.add(e); }
    public void removeEquipment(Equipment e) { equipments.remove(e); }
    public void addPayment(Payment p) { payments.add(p); }
    public void addAttendanceLog(AttendanceLog log) { attendanceLogs.add(log); }
    public void addReview(Review r) { reviews.add(r); }
    public void addProgressLog(ProgressLog log) { progressLogs.add(log); }
    public void addExpense(Expense e) { expenses.add(e); } 
    public void removeExpense(Expense e) { expenses.remove(e); }
    public void addGymClass(GymClass gc) { gymClasses.add(gc); }
    public void removeGymClass(GymClass gc) { gymClasses.remove(gc); }
    public void addClassBooking(ClassBooking cb) { classBookings.add(cb); }
    public void removeClassBooking(ClassBooking cb) { classBookings.remove(cb); }
    public void addInventoryItem(InventoryItem item) { inventoryItems.add(item); } // New method
    public void removeInventoryItem(InventoryItem item) { inventoryItems.remove(item); } // New method


    // --- Seeding Data ---
    private void seedInitialData() {
        
        // Seed 10 Trainers (with new pay info)
        String[] trainerNames = {"John Smith", "Emily White", "Michael B.", "Sarah Jenk", "David Lee", "Chris R.", "Amanda X.", "Kevin P.", "Laura K.", "Tom Wilson"};
        String[] bios = {"PT", "Yoga", "CrossFit", "Nutrition", "Cardio", "Functional", "Group", "Bodybuilding", "Rehab", "Beginner"};
        for (int i = 0; i < 10; i++) {
            Trainer t = new Trainer();
            t.setName(trainerNames[i]);
            t.setBio(bios[i]);
            // Set pay info
            if (i % 3 == 0) { // Some are salary
                t.setPayType(Trainer.PayType.SALARY);
                t.setPayRate(50000 + (i * 1500)); // 50k, 54.5k, etc.
            } else { // Most are per-class
                t.setPayType(Trainer.PayType.PER_CLASS);
                t.setPayRate(50 + (i * 2)); // $50, $52, etc.
            }
            this.addTrainer(t);
        }
        
        // (Seed Equipment - unchanged)
        String[] eqNames = {"Treadmill", "Dumbbell Set (5-50kg)", "Bench Press", "Leg Press Machine", "Elliptical"};
        for(int i=0; i<eqNames.length; i++) {
            Equipment eq = new Equipment();
            eq.setName(eqNames[i]);
            eq.setQuantity(ThreadLocalRandom.current().nextInt(2, 6));
            eq.setStatus(Equipment.EquipmentStatus.GOOD);
            this.addEquipment(eq);
        }
        Equipment needsOrder = new Equipment();
        needsOrder.setName("Rowing Machine");
        needsOrder.setQuantity(1);
        needsOrder.setStatus(Equipment.EquipmentStatus.ORDER_NEW);
        this.addEquipment(needsOrder);
        
        // --- Seed Inventory ---
        String[] itemNames = {"Protein Bar", "Water Bottle", "Energy Drink", "Gym T-Shirt", "Lock"};
        double[] itemPrices = {3.50, 5.00, 4.00, 20.00, 8.00};
        for (int i=0; i<itemNames.length; i++) {
            InventoryItem item = new InventoryItem();
            item.setName(itemNames[i]);
            item.setPrice(itemPrices[i]);
            item.setStockQuantity(ThreadLocalRandom.current().nextInt(10, 50));
            this.addInventoryItem(item);
        }
        // Add a low-stock item for alerts
        InventoryItem lowStockItem = new InventoryItem();
        lowStockItem.setName("Protein Powder Tub");
        lowStockItem.setPrice(45.00);
        lowStockItem.setStockQuantity(3); // Low stock!
        this.addInventoryItem(lowStockItem);
        // ---

        // (Seed Members - unchanged)
        String[] memberNames = {
            "Alice", "Bob", "Charlie", "Diana", "Eve", "Frank", "Grace", "Heidi", "Ivan", "Judy",
            "Mallory", "Nate", "Olivia", "Peggy", "Sybil", "Trent", "Victor", "Walter", "Wendy", "Zoe"
        };
        for (int i = 0; i < 20; i++) {
            Member m = new Member();
            m.setName(memberNames[i] + " " + (char)('A' + i) + ".");
            m.setAge(ThreadLocalRandom.current().nextInt(18, 60));
            m.setWeightKg(ThreadLocalRandom.current().nextDouble(50.0, 100.0));
            m.setHeightCm(ThreadLocalRandom.current().nextDouble(150.0, 190.0));
            MembershipPlan plan = (i % 2 == 0) ? MembershipPlan.YEARLY : MembershipPlan.MONTHLY;
            m.setPlan(plan);
            m.setMembershipExpiry(plan.expiryFrom(LocalDate.now().minusDays(ThreadLocalRandom.current().nextInt(0, 100))));
            Trainer assignedTrainer = this.trainers.get(i % 10);
            m.setAssignedTrainerId(assignedTrainer.getId());
            m.setAssignedTrainerName(assignedTrainer.getName());
            m.setSessionsAttended(ThreadLocalRandom.current().nextInt(0, 50));
            this.addMember(m);
            Payment p = new Payment(m.getId(), m.getName(), plan.getPrice(), LocalDate.now().minusDays(30), "Online", plan.name() + " Plan");
            this.addPayment(p);
        }
        
        // (Seed Expenses - unchanged)
        Expense rent = new Expense();
        rent.setAmount(5000); rent.setCategory(Expense.ExpenseCategory.RENT); rent.setDate(LocalDate.now().withDayOfMonth(1)); rent.setDescription("Monthly Rent");
        this.addExpense(rent); 
        Expense utilities = new Expense();
        utilities.setAmount(800); utilities.setCategory(Expense.ExpenseCategory.UTILITIES); utilities.setDate(LocalDate.now().withDayOfMonth(5)); utilities.setDescription("Electric and Water");
        this.addExpense(utilities);

        // (Seed Users - unchanged)
        seedInitialUsers();
    }
    
    private void seedInitialUsers() {
        if (!users.isEmpty()) return;
        users.add(new User("admin", "admin", User.Role.ADMIN));
        users.add(new User("staff", "staff", User.Role.STAFF));
        for (Trainer t : trainers) {
            String username = t.getName().split(" ")[0].toLowerCase();
            User trainerUser = new User(username, "pass", User.Role.TRAINER);
            trainerUser.setLinkedTrainerId(t.getId());
            users.add(trainerUser);
        }
    }
}