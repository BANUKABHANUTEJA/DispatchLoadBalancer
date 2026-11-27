import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public final class Main {
    public static void main(String[] args) {
        if (args.length != 0 && args.length != 2) {
            System.err.println("Usage: java -cp out Main [orders.tsv vehicles.tsv]");
            System.exit(2);
        }

        Path ordersPath = Path.of(args.length == 0 ? "samples/orders.tsv" : args[0]);
        Path vehiclesPath = Path.of(args.length == 0 ? "samples/vehicles.tsv" : args[1]);
        try {
            List<DeliveryOrder> orders = readRows(ordersPath, 7, row -> new DeliveryOrder(
                    row[0], row[1], new BigDecimal(row[2]), row[3],
                    DeliveryPriority.valueOf(row[4].toUpperCase(Locale.ROOT)),
                    location(row[5], row[6])));
            List<Vehicle> vehicles = readRows(vehiclesPath, 4, row -> new Vehicle(
                    row[0], new BigDecimal(row[1]), location(row[2], row[3])));
            printPlan(vehicles, new DispatchLoadBalancer(vehicles).dispatch(orders), orders.size());
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Dispatch failed: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static Location location(String latitude, String longitude) {
        return new Location(Double.parseDouble(latitude), Double.parseDouble(longitude));
    }

    private static <T> List<T> readRows(Path path, int columns, Function<String[], T> parse)
            throws IOException {
        List<T> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.isBlank() || line.stripLeading().startsWith("#")) {
                    continue;
                }
                try {
                    String[] fields = line.split("\t", -1);
                    if (fields.length != columns) {
                        throw new IllegalArgumentException("Expected " + columns + " tab-separated fields.");
                    }
                    for (int i = 0; i < fields.length; i++) {
                        fields[i] = fields[i].strip();
                    }
                    rows.add(parse.apply(fields));
                } catch (IllegalArgumentException exception) {
                    throw new IllegalArgumentException(path + ", line " + lineNumber + ": "
                            + exception.getMessage(), exception);
                }
            }
        }
        return rows;
    }

    private static void printPlan(List<Vehicle> vehicles,
                                  List<DispatchLoadBalancer.UnassignedOrder> unassigned, int orderCount) {
        BigDecimal totalLoad = BigDecimal.ZERO;
        double totalDistance = 0;
        int vehiclesUsed = 0;

        for (Vehicle vehicle : vehicles) {
            Route route = Route.forVehicle(vehicle);
            if (!route.getStops().isEmpty()) {
                vehiclesUsed++;
            }
            totalLoad = totalLoad.add(vehicle.getCurrentLoad());
            totalDistance += route.getDistanceKm();
            System.out.printf(Locale.ROOT, "%s | %s / %s kg | %.2f km%n", vehicle.getVehicleId(),
                    vehicle.getCurrentLoad().toPlainString(), vehicle.getMaxCapacity().toPlainString(),
                    route.getDistanceKm());
            for (DeliveryOrder order : route.getStops()) {
                System.out.printf("  %s | %s | %s kg | %s | %s%n", order.getOrderId(),
                        order.getPriority(), order.getWeight().toPlainString(), order.getDestination(),
                        order.getCustomerName());
            }
        }

        System.out.println("Unassigned orders:");
        if (unassigned.isEmpty()) {
            System.out.println("  None");
        }
        for (DispatchLoadBalancer.UnassignedOrder result : unassigned) {
            System.out.printf("  %s | %s%n", result.getOrder().getOrderId(), result.getReason());
        }
        System.out.printf(Locale.ROOT,
                "%nAssigned %d of %d orders | %d vehicles used | %s kg | %.2f km%n",
                orderCount - unassigned.size(), orderCount, vehiclesUsed, totalLoad.toPlainString(),
                totalDistance);
    }
}
