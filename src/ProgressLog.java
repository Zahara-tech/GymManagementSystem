
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class ProgressLog implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String logId;
    private String memberId;
    private LocalDate date;
    private double weightKg;
    private double bodyFatPercent;
    private String notes;

    public ProgressLog(String memberId, LocalDate date, double weightKg, double bodyFatPercent, String notes) {
        this.logId = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.date = date;
        this.weightKg = weightKg;
        this.bodyFatPercent = bodyFatPercent;
        this.notes = notes;
    }

    // Getters
    public String getLogId() { return logId; }
    public String getMemberId() { return memberId; }
    public LocalDate getDate() { return date; }
    public double getWeightKg() { return weightKg; }
    public double getBodyFatPercent() { return bodyFatPercent; }
    public String getNotes() { return notes; }
}