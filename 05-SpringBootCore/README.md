# 05 - Spring Boot Core (`@SpringBootApplication`, `SpringApplication.run` & Auto-Configuration)

**Lecture Reference:** [Coder Army - Spring Boot Full Course #9](http://www.youtube.com/watch?v=a06KMY209AA)

This module transitions from **Spring Core** (manual `ApplicationContext`, manual `AppConfig`, manual `@ComponentScan`) to **Spring Boot**. By the end of this module, you will understand that Spring Boot is **not magic** — it is Spring Core plus a smart startup engine (`SpringApplication.run`), dependency version management (`spring-boot-starter-parent`), and conditional **Auto-Configuration**.

---

## Folder Structure

| # | Topic | Package | Entry Point |
| :--- | :--- | :--- | :--- |
| 1 | Spring Boot Core Startup, `@SpringBootConfiguration` & `@Bean` in Main Class | [`in/strikes/core`](./src/main/java/in/strikes/core) | `CoreBootApplication.java` |
| 2 | `@ComponentScan` Default Convention vs `scanBasePackages` Override | [`in/strikes/scan`](./src/main/java/in/strikes/scan) | `ScanBootApplication.java` |
| 3 | Auto-Configuration Internals (`@ConditionalOnClass` & `@ConditionalOnMissingBean`) | [`in/strikes/autoconfig`](./src/main/java/in/strikes/autoconfig) | `AutoConfigBootApplication.java` |

---

## Required Maven Setup (`pom.xml`)

When creating a Spring Boot project (via **Spring Initializr** or manually in Maven), two things make dependency management effortless:

1. **`spring-boot-starter-parent` (`<parent>` tag):** Manages compatible versions for all Spring Boot dependencies automatically, so you do **not** write `<version>` inside `<dependencies>`.
2. **`spring-boot-starter`:** Core bundle (group of transitive dependencies like `spring-context`, `spring-boot-autoconfigure`, and `spring-boot-starter-logging`).

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.0.5</version>
    <relativePath/>
</parent>

<dependencies>
    <!-- Core Spring Boot Starter (No Tomcat / Web server included!) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter</artifactId>
    </dependency>

    <!-- Uncomment below & reload Maven to watch Tomcat auto-start on port 8080 with ZERO code changes! -->
    <!--
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    -->
</dependencies>
```

### POM Inheritance Chain in Spring Boot
```text
Your pom.xml
     │
     ▼
spring-boot-starter-parent
     │
     ▼
spring-boot-dependencies  (Holds exact compatible versions for 100+ libraries)
     │
     ▼
Maven Super POM
```

---

## 1. Spring Core vs Spring Boot (Clearing the Biggest Myth)

> **Myth Buster:** Spring Boot does **NOT** mean "Web Application". Spring Boot is independent of Spring MVC. You can build pure console/terminal apps with Spring Boot (using only `spring-boot-starter`), OR web apps (by adding `spring-boot-starter-web`).

Behind the scenes, Spring Boot runs the **exact same Spring Core engine** (IoC Container, `BeanDefinition`, DI, `@Primary`, `@Qualifier`, and the 10-step Bean Lifecycle). It simply removes repetitive boilerplate setup:

| Setup Step | Plain Spring Core (`01`–`04`) | Spring Boot (`05`) |
| :--- | :--- | :--- |
| **IoC Container Creation** | Manually write `new AnnotationConfigApplicationContext(AppConfig.class)` | Automatic via `SpringApplication.run(MyApp.class, args)` |
| **Configuration Class** | Manually create `AppConfig.java` with `@Configuration` | Built into main class via `@SpringBootConfiguration` |
| **Component Scanning** | Manually add `@ComponentScan("in.strikes")` | Automatic from main class package via `@ComponentScan` |
| **Version Management** | Manually pick compatible versions for every JAR | Handled by `spring-boot-starter-parent` |
| **Infrastructure Beans** | Manually write `@Bean` methods for Tomcat, JSON, DataSource, etc. | Automatic via `@EnableAutoConfiguration` |

---

## 2. How `SpringApplication.run()` Works

```java
ConfigurableApplicationContext context = SpringApplication.run(CoreBootApplication.class, args);
```

1. **Passes Class Metadata:** Just like Spring Core, passing `CoreBootApplication.class` lets Spring inspect annotations via the **Java Reflection API**.
2. **Boots the IoC Container:** Automatically creates and starts the right `ApplicationContext` type (standard non-web context for `spring-boot-starter`; web context with Tomcat if `spring-boot-starter-web` is present).
3. **Returns `ConfigurableApplicationContext`:** Because `ConfigurableApplicationContext` extends `ApplicationContext`, you *can* capture the return value and call `context.getBean(...)` in learning demos.
    * **Best Practice Note:** In real Spring Boot apps, we avoid fetching beans manually via `context.getBean(...)` in `main()`. In web apps, HTTP endpoints trigger your services; in console apps, Spring Boot provides dedicated hooks (like runners) to kick off logic cleanly.

---

## 3. Deep Dive: `@SpringBootApplication` (3-in-1 Meta-Annotation)

`@SpringBootApplication` is a parent/composite annotation placed on your main class. Internally, it combines **3 key annotations** (writing these 3 annotations separately does the exact same job):

```text
                @SpringBootApplication
                          │
       ┌──────────────────┼──────────────────┐
       ▼                  ▼                  ▼
@SpringBootConfiguration  @ComponentScan  @EnableAutoConfiguration
```

---

### A. `@SpringBootConfiguration`
* A specialized version of Spring Core's `@Configuration` (which is itself meta-annotated with `@Component`).
* Marks your main class as the **primary configuration class** of the application.
* **Key Benefit:** You do **not** need a separate `AppConfig.java`. You can declare `@Bean` methods (for plain classes or 3rd-party JAR classes) directly inside your main class:

```java
@SpringBootApplication
public class CoreBootApplication {

    @Bean
    public UserService getUserServiceBean() {
        return new UserService();
    }

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(CoreBootApplication.class, args);
        OrderService orderService = context.getBean(OrderService.class);
        orderService.placeOrder();

        UserService userService = context.getBean(UserService.class);
        userService.showUser();
    }
}
```
*(You are still free to create additional `@Configuration` classes whenever your project grows.)*

---

### B. `@ComponentScan` (Opinionated Convention)
* Spring Boot is an **opinionated framework** (Convention over Configuration).
* By default, `@ComponentScan` inside `@SpringBootApplication` scans **the package where your main class lives and all of its sub-packages**.
* **Common Trap:** If you put a `@Component` class inside a **sibling or outside package**, Spring Boot will **ignore it** and throw `NoSuchBeanDefinitionException` when you try to inject or fetch it.
* **How to Override the Default Package:** Use `scanBasePackages` when you need to scan outside packages:

```java
@SpringBootApplication(scanBasePackages = {"in.strikes.scan.app", "in.strikes.scan.external"})
public class ScanBootApplication {
    // Now scans both its own package AND the sibling 'external' package!
}
```

---

### C. `@EnableAutoConfiguration`
> **One-Line Meaning:** *"Look at my project's classpath/dependencies and automatically create any infrastructure beans that my app needs."*

#### 3 Ways Beans Enter the IoC Container in Spring Boot
| # | Mechanism | Who Writes It? | Best Use Case |
| :--- | :--- | :--- | :--- |
| 1 | **`@Component`** | Developer | Your own application classes (`OrderService`, `PaymentService`) |
| 2 | **`@Bean`** (in `@Configuration`) | Developer | Custom setup or 3rd-party classes you manually configure |
| 3 | **`@AutoConfiguration`** | Spring Boot / Starter Libraries | Automatic infrastructure beans (Tomcat, Jackson, Spring MVC, DataSource) |

---

## 4. How Auto-Configuration Works Internally

External JARs contain compiled, read-only `.class` files — Spring does **not** automatically turn every class in external JARs into a bean.

Instead, Spring Boot ships with pre-written **`@AutoConfiguration`** classes (inside `spring-boot-autoconfigure`) for standard libraries like Web/Tomcat, Jackson, and JDBC. Third-party libraries (such as a custom Payment Gateway JAR) can also bundle their own `@AutoConfiguration` classes.

When `@EnableAutoConfiguration` is active, Spring Boot evaluates **Conditional Annotations** on those auto-configuration classes before creating any bean:

```text
@EnableAutoConfiguration activates
              │
              ▼
