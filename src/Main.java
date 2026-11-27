import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<DeliveryOrder> orders = new ArrayList<>();

        orders.add(new DeliveryOrder(
                "O101", "Rahul", 40,
                "Hyderabad", DeliveryPriority.HIGH
        ));

        orders.add(new DeliveryOrder(
                "O102", "Arjun", 30,
                "Secunderabad", DeliveryPriority.MEDIUM
        ));

        orders.add(new DeliveryOrder(
                "O103", "Kiran", 50,
                "Kukatpally", DeliveryPriority.LOW
        ));

        Vehicle vehicle = new Vehicle("V101", 100);

        for (DeliveryOrder order : orders) {

            boolean assigned = vehicle.assignOrder(order);

            System.out.println(
                    "Assigning " + order.getOrderId()
                            + ": " + assigned
            );
        }

        System.out.println("\n--- Vehicle Summary ---");

        System.out.println(
                "Vehicle ID: " + vehicle.getVehicleId()
        );

        System.out.println(
                "Maximum Capacity: "
                        + vehicle.getMaxCapacity() + " kg"
        );

        System.out.println(
                "Current Load: "
                        + vehicle.getCurrentLoad() + " kg"
        );

        System.out.println(
                "Remaining Capacity: "
                        + vehicle.getRemainingCapacity() + " kg"
        );

        System.out.println(
                "Utilization: "
                        + vehicle.getUtilizationPercentage() + "%"
        );

        System.out.println("\n--- Assigned Orders ---");

        for (DeliveryOrder order : vehicle.getAssignedOrders()) {
            System.out.println(order.getOrderId());
        }
    }
}