package in.strikes.basic;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class BasicMain {
    public static void main(String[] args) {
        // Passes BasicConfig.class metadata (not new BasicConfig()) so Spring reads annotations via Reflection API
        ApplicationContext context = new AnnotationConfigApplicationContext(BasicConfig.class);

        OrderService orderService = context.getBean(OrderService.class);
        orderService.placeOrder();

        // Proof that @Configuration class is itself stored as a bean inside the IoC Container
        BasicConfig config = context.getBean(BasicConfig.class);
        config.demo();
    }
}
