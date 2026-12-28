package in.strikes.circularfix;

import org.springframework.stereotype.Component;

@Component
public class B {

    private A a;

    // No constructor injection and no @Autowired here -> prevents startup deadlock
    public B() {
        System.out.println("1. B Created (a is null for now)");
    }

    // Plain setter called from A's @PostConstruct method
    public void setA(A a) {
        this.a = a;
    }

    public boolean hasA() {
        return a != null;
    }
}
