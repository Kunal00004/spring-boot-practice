package in.strikes.basic;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class BasicXmlMain {
    public static void main(String[] args) {
        // Looks for basic-beans.xml inside src/main/resources/ (Maven classpath)
        // TRAP: Wrong filename (e.g., "basic-bean.xml") throws FileNotFoundException / BeanDefinitionStoreException
        ApplicationContext context = new ClassPathXmlApplicationContext("basic-beans.xml");

        // WAY 1: Get Bean by ID -> returns Object, requires manual type casting
        // Wrong ID throws NoSuchBeanDefinitionException
        OrderService byId = (OrderService) context.getBean("orderService");
        byId.placeOrder();

        // WAY 2: Get Bean by Type -> fails with NoUniqueBeanDefinitionException when 2 beans share the same class!
        // OrderService byType = context.getBean(OrderService.class);

        // WAY 3 (BEST PRACTICE): Get Bean by ID + Type -> type-safe (no casting) AND avoids ambiguity
        OrderService byIdAndType = context.getBean("orderService", OrderService.class);
        byIdAndType.placeOrder();

        // Fetching via alias defined in the 'name' attribute returns the EXACT same singleton object
        OrderService byAlias = context.getBean("orderServiceAlias", OrderService.class);
        System.out.println("Same bean via id and alias? " + (byIdAndType == byAlias)); // true

        // Fetching the second bean definition returns a DIFFERENT singleton instance
        OrderService secondBean = context.getBean("orderService2", OrderService.class);
        System.out.println("Same bean across two <bean> tags? " + (byIdAndType == secondBean)); // false
    }
}
