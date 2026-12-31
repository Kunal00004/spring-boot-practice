package in.strikes.value;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/*
 * Demonstrates @Value to inject externalized properties from application.properties.
 * NOTE: Works on Constructor parameters (recommended), Fields, or Setters — just like @Autowired!
 *
 * COMMON TRAPS:
 *   1. Always use CURLY BRACES ${...}, NOT parentheses $(...).
 *      Writing "$(payment.gateway.retry-count)" treats it as a literal String -> crashes with TypeMismatchException / NumberFormatException!
 *   2. Missing key with NO default -> crashes startup with BeanCreationException (could not resolve placeholder).
 *   3. Use colon ':' inside ${key:default} to supply a safe fallback value.
 */
@Component
public class PaymentGateway {

    private final String type;
    private final int retryCount;
    private final String currency;

    // Constructor Injection with @Value (preferred over field injection for immutability)
    public PaymentGateway(
            @Value("${payment.gateway.type:Razorpay}") String type,      // Key exists -> picks "Paytm" (ignores default "Razorpay")
            @Value("${payment.gateway.retry-count:3}") int retryCount,   // Key exists -> picks 5 (ignores default 3)
            @Value("${payment.gateway.currency:INR}") String currency) { // Key missing -> falls back to default "INR"
        this.type = type;
        this.retryCount = retryCount;
        this.currency = currency;
    }

    /*
     * ALTERNATIVE: Field Injection with @Value (works without constructor, like @Autowired on fields)
     *
     * @Value("${payment.gateway.type:Razorpay}")
     * private String type;
     *
     * @Value("${payment.gateway.retry-count:3}")
     * private int retryCount;
     */

    public void printDetails() {
        System.out.println("[@Value Demo] Type       : " + type);
        System.out.println("[@Value Demo] Retry Count: " + retryCount);
        System.out.println("[@Value Demo] Currency   : " + currency + " (loaded from default fallback!)");
    }
}
