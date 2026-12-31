package in.strikes.runners;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/*
 * CommandLineRunner (Functional Interface):
 *   - Also runs automatically right AFTER the IoC Container finishes booting.
 *   - Receives raw CLI arguments via Java Varargs (String... args) -> accepts 0, 1, or many strings.
 *   - Useful for simple startup tasks when you don't need parsed option helpers.
 */
@Component
public class MyCommandLineRunner implements CommandLineRunner {

    private final RunnerPaymentGateway paymentGateway;

    public MyCommandLineRunner(RunnerPaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n=== [2. CommandLineRunner] Executed automatically after startup! ===");
        System.out.println("Raw CLI Varargs: " + Arrays.toString(args));
        paymentGateway.printSummary();
    }
}
