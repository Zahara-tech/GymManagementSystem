
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class Expense implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum ExpenseCategory {
        RENT,
        UTILITIES,
        SALARIES,
        EQUIPMENT,
        MARKETING,
        OTHER
    }

    private String expenseId;
    private LocalDate date;
    private double amount;
    private ExpenseCategory category;
    private String description;

    public Expense() {
        this.expenseId = UUID.randomUUID().toString();
        this.date = LocalDate.now();
    }

    // Getters and Setters
    public String getExpenseId() { return expenseId; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public ExpenseCategory getCategory() { return category; }
    public void setCategory(ExpenseCategory category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}