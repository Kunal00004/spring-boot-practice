package in.strikes.lifecycle;

import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class LifecycleMain {
    public static void main(String[] args) {
        // Using ConfigurableApplicationContext (child of ApplicationContext) because
        // base ApplicationContext does NOT have the .close() method.
        ConfigurableApplicationContext context = new AnnotationConfigApplicationContext(LifecycleConfig.class);

        System.out.println("--- Container Started ---");

        CartService cart = context.getBean(CartService.class);
        System.out.println("5. [Usage] Item #1 from cart: " + cart.getItem(1));
        cart.addToCart(3, "Headphones");

        // Triggers @PreDestroy for singleton beans (skipped for prototype beans!)
        context.close();
        System.out.println("--- Container Closed ---");
    }
}
