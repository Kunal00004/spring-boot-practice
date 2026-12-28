package in.strikes.circular;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class CircularMain {
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(CircularConfig.class);
        OrderService orderService = context.getBean(OrderService.class);
        orderService.orderPlace();
    }
}