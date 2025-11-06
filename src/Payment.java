
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String paymentId;
    private String memberId;
    private String memberName; // Denormalized for easier display
    private double amount;
    private LocalDate date;
    private String method; // online/offline/note
    private String description; // e.g., "Yearly Plan"

    public Payment(String memberId, String memberName, double amount, LocalDate date, String method, String description) {
        this.paymentId = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.memberName = memberName;
        this.amount = amount;
        this.date = date;
        this.method = method;
        this.description = description;
    }

    public String getPaymentId() { return paymentId; }
    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getMethod() { return method; }
    public String getDescription() { return description; }
}