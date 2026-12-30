package in.strikes.lifecycle;

import org.springframework.context.support.ClassPathXmlApplicationContext;

public class LifecycleXmlMain {
    public static void main(String[] args) {
        // Using ClassPathXmlApplicationContext (or ConfigurableApplicationContext) instead of base
        // ApplicationContext because base ApplicationContext does NOT have the .close() method.
        ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("lifecycle-beans.xml");

        System.out.println("--- Container Booted (Only singletonUserService was created above!) ---");

        UserService singletonUser = context.getBean("singletonUserService", UserService.class);
        singletonUser.useService();

        System.out.println("--- Fetching prototype beans now (created lazily) ---");
        UserService proto1 = context.getBean("prototypeUserService", UserService.class);
        UserService proto2 = context.getBean("prototypeUserService", UserService.class);
        System.out.println("Are proto1 and proto2 the same object? " + (proto1 == proto2)); // false

        System.out.println("--- Closing Container (Notice cleanup runs ONLY ONCE, for singleton!) ---");
        context.close();
    }
}
