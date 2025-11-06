
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private int age;
    private double weightKg;
    private double heightCm;
    private MembershipPlan plan;
    private LocalDate membershipExpiry;
    
    // New fields
    private String assignedTrainerId;
    private String assignedTrainerName; // Denormalized for simpler table display
    private int sessionsAttended;

    public Member() {
        this.id = UUID.randomUUID().toString();
        this.sessionsAttended = 0; // Default
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }
    public double getHeightCm() { return heightCm; }
    public void setHeightCm(double heightCm) { this.heightCm = heightCm; }
    public MembershipPlan getPlan() { return plan; }
    public void setPlan(MembershipPlan plan) { this.plan = plan; }
    public LocalDate getMembershipExpiry() { return membershipExpiry; }
    public void setMembershipExpiry(LocalDate membershipExpiry) { this.membershipExpiry = membershipExpiry; }

    // New getters/setters
    public String getAssignedTrainerId() { return assignedTrainerId; }
    public void setAssignedTrainerId(String assignedTrainerId) { this.assignedTrainerId = assignedTrainerId; }
    public String getAssignedTrainerName() { return assignedTrainerName; }
    public void setAssignedTrainerName(String assignedTrainerName) { this.assignedTrainerName = assignedTrainerName; }
    public int getSessionsAttended() { return sessionsAttended; }
    public void setSessionsAttended(int sessionsAttended) { this.sessionsAttended = sessionsAttended; }
    public void incrementSessions() { this.sessionsAttended++; }


    public double getBmi() {
        if (heightCm <= 0) return 0;
        double m = heightCm/100.0;
        return weightKg / (m*m);
    }

    @Override
    public String toString() {
        // Used in JComboBoxes
        return name;
    }
}