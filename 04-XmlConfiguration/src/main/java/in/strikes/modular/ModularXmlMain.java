package in.strikes.modular;

import in.strikes.di.payment.PaymentService;
import in.strikes.lifecycle.UserService;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class ModularXmlMain {
    public static void main(String[] args) {
        // Loads ONLY the master XML file -> automatically imports payment-beans.xml & user-beans.xml
        ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("app-config.xml");

        PaymentService payment = context.getBean("upiPaymentService", PaymentService.class);
        payment.pay();

        UserService user = context.getBean("userService", UserService.class);
        user.useService();

        context.close();
    }
}
