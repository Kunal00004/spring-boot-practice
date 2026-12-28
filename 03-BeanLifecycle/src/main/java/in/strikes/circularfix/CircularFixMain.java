package in.strikes.circularfix;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class CircularFixMain {
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(CircularFixConfig.class);

        A a = context.getBean(A.class);
        B b = context.getBean(B.class);

        System.out.println("A has B? " + a.hasB()); // true
        System.out.println("B has A? " + b.hasA()); // true
    }
}
