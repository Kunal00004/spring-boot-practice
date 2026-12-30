package in.strikes.di;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class DiXmlMain {
    public static void main(String[] args) {
        ApplicationContext context = new ClassPathXmlApplicationContext("di-beans.xml");

        // 1. Constructor Injection (wired with UpiPaymentService)
        OrderService constructorOrder = context.getBean("orderService", OrderService.class);
        constructorOrder.placeOrder();

        System.out.println("---");

        // 2. Setter Injection (wired with CardPaymentService)
        SetterOrderService setterOrder = context.getBean("setterOrderService", SetterOrderService.class);
        setterOrder.placeOrder();
    }
}
