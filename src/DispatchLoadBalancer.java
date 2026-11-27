import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DispatchLoadBalancer {
    public enum UnassignedReason {
        DUPLICATE_ORDER_ID,
        NO_VEHICLES,
        EXCEEDS_MAX_VEHICLE_CAPACITY,
        INSUFFICIENT_REMAINING_CAPACITY
    }

    public static final class UnassignedOrder {
        private final DeliveryOrder order;
        private final UnassignedReason reason;

        private UnassignedOrder(DeliveryOrder order, UnassignedReason reason) {
            this.order = order;
            this.reason = reason;
        }

        public DeliveryOrder getOrder() { return order; }
        public UnassignedReason getReason() { return reason; }
    }

    private final List<Vehicle> vehicles;

    public DispatchLoadBalancer(List<Vehicle> vehicles) {
        this.vehicles = List.copyOf(vehicles);
        Set<String> ids = new HashSet<>();
        for (Vehicle vehicle : this.vehicles) {
            if (!ids.add(vehicle.getVehicleId())) {
                throw new IllegalArgumentException("Duplicate vehicle ID: " + vehicle.getVehicleId());
            }
        }
        assignedIds();
    }

    public List<UnassignedOrder> dispatch(List<DeliveryOrder> orders) {
        List<DeliveryOrder> pending = new ArrayList<>(List.copyOf(orders));
        pending.sort(Comparator.comparing(DeliveryOrder::getPriority).reversed()
                .thenComparing(DeliveryOrder::getWeight, Comparator.reverseOrder())
                .thenComparing(DeliveryOrder::getOrderId));

        Set<String> seenIds = assignedIds();
        BigDecimal largestCapacity = BigDecimal.ZERO;
        for (Vehicle vehicle : vehicles) {
            largestCapacity = largestCapacity.max(vehicle.getMaxCapacity());
        }

        List<UnassignedOrder> unassigned = new ArrayList<>();
        for (DeliveryOrder order : pending) {
            if (!seenIds.add(order.getOrderId())) {
                unassigned.add(new UnassignedOrder(order, UnassignedReason.DUPLICATE_ORDER_ID));
                continue;
            }
            Vehicle vehicle = findVehicle(order);
            if (vehicle != null) {
                vehicle.assignOrder(order);
            } else if (vehicles.isEmpty()) {
                unassigned.add(new UnassignedOrder(order, UnassignedReason.NO_VEHICLES));
            } else if (order.getWeight().compareTo(largestCapacity) > 0) {
                unassigned.add(new UnassignedOrder(order, UnassignedReason.EXCEEDS_MAX_VEHICLE_CAPACITY));
            } else {
                unassigned.add(new UnassignedOrder(order, UnassignedReason.INSUFFICIENT_REMAINING_CAPACITY));
            }
        }
        return List.copyOf(unassigned);
    }

    private Set<String> assignedIds() {
        Set<String> ids = new HashSet<>();
        for (Vehicle vehicle : vehicles) {
            for (DeliveryOrder order : vehicle.getAssignedOrders()) {
                if (!ids.add(order.getOrderId())) {
                    throw new IllegalArgumentException("Order already assigned twice: " + order.getOrderId());
                }
            }
        }
        return ids;
    }

    private Vehicle findVehicle(DeliveryOrder order) {
        Vehicle best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (Vehicle vehicle : vehicles) {
            if (!vehicle.canFit(order)) {
                continue;
            }
            double distance = vehicle.getCurrentLocation().distanceTo(order.getLocation());
            if (distance < bestDistance || (distance == bestDistance && winsTie(vehicle, best))) {
                best = vehicle;
                bestDistance = distance;
            }
        }
        return best;
    }

    private boolean winsTie(Vehicle candidate, Vehicle best) {
        int capacityComparison = candidate.getRemainingCapacity().compareTo(best.getRemainingCapacity());
        return capacityComparison < 0
                || (capacityComparison == 0 && candidate.getVehicleId().compareTo(best.getVehicleId()) < 0);
    }
}
