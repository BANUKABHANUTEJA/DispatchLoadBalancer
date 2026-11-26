import java.util.*;
public class Main{
    public static void main(String[] args)
    {
        List<DeliveryOrder> orders = new ArrayList<>();
        orders.add(new DeliveryOrder("O101", "Rahul", 40, "Hyderabad", DeliveryPriority.HIGH));
        orders.add(new DeliveryOrder("O102", "Arjun", 30, "Secunderabad", DeliveryPriority.MEDIUM));
        orders.add(new DeliveryOrder("O103", "Kiran", 50, "Kukatpally", DeliveryPriority.LOW));
        for(DeliveryOrder order:orders)
        {
            System.out.println(order);
        }

    }
}

