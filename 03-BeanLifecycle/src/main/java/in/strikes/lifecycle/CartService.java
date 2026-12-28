package in.strikes.lifecycle;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

// Uncomment imports below when testing @Lazy, @Scope("prototype"), or Approach 1 interfaces:
// import org.springframework.beans.factory.DisposableBean;
// import org.springframework.beans.factory.InitializingBean;
// import org.springframework.context.annotation.Lazy;
// import org.springframework.context.annotation.Scope;

@Component
// @Lazy                // Test 1: BeanDefinition created at startup; Constructor -> @PostConstruct run on first getBean(); @PreDestroy STILL runs on close()
// @Scope("prototype")  // Test 2: Always lazy; Constructor -> @PostConstruct run on every getBean(); @PreDestroy NEVER runs (GC cleans it up to avoid memory leaks)
public class CartService implements BeanNameAware, ApplicationContextAware {
    // For Approach 1 (Old Interface Way), also implement: InitializingBean, DisposableBean

    private final Map<Integer, String> cartItems;

    // STEP 4: Instantiation (Keep constructors lightweight!)
    public CartService() {
        this.cartItems = new HashMap<>();
        System.out.println("1. [Instantiation] CartService Constructor Called");
    }

    // STEP 6: Aware Interfaces
    @Override
    public void setBeanName(String name) {
        System.out.println("2. [Aware] Bean Name: " + name);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        System.out.println("3. [Aware] Container: " + applicationContext.getClass().getSimpleName());
    }

    // STEP 7: Initialization Callback (Modern & Recommended - Approach 3)
    // Runs AFTER DI & Aware callbacks -> safe to use injected dependencies or load heavy resources/cache
    @PostConstruct
    public void init() {
        cartItems.put(1, "Laptop");
        cartItems.put(2, "Smartphone");
        System.out.println("4. [Init Callback - @PostConstruct] Initial cart items loaded -> Bean is Ready!");
    }

    // STEP 8: Bean Is Ready to Use (Normal Business Methods)
    public String getItem(int key) {
        return cartItems.get(key);
    }

    public void addToCart(int key, String item) {
        cartItems.put(key, item);
        System.out.println("5. [Usage] Added to cart: " + item);
    }

    // STEP 9: Destruction Callback (Modern & Recommended - Approach 3)
    // Runs on context.close() for singleton beans -> clear maps/cache or close open resources
    @PreDestroy
    public void cleanup() {
        cartItems.clear();
        System.out.println("6. [Destroy Callback - @PreDestroy] Cart cleared -> Bean is getting destroyed!");
    }

    // --- APPROACH 1 (Old Interface Way: InitializingBean & DisposableBean) ---
//    @Override
//    public void afterPropertiesSet() {
//        cartItems.put(1, "Laptop");
//        System.out.println("[Init - InitializingBean] Bean is Ready!");
//    }
//
//    @Override
//    public void destroy() {
//        cartItems.clear();
//        System.out.println("[Destroy - DisposableBean] Bean is getting destroyed!");
//    }

    // --- APPROACH 2 (Custom initMethod & destroyMethod via @Bean in LifecycleConfig) ---
//    public void start() {
//        cartItems.put(1, "Laptop");
//        System.out.println("[Init - initMethod] Bean is Ready!");
//    }
//
//    public void stop() {
//        cartItems.clear();
//        System.out.println("[Destroy - destroyMethod] Bean is getting destroyed!");
//    }
}
