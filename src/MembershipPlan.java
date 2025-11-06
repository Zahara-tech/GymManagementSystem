
import java.time.LocalDate;

public enum MembershipPlan {
    MONTHLY(30, 50.0),
    QUARTERLY(90, 130.0),
    YEARLY(365, 450.0);

    private final int days;
    private final double price;

    MembershipPlan(int days, double price) {
        this.days = days;
        this.price = price;
    }

    public LocalDate expiryFrom(LocalDate start) {
        return start.plusDays(days);
    }
    
    public double getPrice() {
        return price;
    }
}