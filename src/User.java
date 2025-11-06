
import java.io.Serializable;
import java.util.UUID;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum Role {
        ADMIN,
        TRAINER,
        STAFF
    }

    private String userId;
    private String username;
    private String password; // In a real app, this would be hashed!
    private Role role;
    private String linkedTrainerId; // Links a TRAINER user to a Trainer object

    public User(String username, String password, Role role) {
        this.userId = UUID.randomUUID().toString();
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getters
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public String getLinkedTrainerId() { return linkedTrainerId; }

    // Setter
    public void setLinkedTrainerId(String linkedTrainerId) {
        this.linkedTrainerId = linkedTrainerId;
    }
}