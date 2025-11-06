
import java.io.Serializable;
import java.util.UUID;

public class Trainer implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private String bio;

    // --- New Fields ---
    public enum PayType {
        SALARY,
        PER_CLASS
    }
    private PayType payType;
    private double payRate; // Annual salary or per-class rate

    public Trainer() { 
        this.id = UUID.randomUUID().toString(); 
        this.payType = PayType.SALARY; // Default
        this.payRate = 30000; // Default
    }
    
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    // --- New Getters/Setters ---
    public PayType getPayType() { return payType; }
    public void setPayType(PayType payType) { this.payType = payType; }
    public double getPayRate() { return payRate; }
    public void setPayRate(double payRate) { this.payRate = payRate; }

    @Override
    public String toString() { return name; }
}