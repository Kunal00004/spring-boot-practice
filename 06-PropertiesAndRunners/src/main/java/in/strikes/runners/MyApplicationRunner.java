package in.strikes.runners;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/*
 * ApplicationRunner (Functional Interface):
 *   - Must be a Spring Bean (@Component) so Spring Boot discovers it.
 *   - Automatically executes run(ApplicationArguments args) right AFTER the IoC Container finishes booting.
 *   - Advantage over CommandLineRunner: receives a parsed ApplicationArguments object with helper methods
 *     like getOptionNames(), containsOption("mode"), and getNonOptionArgs().
 */
@Component
public class MyApplicationRunner implements ApplicationRunner {

    private final RunnerPaymentGateway paymentGateway;

    // Normal Constructor DI works seamlessly inside Runner beans!
    public MyApplicationRunner(RunnerPaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("\n=== [1. ApplicationRunner] Executed automatically after startup! ===");
        System.out.println("Parsed Option Names (--key=val): " + args.getOptionNames());
        System.out.println("Non-Option Args                : " + args.getNonOptionArgs());
        paymentGateway.printSummary();
    }
}
