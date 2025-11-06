

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class AttendanceLog implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String memberId;
    private String memberName;
    private LocalDateTime checkInTime;

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AttendanceLog(String memberId, String memberName, LocalDateTime checkInTime) {
        this.id = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.memberName = memberName;
        this.checkInTime = checkInTime;
    }

    public String getId() { return id; }
    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public String getCheckInTimeFormatted() {
        return checkInTime.format(dtf);
    }
}