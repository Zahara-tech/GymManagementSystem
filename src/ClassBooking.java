
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class ClassBooking implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String bookingId;
    private String classId;
    private String memberId;
    
    // Denormalized data for easy display
    private String className;
    private String memberName;
    private LocalDateTime bookingTime;

    public ClassBooking(String classId, String memberId, String className, String memberName) {
        this.bookingId = UUID.randomUUID().toString();
        this.classId = classId;
        this.memberId = memberId;
        this.className = className;
        this.memberName = memberName;
        this.bookingTime = LocalDateTime.now();
    }

    // Getters
    public String getBookingId() { return bookingId; }
    public String getClassId() { return classId; }
    public String getMemberId() { return memberId; }
    public String getClassName() { return className; }
    public String getMemberName() { return memberName; }
    public LocalDateTime getBookingTime() { return bookingTime; }
}