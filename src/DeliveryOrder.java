
public class DeliveryOrder {
//    Scanner sc=new Scanner(System.in);
    private final String orderId;
    private final String customerName;
    private final double weight;
    private final String destination;
    private final DeliveryPriority priority;
    public DeliveryOrder(String orderId,String customerName,double weight,String destination,DeliveryPriority priority)
    {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be null or blank.");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be null or blank.");
        }
        if (destination == null || destination.isBlank()) {
            throw new IllegalArgumentException("Destination cannot be null or blank.");
        }
        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero.");
        }
        if (priority == null) {
            throw new IllegalArgumentException("Priority cannot be null.");
        }
        this.orderId=orderId;
        this.customerName=customerName;
        this.weight=weight;
        this.destination=destination;
        this.priority=priority;
    }
    public String getOrderId()
    {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public double getWeight() {
        return weight;
    }

    public String getDestination() {
        return destination;
    }

    public DeliveryPriority getPriority() {
        return priority;
    }
    @Override
    public String toString()
    {
         return "Order{" +
            "orderId='" + orderId + '\'' +
            ", customerName='" + customerName + '\'' +
            ", destination='" + destination + '\'' +
            ", weight=" + weight +
            ", priority='" + priority + '\'' +
            '}';
    }
}
