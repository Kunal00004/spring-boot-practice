# 06 - Spring Boot `application.properties`, `@Value`, `@ConfigurationProperties` & Runner Interfaces

**Lecture Reference:** [Coder Army - Spring Boot Full Course #10](http://www.youtube.com/watch?v=4naCY3vCSfk)

In real-world backend applications, settings like payment gateway provider, retry count, timeouts, database URLs, and feature flags should **never** be hardcoded inside Java classes. This module covers **Externalized Configuration** (`application.properties`, `@Value`, `@ConfigurationProperties`, Relaxed Binding) and how to cleanly execute startup logic in non-web Spring Boot apps using **`ApplicationRunner`** and **`CommandLineRunner`** (without manually calling `context.getBean()` in `main()`).

---

## Folder Structure

| # | Topic | Package | Entry Point |
| :--- | :--- | :--- | :--- |
| 1 | Externalized Config with `@Value` (Constructor/Field Injection & Default Values) | [`in/strikes/value`](./src/main/java/in/strikes/value) | `ValueBootApplication.java` |
| 2 | Grouped Config with `@ConfigurationProperties`, Canonical Prefix & Relaxed Binding | [`in/strikes/configprops`](./src/main/java/in/strikes/configprops) | `ConfigPropsBootApplication.java` |
| 3 | Clean Startup without `context.getBean()`: `ApplicationRunner` & `CommandLineRunner` | [`in/strikes/runners`](./src/main/java/in/strikes/runners) | `RunnerBootApplication.java` |

* **Shared Config File:** `src/main/resources/application.properties` (automatically loaded by Spring Boot from the classpath).

---

## Required Maven Setup (`pom.xml`)

Only `spring-boot-starter-parent` and `spring-boot-starter` are required — all annotations (`@Value`, `@ConfigurationProperties`) and interfaces (`ApplicationRunner`, `CommandLineRunner`) are built into core Spring Boot. Adding `spring-boot-maven-plugin` also lets you run apps from the terminal with `mvn spring-boot:run`.

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.0.5</version>
    <relativePath/>
</parent>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter</artifactId>
    </dependency>
</dependencies>

<build>
    <plugins>
        <!-- Enables running Spring Boot apps directly from terminal using: mvn spring-boot:run -->
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

---

## 1. What Is Externalized Configuration (`application.properties`)?

### Why Hardcoding Values Inside Java Is Bad
Suppose you hardcode `String type = "Paytm";` and `int retryCount = 5;` inside `PaymentGateway.java`.
If your company later switches from **Paytm** to **Razorpay** in production, you have to:
1. Edit the Java source code
2. Recompile the project
3. Merge and redeploy the whole application

**Externalized Configuration** solves this by moving changeable settings **outside your Java code** into external configuration sources.

### `application.properties` Basics
* **Location:** `src/main/resources/application.properties` (automatically placed on the classpath and loaded by Spring Boot on startup).
* **Format:** A **non-Java** text file using simple `key=value` pairs (just like a `Map`).
* **Default Key:** Spring Initializr adds `spring.application.name=demo` by default.
* **Important Distinction:** Do not confuse `application.properties` (a non-Java key-value config file) with `@Configuration` classes (Java files containing `@Bean` methods).

### Common Externalized Configuration Sources in Spring Boot
1. **`application.properties`** (default and most common)
2. **`application.yml` / `.yaml`** (hierarchical alternative offered on Spring Initializr)
3. **Environment Variables** (commonly used in servers/Docker/cloud for secrets & API keys)
4. **Command-Line Arguments** (passed while launching the app, e.g., `--payment.gateway.type=Razorpay`)
5. **Java System Properties** (`-Dkey=value`)

### `application.properties` vs `application.yml`
| Feature | `application.properties` | `application.yml` |
| :--- | :--- | :--- |
| **Syntax** | Flat `key=value` lines (`payment-property.type=Paytm`) | Nested indentation-based hierarchy (`payment-property:` -> `type: Paytm`) |
| **Repetition** | Repeats prefixes on every line | Avoids repeating common prefixes |
| **Beginner Friendliness** | Simple; no indentation errors | Cleaner for huge configs, but strict about spaces/indentation |

---

## 2. Injecting Individual Properties with `@Value`

`@Value` works just like Dependency Injection (`@Autowired`), except instead of injecting another Bean, it injects externalized property values (`String`, `int`, `boolean`, etc.) into your Bean.

### Syntax & Placement
* **Exact Syntax:** `@Value("${property.key}")`
* **Where can you place it?** On **Constructor parameters** (recommended for immutability), **Fields**, or **Setter methods**.

```java
@Component
public class PaymentGateway {

    private final String type;
    private final int retryCount;
    private final String currency;

    public PaymentGateway(
            @Value("${payment.gateway.type:Razorpay}") String type,
            @Value("${payment.gateway.retry-count:3}") int retryCount,
            @Value("${payment.gateway.currency:INR}") String currency) {
        this.type = type;
        this.retryCount = retryCount;
        this.currency = currency;
    }
}
```

### Default Values & Common `@Value` Traps

| Scenario | Behavior |
| :--- | :--- |
| **Syntax Trap: Parentheses `$(key)` instead of Curly Braces `${key}`** | Spring does **not** resolve the placeholder and treats `"$(key)"` as a literal String! For an `int` field, this crashes with **`TypeMismatchException` / `NumberFormatException`**. Always use **`${...}`**. |
| **Missing Key (No Default)** | If `payment.gateway.type` is absent in `application.properties`, Spring crashes at startup with **`BeanCreationException`** (*Could not resolve placeholder*). |
| **Providing a Default Value (`:`)** | `@Value("${payment.gateway.type:Razorpay}")` -> Uses value from `application.properties` if present; falls back to **`Razorpay`** only if the key is missing. |

### Problem with Too Many `@Value` Annotations
When a class needs 5–15 related settings (e.g., `type`, `retryCount`, `enabled`, `timeout`, `apiKey`, `baseUrl`), scattering `@Value` everywhere becomes messy, repetitive, and **error-prone** (easy to typo a key or wire the wrong property to the wrong variable).

---

## 3. Grouping Properties with `@ConfigurationProperties` & Relaxed Binding

`@ConfigurationProperties` binds an entire group of related keys sharing a common **prefix** directly into a strongly typed Java class.

### Step 1: Properties in `application.properties`
```properties
payment-property.type=Paytm
payment-property.retry-count=5
payment-property.enabled=true
payment-property.timeout=3000
```

### Step 2: Dedicated Properties Class (`PaymentProperties.java`)
```java
@Component
@ConfigurationProperties(prefix = "payment-property")
public class PaymentProperties {

    private String type;
    private int retryCount;   // Automatically mapped from 'retry-count' (Relaxed Binding!)
    private boolean enabled;  // Named 'enabled' (not 'isEnabled') so getter is isEnabled()
    private int timeout;

    // Standard Getters & Setters required for setter-based property binding
}
```

### Step 3: Clean Enterprise Design Pattern (`PaymentGateway.java`)
Instead of polluting your business class with `@ConfigurationProperties`, keep configuration reading inside **`PaymentProperties`** and inject it via Constructor DI into **`PaymentGateway`**:

```java
@Component
public class PaymentGateway {
    private final PaymentProperties paymentProperties;

    public PaymentGateway(PaymentProperties paymentProperties) {
        this.paymentProperties = paymentProperties;
    }

    public void printConfig() {
        System.out.println("Type   : " + paymentProperties.getType());
        System.out.println("Retries: " + paymentProperties.getRetryCount());
        System.out.println("Enabled: " + paymentProperties.isEnabled());
        System.out.println("Timeout: " + paymentProperties.getTimeout() + " ms");
    }
}
```

### Key Rules & Traps of `@ConfigurationProperties`
1. **Canonical Form Prefix Rule:** The `prefix` attribute **must** be in lowercase **kebab-case** (e.g., `"payment-property"`). Writing camelCase (`"paymentProperty"`) causes an error: *Prefix must be in canonical form*.
2. **Relaxed Binding:** Even though `application.properties` uses kebab-case (`retry-count`) and your Java field uses camelCase (`retryCount`), Spring Boot automatically matches them (`retry-count` <-> `retryCount`).
3. **Boolean Naming Convention:** Name boolean fields `enabled` (not `isEnabled`) so standard JavaBean getter/setter names (`isEnabled()` / `setEnabled(...)`) match the property key `enabled` cleanly.

### `@Value` vs `@ConfigurationProperties`
| Feature | `@Value` | `@ConfigurationProperties` |
| :--- | :--- | :--- |
| **Best For** | 1–2 isolated, simple values | Grouped related settings (Payment, Database, Email, Security) |
| **Prefix Grouping** | No (repeat full key every time) | Yes (`prefix = "payment-property"`) |
| **Relaxed Binding** | No (exact key name required) | Yes (`retry-count` maps to `retryCount`) |
| **Inline Default Value** | Built-in (`${key:default}`) | Initialize default directly on Java field (`private int timeout = 3000;`) |
| **Maintainability** | Error-prone when many properties exist | Clean, type-safe, enterprise standard |

---

## 4. Runner Interfaces (`ApplicationRunner` & `CommandLineRunner`)

### Why We Should NOT Call `context.getBean()` in `main()`
In plain Spring Core, we manually captured `ApplicationContext` and called `context.getBean(...)`. In Spring Boot, that is considered **bad practice** because Spring Boot manages the container for you:
* In **Web Apps**, HTTP endpoints (e.g., `GET localhost:8080/print`) trigger your methods automatically.
* In **Non-Web / Console Apps** (no controller, browser, or Postman), we use **Runner Interfaces** so Spring Boot automatically executes our entry code right after startup finishes — keeping `main()` to a single clean line:
  ```java
  SpringApplication.run(RunnerBootApplication.class, args);
  ```

### The 2 Runner Functional Interfaces

Both interfaces have a single `run(...)` method and are registered simply by adding **`@Component`** to the implementing class (and injecting any needed services via Constructor DI).

#### 1. `ApplicationRunner`
```java
@Component
public class MyApplicationRunner implements ApplicationRunner {
    private final RunnerPaymentGateway paymentGateway;

    public MyApplicationRunner(RunnerPaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("[ApplicationRunner] Triggered automatically after boot!");
        paymentGateway.printSummary();
    }
}
```

#### 2. `CommandLineRunner`
```java
@Component
public class MyCommandLineRunner implements CommandLineRunner {
    private final RunnerPaymentGateway paymentGateway;

    public MyCommandLineRunner(RunnerPaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    @Override
    public void run(String... args) {
        System.out.println("[CommandLineRunner] Raw varargs count: " + args.length);
        paymentGateway.printSummary();
    }
}
```

### `CommandLineRunner` vs `ApplicationRunner`
| Feature | `CommandLineRunner` | `ApplicationRunner` |
| :--- | :--- | :--- |
| **Method Signature** | `void run(String... args)` | `void run(ApplicationArguments args)` |
| **Argument Type** | Raw Java **varargs** (`String...`, accepts 0, 1, or many strings) | Parsed **`ApplicationArguments`** wrapper object |
| **Useful Methods** | Standard array operations (`args.length`, `args[0]`) | `args.getOptionNames()`, `args.containsOption("mode")`, `args.getNonOptionArgs()` |
| **When Does It Run?** | Automatically right after IoC Container finishes starting | Automatically right after IoC Container finishes starting |

### Running via Terminal (Maven)
Instead of clicking IntelliJ's green Run button, you can run a Spring Boot app directly from the terminal:
```bash
# Single main class project:
mvn spring-boot:run

# Multi-main-class learning module (specify exact class + optional CLI args):
mvn spring-boot:run -Dspring-boot.run.main-class=in.strikes.runners.RunnerBootApplication -Dspring-boot.run.arguments="--mode=prod hello"
```

---

## 5. Complete Spring Boot Startup Flow

```text
1. main() calls SpringApplication.run(RunnerBootApplication.class, args)
            │
            ▼
2. Spring Boot boots the IoC Container (ApplicationContext)
            │
            ▼
3. Loads Externalized Configuration
   (application.properties / .yml, Env Vars, CLI Args, System Props)
            │
            ▼
4. Processes @SpringBootApplication
   (@ComponentScan + @EnableAutoConfiguration) -> Creates BeanDefinitions
            │
            ▼
5. Instantiates Eager Beans & Injects Dependencies
   (@Value, @ConfigurationProperties, Constructor DI, @PostConstruct)
            │
            ▼
6. Logs: "Started RunnerBootApplication in X seconds"
            │
            ▼
7. Automatically executes all ApplicationRunner & CommandLineRunner beans!
```

---

## Quick Interview Questions (Must Remember)

1. **Why should we externalize configuration instead of hardcoding values in Java?**
   Hardcoded values force code changes, recompilation, and redeployment whenever settings change across environments (dev/staging/prod). Externalized config (`application.properties`, env vars, CLI args) lets you change behavior without touching Java code.
2. **What happens if you use `@Value("$(my.key)")` with parentheses instead of `${my.key}`?** Spring fails to recognize it as a placeholder and injects the literal string `"$(my.key)"` (causing `TypeMismatchException` / `NumberFormatException` on numeric fields).
3. **How do you set a fallback default value in `@Value`?**
   Use a colon inside `${...}`: `@Value("${payment.gateway.type:Razorpay}")`. If the key exists in `application.properties`, the file's value wins; otherwise, `Razorpay` is used.
4. **What is Relaxed Binding in `@ConfigurationProperties`?**
   Spring Boot automatically maps kebab-case property names in `application.properties` (like `retry-count`) to camelCase Java fields (`retryCount`). Note that the `prefix` itself must be in canonical lowercase kebab-case (`payment-property`).
5. **What is the difference between `CommandLineRunner` and `ApplicationRunner`?**
   Both run automatically right after the Spring Boot container finishes starting, eliminating manual `context.getBean()` calls in `main()`. `CommandLineRunner` receives raw `String... args` (varargs), while `ApplicationRunner` receives a parsed `ApplicationArguments` object with helper methods like `containsOption()` and `getOptionNames()`.
