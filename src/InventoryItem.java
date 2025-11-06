
import java.io.Serializable;
import java.util.UUID;

public class InventoryItem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String itemId;
    private String name;
    private double price;
    private int stockQuantity;

    public InventoryItem() {
        this.itemId = UUID.randomUUID().toString();
    }

    // Getters
    public String getItemId() { return itemId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    
    // Logic
    public void sell(int quantity) {
        this.stockQuantity -= quantity;
    }
    
    @Override
    public String toString() {
        // Used in JComboBoxes/JLists
        return String.format("%s ($%.2f)", name, price);
    }
}