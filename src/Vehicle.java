import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class Vehicle {
    private final String vehicleId;
    private final BigDecimal maxCapacity;
    private final Location start;
    private final List<DeliveryOrder> assignedOrders = new ArrayList<>();
    private final Set<String> assignedIds = new HashSet<>();
    private BigDecimal currentLoad = BigDecimal.ZERO;
    private Location currentLocation;

    public Vehicle(String vehicleId, BigDecimal maxCapacity, Location start) {
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("Vehicle ID cannot be blank.");
        }
        this.vehicleId = vehicleId.strip();
        this.maxCapacity = Objects.requireNonNull(maxCapacity, "Capacity");
        if (maxCapacity.signum() <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        this.start = Objects.requireNonNull(start, "Start location");
        this.currentLocation = start;
    }

    public String getVehicleId() { return vehicleId; }
    public BigDecimal getMaxCapacity() { return maxCapacity; }
    public BigDecimal getCurrentLoad() { return currentLoad; }
    public Location getStart() { return start; }
    public Location getCurrentLocation() { return currentLocation; }

    public BigDecimal getRemainingCapacity() {
        return maxCapacity.subtract(currentLoad);
    }

    public boolean canFit(DeliveryOrder order) {
        return order.getWeight().compareTo(getRemainingCapacity()) <= 0;
    }

    public boolean assignOrder(DeliveryOrder order) {
        if (!canFit(order) || !assignedIds.add(order.getOrderId())) {
            return false;
        }
        assignedOrders.add(order);
        currentLoad = currentLoad.add(order.getWeight());
        currentLocation = order.getLocation();
        return true;
    }

    public List<DeliveryOrder> getAssignedOrders() {
        return List.copyOf(assignedOrders);
    }
}
