
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class GymClass implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String classId;
    private String name;
    private String trainerId;
    private String trainerName; // Denormalized for table display
    private LocalDateTime dateTime;
    private int maxCapacity;
    private int currentEnrollment;

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public GymClass() {
        this.classId = UUID.randomUUID().toString();
        this.currentEnrollment = 0;
    }

    // Getters
    public String getClassId() { return classId; }
    public String getName() { return name; }
    public String getTrainerId() { return trainerId; }
    public String getTrainerName() { return trainerName; }
    public LocalDateTime getDateTime() { return dateTime; }
    public int getMaxCapacity() { return maxCapacity; }
    public int getCurrentEnrollment() { return currentEnrollment; }
    
    public String getDateTimeFormatted() {
        return dateTime.format(dtf);
    }
    
    public String getSlotsAvailable() {
        return currentEnrollment + " / " + maxCapacity;
    }
    
    public boolean isFull() {
        return currentEnrollment >= maxCapacity;
    }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setTrainerId(String trainerId) { this.trainerId = trainerId; }
    public void setTrainerName(String trainerName) { this.trainerName = trainerName; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }

    // Enrollment logic
    public boolean addMember() {
        if (isFull()) return false;
        currentEnrollment++;
        return true;
    }
    
    public void removeMember() {
        if (currentEnrollment > 0) {
            currentEnrollment--;
        }
    }
    
    @Override
    public String toString() {
        return name + " (" + getDateTimeFormatted() + ")";
    }
}