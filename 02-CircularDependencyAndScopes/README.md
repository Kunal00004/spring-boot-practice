# 02 - Circular Dependency, Bean Scopes, and Eager vs Lazy Beans

**Lecture Reference:** [Coder Army - Spring Boot Full Course #6](https://youtu.be/ass8cR52Cf8)

This module covers three core Spring IoC Container concepts: how Spring handles **Circular Dependencies**, how **Bean Scopes** control object creation, and how **Eager vs Lazy Initialization** works internally using proxies.

---

## Folder Structure

| # | Topic | Package | Entry Point |
| :--- | :--- | :--- | :--- |
| 1 | Circular Dependency (Plain Java & Spring) | [`in/strikes/circular`](./src/main/java/in/strikes/circular) | `CircularMain.java` |
| 2 | Bean Scopes (`singleton` & `prototype`) | [`in/strikes/scope`](./src/main/java/in/strikes/scope) | `ScopeMain.java` |
| 3 | Eager vs Lazy Initialization & `@Lazy` Proxy | [`in/strikes/lazy`](./src/main/java/in/strikes/lazy) | `LazyMain.java` |

---

## Bonus Concept: `@Configuration` Is Also a Bean

Inside a `@Configuration` class, we write non-static `@Bean` methods without ever calling `new AppConfig()`. Spring can still call them because **`@Configuration` is meta-annotated with `@Component`**.

So, the Spring IoC Container creates a bean of the configuration class itself first, and then invokes its `@Bean` methods on that object.

---

## 1. Circular Dependency

### Normal (Linear) vs Circular Dependency
* **Linear Dependency:** `OrderService` -> `PaymentService` -> `PaymentGateway`. Spring easily creates `PaymentGateway` first, then `PaymentService`, and finally `OrderService`.
* **Circular Dependency:** `OrderService` needs `PaymentService`, and `PaymentService` also needs `OrderService` (`A <-> B`). Spring cannot find a starting point.

### A. Why It Fails in Plain Java (`circular/simple/A.java` & `B.java`)
Circular dependency is a **bad code design problem**, not a Spring bug. If `A`'s constructor calls `new B()` and `B`'s constructor calls `new A()`, it creates an infinite loop and crashes with **`StackOverflowError`**.

### B. Constructor Injection in Spring (Fails Immediately)
When both beans request each other in their constructors:

```java
@Component
public class OrderService {
    private final PaymentService paymentService;

    public OrderService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
}

@Component
public class PaymentService {
    private final OrderService orderService;

    public PaymentService(OrderService orderService) {
        this.orderService = orderService;
    }
}
```

**Result at Startup:**
Spring throws **`BeanCurrentlyInCreationException`**:
> `Requested bean is currently in creation: Is there an unresolvable circular reference?`

### C. Field / Setter Injection in Spring Core (Early Reference)
With Field (`@Autowired` on field) or Setter injection, **object creation** and **dependency injection** happen in separate steps:
1. Spring creates an empty/partial `OrderService` using its default constructor and stores its **early reference**.
2. Spring creates an empty `PaymentService` and injects `OrderService`'s early reference into it.
3. Once `PaymentService` is ready, Spring injects it back into `OrderService`.

> **Spring Boot 2.6+ Note:** Even Field/Setter circular dependencies are **blocked by default** in Spring Boot (`spring.main.allow-circular-references=false`). You should not enable it in production.

### D. Best Production Fix: Refactoring (Follow SRP)
Circular dependency usually means the **Single Responsibility Principle (SRP)** is broken. Instead of hiding it with workarounds, separate the responsibilities so dependencies flow in **one direction** (`OrderService -> PaymentService`).

---

## 2. Spring Bean Scopes

Bean Scope defines **how many objects** the IoC Container creates for a bean and **how long they live**.

### A. `singleton` Scope (Default)
* Creates **1 shared object per Bean Definition** in the IoC Container.
* Whether you call `context.getBean(OrderService.class)` multiple times or inject it into `A` and `B`, everyone receives the **same object reference** (`order1 == order2` is `true`).

```java
@Component
@Scope("singleton") // Optional, this is the default
public class OrderService {
    public OrderService() {
        System.out.println("OrderService Created");
    }
}
```

### B. `prototype` Scope
* Creates a **brand-new object** every time the bean is requested via `context.getBean()` or injected via DI (`order1 == order2` is `false`).
* Spring creates and wires prototype beans, then hands them over — it does **not** manage their destruction lifecycle.

```java
@Component
@Scope("prototype")
public class OrderService {
    public OrderService() {
        System.out.println("OrderService Created");
    }
}
```

### C. Spring `singleton` Scope vs Java Singleton Design Pattern
| Feature | Java Singleton Pattern | Spring `singleton` Scope |
| :--- | :--- | :--- |
| **Limit** | Strictly 1 object per **Class** in the JVM | 1 object per **Bean Definition** in the IoC Container |
| **Multiple Instances** | Not allowed (`private` constructor) | Allowed if you define 2 `@Bean` methods for the same class (or call `new` manually) |

### D. When to Use Which Scope?
* **`singleton` -> Stateless classes:** Classes with only methods/logic and no user-specific mutable data (e.g., `OrderService`, `PaymentService`, `UserRepository`).
* **`prototype` -> Stateful classes:** Classes where each instance holds different data (e.g., `User(name, age)`, `ShoppingCart`).

### E. Web Scopes (Used in Spring Web / MVC)
* **`request`:** 1 new bean per HTTP request.
* **`session`:** 1 new bean per user HTTP session.
* **`application`:** 1 shared bean per web application (`ServletContext`).

---

## 3. Eager vs Lazy Initialization

Initialization decides **when** a bean object is created.

* **Eager Initialization (Default for `singleton`):** Beans are created immediately when `ApplicationContext` starts.
* **Lazy Initialization (`@Lazy`):** Beans are created only when they are actually needed/called for the first time.

### Scope vs Initialization Rules
* **`singleton`:** Eager by default -> can be made Lazy using `@Lazy`.
* **`prototype`:** Always **Lazy** -> can **never** be Eager (pre-creating a bean at startup makes no sense when every request requires a new object anyway).

### Why Is Eager the Default? (Fail-Fast Principle)
Creating and wiring all singleton beans at startup catches missing beans, duplicate beans, or wiring bugs **immediately on boot**, instead of crashing unexpectedly in production when a live user hits that feature.

### `@Lazy` on Class vs Injection Point (Proxy Pattern)
If an Eager `OrderService` injects `PaymentService` via constructor:

```java
@Component
@Lazy
public class PaymentService {
    public PaymentService() {
        System.out.println("PaymentService Created");
    }
    public void payment() {
        System.out.println("Payment Done");
    }
}

@Component
public class OrderService {
    private final PaymentService paymentService;

    // @Lazy here tells Spring to inject a Proxy at startup
    public OrderService(@Lazy PaymentService paymentService) {
        this.paymentService = paymentService;
        System.out.println("OrderService Created");
    }

    public void orderPlace() {
        paymentService.payment(); // Real PaymentService is created here
        System.out.println("Order Placed");
    }
}
```

### Quick Reference Table (4 Combinations)

| `PaymentService` Class `@Lazy` | `OrderService` Constructor `@Lazy` | When Is `PaymentService` Created? | What Gets Injected? |
| :---: | :---: | :--- | :--- |
| No | No | At startup (before `OrderService`) | Real `PaymentService` |
| **Yes** | No | At startup (Eager `OrderService` forces it) | Real `PaymentService` |
| No | **Yes** | At startup (after `OrderService`) | **Proxy** (breaks circular dependency) |
| **Yes** | **Yes** | **On first method call (True Lazy)** | **Proxy** (saves startup work + breaks cycle) |

### Global Lazy Initialization (Spring Boot)
```properties
# application.properties (default is false)
spring.main.lazy-initialization=true
```
To keep a specific critical bean Eager when global lazy mode is enabled, annotate it with **`@Lazy(false)`**.

---

## 4. Breaking Constructor Circular Dependency with `@Lazy`

Adding `@Lazy` on one constructor parameter (`public OrderService(@Lazy PaymentService paymentService)`) breaks the startup deadlock:
1. At startup, Spring creates `OrderService` by injecting a **Proxy** of `PaymentService`.
2. When `orderService.orderPlace()` calls `paymentService.payment()`, Spring instantiates the real `PaymentService`.
3. `PaymentService` needs `OrderService` in its constructor — which is **already ready** in the container, so wiring succeeds without `BeanCurrentlyInCreationException`.

*(Interview Note: Always mention that `@Lazy` is only a workaround; refactoring code using SRP is the real solution.)*
