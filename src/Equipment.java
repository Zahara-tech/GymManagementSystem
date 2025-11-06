
import java.io.Serializable;
import java.util.UUID;

public class Equipment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private int quantity;
    private EquipmentStatus status;

    public enum EquipmentStatus {
        GOOD,
        NEEDS_REPAIR,
        ORDER_NEW
    }

    public Equipment() {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public EquipmentStatus getStatus() { return status; }
    public void setStatus(EquipmentStatus status) { this.status = status; }

    @Override
    public String toString() {
        return name + " (x" + quantity + ")";
    }
}