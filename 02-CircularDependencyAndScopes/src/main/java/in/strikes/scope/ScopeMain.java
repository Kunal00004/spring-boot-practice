package in.strikes.scope;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Queue;

public class ScopeMain {
    public static void main(String[] args) {
        ApplicationContext context=new AnnotationConfigApplicationContext(ScopeConfig.class);

        // SINGLETON

//        OrderService order1=context.getBean(OrderService.class);
//        OrderService order2=context.getBean(OrderService.class);
//        A a=context.getBean(A.class);
//        B b=context.getBean(B.class);
//        System.out.println(order1==order2); //true because scope is by default singleton otherwise false if prototype
//        System.out.println(a.orderService==b.orderService); //true if singleton and false if prototype
//        OrderService order3=context.getBean("o1",OrderService.class);
//        OrderService order4=context.getBean("02",OrderService.class);
//        System.out.println(order3==order4); // false because singleton work on per bean definition

        // PROTOTYPE

        OrderService order5=context.getBean(OrderService.class);
        OrderService order6=context.getBean(OrderService.class);

        System.out.println(order5==order6);  //false if prototype

    }
}
