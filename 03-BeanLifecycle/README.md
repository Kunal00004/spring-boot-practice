# 03 - Spring Bean Lifecycle (`@PostConstruct`, `@PreDestroy`, Aware, Scopes & `@Lazy`)

**Lecture Reference:** [Coder Army - Spring Boot Full Course #7](http://www.youtube.com/watch?v=WXg3uyZPqYI)

This module explains the complete journey of a Spring Bean inside the IoC Container — from reading configuration and creating bean metadata, all the way to initialization callbacks, usage, and destruction.

---

## Folder Structure

| # | Topic | Package | Entry Point |
| :--- | :--- | :--- | :--- |
| 1 | Container Startup, `AppConfig` Bean & DI | [`in/strikes/basic`](./src/main/java/in/strikes/basic) | `BasicMain.java` |
| 2 | Aware Interfaces (`BeanNameAware`, `ApplicationContextAware`) | [`in/strikes/aware`](./src/main/java/in/strikes/aware) | `AwareMain.java` |
| 3 | Init/Destroy Callbacks, `@Lazy` & `prototype` Lifecycle | [`in/strikes/lifecycle`](./src/main/java/in/strikes/lifecycle) | `LifecycleMain.java` |
| 4 | Solving Circular Dependency with `@PostConstruct` | [`in/strikes/circularfix`](./src/main/java/in/strikes/circularfix) | `CircularFixMain.java` |

---

## Required Maven Dependencies (`pom.xml`)

In plain Spring Core (`spring-context`), `@PostConstruct` and `@PreDestroy` are **not** included by default. You must add `jakarta.annotation-api` separately. *(In Spring Boot, this dependency comes preloaded automatically.)*

```xml
<dependencies>
    <!-- Spring Core IoC Container -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>7.0.7</version>
    </dependency>

    <!-- Needed for @PostConstruct and @PreDestroy in plain Spring Core -->
    <dependency>
        <groupId>jakarta.annotation</groupId>
        <artifactId>jakarta.annotation-api</artifactId>
        <version>3.0.0</version>
    </dependency>
</dependencies>
```

---

## 1. Normal Java Objects vs Spring Beans

* **Plain Java:** You manually create objects with `new`, manage their dependencies, and stop referencing them when done. Java's **Garbage Collector (GC)** automatically scans for unreferenced objects and cleans them from memory.
* **Spring Framework:** The **IoC Container** takes full responsibility for **creating**, **managing** (autowiring dependencies), and **destroying** (removing from the container) your beans.

---

## 2. Complete Lifecycle of a Singleton (Eager) Bean

By default, every Spring bean has **`singleton` scope** and **Eager initialization**. Here are all 10 steps in exact execution order:

```text
1. IoC Container Starts
        │
2. Read Configuration (@Configuration & @ComponentScan)
        │
3. Read / Create BeanDefinition (Metadata for ALL beans first)
        │
4. Instantiate Bean (Call Constructor)
        │
5. Inject Dependencies (Populate Properties / Autowiring)
        │
6. Call Aware Interfaces (BeanNameAware, ApplicationContextAware)
        │
7. Initialization Callbacks (@PostConstruct / InitializingBean / initMethod)
        │
8. Bean Is Ready to Use (Your Business Methods Run)
        │
9. Destruction Callbacks (@PreDestroy / DisposableBean / destroyMethod)
        │
10. Bean Is Destroyed (Removed from IoC Container)
```

---

### Step 1: IoC Container Starts
When you create an `ApplicationContext`, the IoC Container boots up:
```java
ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
```
Notice we pass `AppConfig.class` (not `new AppConfig()`). This passes the class **metadata**, which Spring inspects using the **Java Reflection API** (to read annotations, constructors, fields, and methods).

---

### Step 2: Read Configuration & Component Scan
Spring reads `@Configuration` and `@ComponentScan` on `AppConfig`:
* If no package name is given inside `@ComponentScan`, Spring scans the **same package** where `AppConfig` is located.
* **Important Fact:** `@Configuration` is meta-annotated with `@Component`. That means **the IoC Container manages `AppConfig` itself as a bean** so it can invoke non-static `@Bean` methods on it.
* You can prove this by calling `context.getBean(AppConfig.class)` — it returns a real Spring-managed object.

---

### Step 3: Read / Create `BeanDefinition` (Blueprint)
Before creating any actual objects, Spring scans all `@Component` classes (and `@Bean` methods) and builds a **`BeanDefinition`** (metadata blueprint) for every bean.

**What a `BeanDefinition` stores:**
* **Bean Name:** Class name with lowercase first letter by default (e.g., `orderService`). Can be customized using `@Component("orderBean")`.
* **Bean Class:** e.g., `OrderService`
* **Scope:** `singleton` (default) or `prototype`
* **Lazy Flag:** `false` by default for `singleton`
* **Dependencies:** e.g., `paymentService`

**Why does Spring create ALL `BeanDefinition`s before creating ANY object?**
Because by reading all metadata first, the container knows which beans are `prototype` or `@Lazy` (so it skips creating them at startup) and which dependencies each bean needs.

---

### Step 4: Bean Instantiation (Object Creation)
Spring creates objects for all Eager `singleton` beans by calling their constructors.
* **Spring is Dependency-Aware (Not Random):** If Spring starts creating `OrderService` and sees that its constructor needs `PaymentService`, it pauses `OrderService`, creates `PaymentService` first, and then finishes creating `OrderService`.

---

### Step 5: Dependency Injection (Autowiring)
Spring injects all required dependencies into the bean.
* **With Constructor Injection:** Step 4 (Instantiation) and Step 5 (Dependency Injection) happen **together** in one step because the constructor cannot finish without its required dependency.
* **With Field or Setter Injection:** Step 4 and Step 5 happen **separately** — Spring creates the empty object first using the default constructor, and *then* injects dependencies (using Reflection for private fields).

---

### Step 6: Aware Interfaces (Container Callbacks)
Sometimes a bean needs information about its own container environment (like its registered bean name or which `ApplicationContext` created it). Spring provides special functional interfaces called **Aware Interfaces**.

* Methods inside these interfaces are **Callback Methods** — you do **not** call them; Spring calls them automatically during the lifecycle.
* If your class does not implement any Aware interface, Spring simply skips this step.

| Interface | Method to Override | What Spring Passes |
| :--- | :--- | :--- |
| **`BeanNameAware`** | `setBeanName(String name)` | The bean's registered name in the IoC Container |
| **`ApplicationContextAware`** | `setApplicationContext(ApplicationContext ctx)` | The `ApplicationContext` container managing this bean |

```java
@Component("userBean")
public class UserService implements BeanNameAware, ApplicationContextAware {

    public UserService() {
        System.out.println("UserService constructor called");
    }

    @Override
    public void setBeanName(String name) {
        System.out.println("Bean Name is: " + name); // Prints: userBean
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        System.out.println("Container is: " + applicationContext.getClass().getSimpleName());
    }
}
```

**Common Questions on Aware Interfaces:**
* **Why is it named `setBeanName` instead of `getBeanName`?** Because Spring calls this method to *set/give* the bean name to your class during startup.
* **Can I rename the bean by calling `userService.setBeanName("newName")` manually?** **No.** That only runs your print statement locally; it does **not** change the bean's actual name inside the IoC Container.
* **When are Aware Interfaces used?** Almost never in normal business logic (99% of the time not needed). They are mostly used in **logging and debugging** (e.g., printing the bean name or container name in log files when an enterprise app has multiple containers).

---

### Step 7: Initialization Callbacks
Runs **after** object creation, dependency injection, and Aware interfaces — and **before** any business method is called.

**Common Use Cases:**
* Filling initial values into a `Map` or clearing/flushing an injected `Map`
* Clearing/invalidating or warming up a cache
* Loading heavy/expensive files or resources

#### 3 Ways to Define Initialization Callbacks

1. **`InitializingBean` Interface (Old Way):**
   Implement `InitializingBean` and override `afterPropertiesSet()`.
   ```java
   @Component
   public class CartService implements InitializingBean {
       @Override
       public void afterPropertiesSet() {
           System.out.println("Bean is ready (InitializingBean)");
       }
   }
   ```

2. **Custom `initMethod` (Used with `@Bean` in `@Configuration`):**
   Specify any custom method name in `@Bean`:
   ```java
   @Bean(initMethod = "start")
   public CartService getCartBean() {
       return new CartService();
   }
   ```
   ```java
   public void start() {
       System.out.println("Bean is ready (initMethod)");
   }
   ```

3. **`@PostConstruct` Annotation (Modern & Recommended):**
   Just add `@PostConstruct` to any method — no interface required. Works with both `@Component` and `@Bean`.
   ```java
   @PostConstruct
   public void init() {
       map.put(1, "Laptop");
       map.put(2, "Smartphone");
       System.out.println("Bean is ready (@PostConstruct)");
   }
   ```

#### Interview Question: Why Use `@PostConstruct` Instead of the Constructor?
1. **Dependencies may not be ready in the constructor:** If your class uses **Field Injection** or **Setter Injection**, those fields are still `null` while the constructor runs. When `@PostConstruct` runs, **all dependencies and Aware callbacks are guaranteed to be ready**.
2. **Keep constructors lightweight:** Heavy setup work (loading large files, cache setup) slows down object creation. Keep the constructor simple and clean, and put setup logic in `@PostConstruct`.

---

### Step 8: Bean Is Ready to Use
Now the bean is completely initialized and your application calls its normal business methods (e.g., `cart.getValue(1)`, `cart.addToCart()`).

---

### Step 9: Destruction Callbacks
Runs right before the bean is destroyed when the IoC Container shuts down.

**Common Use Cases:** The opposite of initialization — clearing maps/caches (`map.clear()`) and closing expensive resources or connections.

#### How to Close the Container in Plain Spring Core
The base `ApplicationContext` interface does **not** have a `.close()` method. Use its child interface **`ConfigurableApplicationContext`** instead:
```java
ConfigurableApplicationContext context = new AnnotationConfigApplicationContext(LifecycleConfig.class);
CartService cart = context.getBean(CartService.class);
System.out.println(cart.getValue(1));

context.close(); // Triggers Destruction Callbacks!
```

#### 3 Ways to Define Destruction Callbacks

1. **`DisposableBean` Interface (Old Way):**
   Implement `DisposableBean` and override `destroy()`.
   ```java
   @Override
   public void destroy() {
       map.clear();
       System.out.println("Bean is getting destroyed (DisposableBean)");
   }
   ```

2. **Custom `destroyMethod` (Used with `@Bean` in `@Configuration`):**
   ```java
   @Bean(initMethod = "start", destroyMethod = "stop")
   public CartService getCartBean() {
       return new CartService();
   }
   ```

3. **`@PreDestroy` Annotation (Modern & Recommended):**
   ```java
   @PreDestroy
   public void stop() {
       map.clear();
       System.out.println("Bean is getting destroyed (@PreDestroy)");
   }
   ```

---

### Step 10: Bean Is Destroyed
After destruction callbacks finish, the bean is removed from the IoC Container as `context.close()` completes.

---

## 3. Lifecycle Differences: `@Lazy` Singleton vs `prototype`

### A. `@Lazy` Singleton Bean
* **At Container Startup:** Spring only runs **Steps 1 to 3** (Container Starts -> Reads Config -> Creates `BeanDefinition`). No constructor, Aware method, or `@PostConstruct` runs yet.
* **On First Request:** As soon as you call `context.getBean(...)` (or another bean needs it), Spring runs **Steps 4 to 8** (Instantiate -> DI -> Aware -> `@PostConstruct` -> Ready to Use).
* **On `context.close()`:** Because it is still a `singleton`, Spring runs **`@PreDestroy`** and destroys it normally.

### B. `prototype` Scope Bean
* **Always Lazy:** Just like `@Lazy`, a `prototype` bean is never created at startup (cannot be made Eager).
* **On Every `getBean()` Call:** Spring creates a brand-new object and runs:
  `Instantiate -> DI -> Aware Interfaces -> @PostConstruct -> Hand Over Object to Client (Developer)`
* **Crucial Trap — `@PreDestroy` NEVER Runs Automatically!**
  Once Spring hands over the `prototype` object to you, **the IoC Container stops tracking it**. Even calling `context.close()` will **not** call `@PreDestroy` or `DisposableBean.destroy()`.

#### Why Doesn't Spring Manage Prototype Destruction?
**To prevent Memory Leaks (Heap Memory Overflow).**
Every `getBean()` creates a new object. If the IoC Container kept references to all prototype objects so it could destroy them later, Java's Garbage Collector could never free them and heap memory would fill up.

#### How Are Prototype Beans Cleaned Up?
* Java's **Garbage Collector (GC)** automatically deletes unreferenced prototype objects.
* If a prototype bean holds expensive resources (files, DB/network connections), **you** must close them manually (e.g., using `try-with-resources` or a `finally` block).

### Quick Comparison Table

| Lifecycle Phase | Eager `singleton` | `@Lazy` `singleton` | `prototype` |
| :--- | :--- | :--- | :--- |
| **Created at startup?** | Yes | No (on first use) | No (every `getBean()`) |
| **Aware Interfaces run?** | Yes | Yes (on first use) | Yes (every time) |
| **`@PostConstruct` runs?** | Yes | Yes (on first use) | Yes (every time) |
| **`@PreDestroy` runs on `context.close()`?** | **Yes** | **Yes** (if created) | **NO** (managed by GC) |

---

## 4. Bonus Interview Trick: Can `@PostConstruct` Solve Circular Dependency?

If `A` and `B` both depend on each other via constructors (`A <-> B`), Spring throws `BeanCurrentlyInCreationException`.

You can break this cycle using `@PostConstruct` + a plain setter (without `@Autowired`):

```java
@Component
public class A {
    private final B b;

    public A(B b) {
        this.b = b;
    }

    @PostConstruct
    public void linkB() {
        b.setA(this); // Passes A's own reference into B after both are created
    }
}

@Component
public class B {
    private A a;

    // No constructor injection and no @Autowired here
    public void setA(A a) {
        this.a = a;
    }
}
```

**How it works:**
1. Spring starts creating `A`, sees it needs `B`, and goes to create `B`.
2. `B` has no constructor dependency, so `B` is created cleanly (with `a = null` for now).
3. Spring injects `B` into `A`'s constructor — `A` is created cleanly.
4. Spring runs `A`'s `@PostConstruct` method (`linkB()`), which calls `b.setA(this)` — now both `A` and `B` have each other's references.

> **Interview Warning:** Even though this works in Spring Boot (where Field/Setter circular references are blocked by default), just like `@Lazy`, this is only a **workaround / hack**. The real production fix for circular dependency is always **refactoring your code design**.
