# Dispatch Load Balancer

A Java console application that assigns delivery orders to a fleet based on priority,
vehicle capacity, and distance. It uses the Java standard library and requires JDK 11 or newer.

## Run the sample

Run these commands from the project root in PowerShell.

```powershell
javac --release 11 -d out (Get-ChildItem src -Filter *.java).FullName
java -cp out Main
```

On Bash, use `javac --release 11 -d out src/*.java` to compile. In IntelliJ IDEA,
mark `src` as the Sources Root and run `Main` with the project root as the working directory.

### Sample output

![Sample dispatch console output showing 3 of 5 orders assigned, vehicle loads and distances, and two unassigned orders](docs/sample-output.png)

```text
V101 | 70 / 100 kg | 6.23 km
  O101 | HIGH | 40 kg | Hyderabad | Rahul
  O102 | MEDIUM | 30 kg | Secunderabad | Arjun
V102 | 65 / 75 kg | 9.03 km
  O105 | LOW | 65 kg | Begumpet | Anita
Unassigned orders:
  O104 | EXCEEDS_MAX_VEHICLE_CAPACITY
  O103 | INSUFFICIENT_REMAINING_CAPACITY

Assigned 3 of 5 orders | 2 vehicles used | 135 kg | 15.26 km
```

## Use your own data

```sh
java -cp out Main path/to/orders.tsv path/to/vehicles.tsv
```

Use one record per line with tab-separated fields and UTF-8 encoding. Blank lines
and lines starting with `#` are skipped. See [sample orders](samples/orders.tsv)
and [sample vehicles](samples/vehicles.tsv) for the layout.

| File | Fields in order |
| --- | --- |
| Orders | Order ID, customer name, weight in kg, destination, priority, latitude, longitude |
| Vehicles | Vehicle ID, capacity in kg, start latitude, start longitude |

Weights and capacities must be positive. Latitude must be within −90 to 90 and
longitude within −180 to 180. Priorities are `HIGH`, `MEDIUM`, and `LOW`, case-insensitive.
Vehicle IDs must be unique. For duplicate order IDs, the first order in dispatch
priority takes precedence and later entries are reported as duplicates.

## How dispatch works

1. Sort orders by priority, then by descending weight, then by order ID.
2. For each order, find the nearest vehicle with enough remaining capacity.
   Resolve distance ties by choosing the smallest remaining capacity, then the lowest vehicle ID.
   Measure distance from each vehicle's last assigned stop or its start location.
3. Build a nearest-neighbour route for each vehicle. Use it when it shortens the original
   assignment route. Distances use the Haversine formula and end at the final stop.
4. Print each vehicle's load, route, and distance. Report unassigned orders with the
   reason and print fleet totals.

The planner uses a greedy heuristic to keep routes short. Decimal weights and capacities
use `BigDecimal`, so a load such as 0.1 kg plus 0.2 kg fits exactly within 0.3 kg.
