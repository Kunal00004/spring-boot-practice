package in.strikes.lazy;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class LazyMain {
    public static void main(String[] args) {
        ApplicationContext context=new AnnotationConfigApplicationContext(LazyConfig.class);
        //we use @Lazy then it will create bean when we call it
        OrderService order1=context.getBean(OrderService.class);
//        PaymentService payment1=context.getBean(PaymentService.class);

        System.out.println("Payment Service bean is not created yet");
        //use of proxy object of payment service and it will create bean when we call it
        order1.OrderPlace();
    }
}
