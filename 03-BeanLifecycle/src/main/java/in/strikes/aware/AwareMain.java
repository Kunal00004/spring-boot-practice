package in.strikes.aware;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class AwareMain {
    public static void main(String[] args) {
        // Aware callbacks run automatically during bean startup (no manual call needed)
        ApplicationContext context = new AnnotationConfigApplicationContext(AwareConfig.class);

        // TRAP: Calling userService.setBeanName("userBean2") manually does NOT rename the bean
        // inside the IoC Container; it only runs the print statement locally.
//        UserService userService = context.getBean(UserService.class);
//        userService.setBeanName("userBean2");
    }
}