Checks @AutoConfiguration classes
              │
              ├──► @ConditionalOnClass(Tomcat.class)
              │       ├── Present on classpath?  ──► YES -> Continue
              │       └── Missing from pom.xml?  ──► NO  -> Skip entire config!
              │
              ▼
         @ConditionalOnMissingBean(MyBean.class)
              ├── Developer already created a @Bean? ──► YES -> Back off (use developer's bean!)
              └── No custom bean exists?             ──► NO  -> Create Spring Boot's default bean!
```

### The 2 Most Important Conditional Annotations

1. **`@ConditionalOnClass(SomeClass.class)`**
    * Tells Spring Boot: *"Only activate this auto-configuration if `SomeClass.class` exists in the project's classpath (dependencies)."*
2. **`@ConditionalOnMissingBean(SomeBean.class)`**
    * Tells Spring Boot: *"Only create this default bean if the developer has **not** already defined their own bean of this type."*
    * This prevents duplicate-bean crashes and guarantees that **your custom `@Bean` always wins** over Spring Boot's default.

### Hands-On Example (`in.strikes.autoconfig`)
```java
@Configuration
@ConditionalOnClass(GreetingService.class) // Activates only when GreetingService is on classpath
public class SimulatedAutoConfig {

    @Bean
    @ConditionalOnMissingBean(GreetingService.class) // Backs off if developer defines a custom @Bean
    public GreetingService defaultGreetingService() {
        return new GreetingService("Auto-Configured Default Bean");
    }
}
```

---

## 5. Why Tomcat Does NOT Start Without `spring-boot-starter-web`

* **With only `spring-boot-starter`:**
    * Tomcat's `.class` files are **not** on the classpath.
    * Spring Boot's web/Tomcat `@AutoConfiguration` fails the `@ConditionalOnClass` check and is skipped.
    * The app boots the IoC Container, runs your code, and **exits cleanly** (no server stays running).
* **After adding `spring-boot-starter-web` to `pom.xml`:**
    * Maven pulls in embedded **Tomcat**, **Jackson**, and **Spring MVC**.
    * On the next run (with **zero Java code changes**), `@ConditionalOnClass` matches, auto-configuration creates the embedded server beans, and logs show:
      `Tomcat started on port 8080 (http)`

---

## Quick Interview Questions (Must Remember)

1. **What does `@SpringBootApplication` do internally?**
   It combines `@SpringBootConfiguration`, `@EnableAutoConfiguration`, and `@ComponentScan` into one annotation.
2. **Why do we use `spring-boot-starter-parent` in `pom.xml`?**
   It inherits from `spring-boot-dependencies` and provides tested, compatible versions for Spring Boot starters and libraries so you avoid version mismatch bugs and don't need `<version>` tags on starter dependencies.
3. **How does Spring Boot Auto-Configuration avoid clashing with your own `@Bean`?**
   Spring Boot marks its default auto-configured beans with **`@ConditionalOnMissingBean`**, so if you define your own `@Bean` of that type, Spring Boot automatically backs off and uses yours.
4. **Why doesn't Tomcat start in a basic `spring-boot-starter` app?**
   Because Tomcat classes are not on the classpath, so Tomcat's `@AutoConfiguration` fails its **`@ConditionalOnClass`** condition and never runs until you add `spring-boot-starter-web`.
5. **What happens if a `@Component` class is placed outside the `@SpringBootApplication` class's package?**
   It will **not** be scanned by default. Fix it either by moving the class inside the main package/sub-package, or by overriding `@SpringBootApplication(scanBasePackages = "...")`.
