import java.util.List;
import java.util.ArrayList;
public class Vehicle
{
    private final String vehicleId;
    private final double maxCapacity;
    private double currentLoad;
    private final List<DeliveryOrder> assignedOrders;
    public Vehicle(String vehicleId, double maxCapacity)
    {
        if(vehicleId==null || vehicleId.isBlank())
        {
            throw new IllegalArgumentException("Vehicle ID cannot be null or blank.");
        }
        if(!Double.isFinite(maxCapacity) || maxCapacity <= 0)
        {
            throw new IllegalArgumentException("Weight must be greater than zero.");
        }
        this.vehicleId=vehicleId;
        this.maxCapacity=maxCapacity;
        this.currentLoad = 0;
        this.assignedOrders = new ArrayList<>();
    }
    public String getVehicleId()
    {
        return vehicleId;
    }

    public double getMaxCapacity()
    {
        return maxCapacity;
    }

    public double getCurrentLoad()
    {
        return currentLoad;
    }
    public double getRemainingCapacity()
    {
        return maxCapacity-currentLoad;
    }
    public boolean canFit(DeliveryOrder order)
    {
        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }
        return order.getWeight()<=getRemainingCapacity();
    }
    public boolean assignOrder(DeliveryOrder order)
    {
        if (!canFit(order)) {
            return false;
        }

        for (DeliveryOrder existingOrder : assignedOrders) {

            if (existingOrder.getOrderId()
                    .equals(order.getOrderId())) {
                return false;
            }
        }

        assignedOrders.add(order);
        currentLoad += order.getWeight();

        return true;
    }
    public List<DeliveryOrder> getAssignedOrders() {
        return List.copyOf(assignedOrders);
    }

    public double getUtilizationPercentage() {
        return (currentLoad / maxCapacity) * 100;
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "vehicleId='" + vehicleId + '\'' +
                ", maxCapacity=" + maxCapacity +
                ", currentLoad=" + currentLoad +
                ", remainingCapacity=" + getRemainingCapacity() +
                ", utilization=" + getUtilizationPercentage() + "%" +
                '}';
    }

}