package in.strikes.basic;

// Plain POJO: Notice there is NO @Component or any Spring annotation here!
// Spring manages this class purely through basic-beans.xml.
public class OrderService {

    public OrderService() {
        // Default XML beans are singleton & eager -> runs immediately when container starts
        System.out.println("OrderService Created (via XML)");
    }

    public void placeOrder() {
        System.out.println("Order Placed!");
    }
}
