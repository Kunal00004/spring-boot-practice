package in.strikes.circularfix;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class A {

    private final B b;

    // Constructor needs B -> Spring creates B first (works because B does NOT require A in constructor)
    public A(B b) {
        this.b = b;
        System.out.println("2. A Created (with B injected)");
    }

    // Runs after both A and B exist -> manually links A into B to break circular dependency.
    // INTERVIEW NOTE: This works even in Spring Boot, but it is a workaround/hack.
    // Always refactor design using SRP in real production code.
    @PostConstruct
    public void linkB() {
        b.setA(this);
        System.out.println("3. [@PostConstruct] A passed its own reference (this) to B");
    }

    public boolean hasB() {
        return b != null;
    }
}
