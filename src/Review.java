
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class Review implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String memberId;
    private String memberName;
    private String trainerId;
    private String trainerName;
    private int rating; // 1-5
    private String comment;
    private LocalDate date;

    public Review() {
        this.id = UUID.randomUUID().toString();
        this.date = LocalDate.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    public String getTrainerId() { return trainerId; }
    public void setTrainerId(String trainerId) { this.trainerId = trainerId; }
    public String getTrainerName() { return trainerName; }
    public void setTrainerName(String trainerName) { this.trainerName = trainerName; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDate getDate() { return date; }
}