import java.util.ArrayList;
import java.util.List;

public final class Route {
    private final List<DeliveryOrder> stops;
    private final double distanceKm;

    private Route(List<DeliveryOrder> stops, double distanceKm) {
        this.stops = List.copyOf(stops);
        this.distanceKm = distanceKm;
    }

    public List<DeliveryOrder> getStops() { return stops; }
    public double getDistanceKm() { return distanceKm; }

    public static Route forVehicle(Vehicle vehicle) {
        List<DeliveryOrder> original = vehicle.getAssignedOrders();
        List<DeliveryOrder> remaining = new ArrayList<>(original);
        List<DeliveryOrder> reordered = new ArrayList<>();
        Location position = vehicle.getStart();
        double reorderedDistance = 0;
        while (!remaining.isEmpty()) {
            int nearest = 0;
            double nearestDistance = Double.POSITIVE_INFINITY;
            for (int i = 0; i < remaining.size(); i++) {
                double distance = position.distanceTo(remaining.get(i).getLocation());
                if (distance < nearestDistance) {
                    nearest = i;
                    nearestDistance = distance;
                }
            }
            DeliveryOrder stop = remaining.remove(nearest);
            reordered.add(stop);
            reorderedDistance += nearestDistance;
            position = stop.getLocation();
        }

        position = vehicle.getStart();
        double originalDistance = 0;
        for (DeliveryOrder stop : original) {
            originalDistance += position.distanceTo(stop.getLocation());
            position = stop.getLocation();
        }
        if (reorderedDistance < originalDistance) {
            return new Route(reordered, reorderedDistance);
        }
        return new Route(original, originalDistance);
    }
}
