import java.math.BigDecimal;
import java.util.Objects;

public final class DeliveryOrder {
    private final String orderId;
    private final String customerName;
    private final BigDecimal weight;
    private final String destination;
    private final DeliveryPriority priority;
    private final Location location;

    public DeliveryOrder(String orderId, String customerName, BigDecimal weight, String destination,
                         DeliveryPriority priority, Location location) {
        this.orderId = requireText(orderId, "Order ID");
        this.customerName = requireText(customerName, "Customer name");
        this.destination = requireText(destination, "Destination");
        this.weight = Objects.requireNonNull(weight, "Weight");
        if (weight.signum() <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero.");
        }
        this.priority = Objects.requireNonNull(priority, "Priority");
        this.location = Objects.requireNonNull(location, "Location");
    }

    private static String requireText(String text, String field) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank.");
        }
        return text.strip();
    }

    public String getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public BigDecimal getWeight() { return weight; }
    public String getDestination() { return destination; }
    public DeliveryPriority getPriority() { return priority; }
    public Location getLocation() { return location; }
}
