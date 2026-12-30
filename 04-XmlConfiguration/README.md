# 04 - Spring XML-Based Configuration (Beans, DI, Scopes, Collections & Lifecycle)

**Lecture Reference:** [Coder Army - Spring Boot Full Course #8](http://www.youtube.com/watch?v=HqBh9hV7rik)

Before annotations (`@Component`, `@Autowired`, `@Bean`) became popular, **XML Configuration** (`beans.xml`) was the main way to tell the Spring IoC Container how to create, connect, and manage objects (beans). Learning XML configuration helps you understand legacy Spring projects, hybrid migrations, and how the Spring IoC Container works internally.

---

## Folder Structure

| # | Topic | Java Package | XML File (`src/main/resources`) | Entry Point |
| :--- | :--- | :--- | :--- | :--- |
| 1 | First XML Bean, `getBean()` (3 Ways), `id` vs `name` Aliases | [`in/strikes/basic`](./src/main/java/in/strikes/basic) | `basic-beans.xml` | `BasicXmlMain.java` |
| 2 | Constructor DI (`ref`, `value`, `index`, `name`), Setter DI (`property`) & Interfaces | [`in/strikes/di`](./src/main/java/in/strikes/di) | `di-beans.xml` | `DiXmlMain.java` |
| 3 | Collection Injection (`List`, `Set`, `Map`) | [`in/strikes/collections`](./src/main/java/in/strikes/collections) | `collection-beans.xml` | `CollectionXmlMain.java` |
| 4 | Scopes (`singleton` vs `prototype`) & Lifecycle (`init-method`, `destroy-method`) | [`in/strikes/lifecycle`](./src/main/java/in/strikes/lifecycle) | `lifecycle-beans.xml` | `LifecycleXmlMain.java` |
| 5 | Splitting Large XML Files using `<import>` | [`in/strikes/modular`](./src/main/java/in/strikes/modular) | `app-config.xml` (`payment-beans.xml` + `user-beans.xml`) | `ModularXmlMain.java` |

---

## Required Maven Setup (`pom.xml`)

Unlike `@PostConstruct` and `@PreDestroy`, XML lifecycle methods (`init-method` and `destroy-method`) do **not** need `jakarta.annotation-api`. You only need **`spring-context`**.

```xml
<dependencies>
    <!-- Spring Core IoC Container -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>7.0.7</version>
        <scope>compile</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.13.0</version>
            <configuration>
                <!-- Keeps parameter names in bytecode so <constructor-arg name="..."> works in Spring 7 -->
                <parameters>true</parameters>
            </configuration>
        </plugin>
    </plugins>
</build>
```

---

## 1. What Is Configuration Metadata? (XML vs Annotations)

The Spring **IoC Container** does not care *how* you configure your beans. It only needs **Configuration Metadata** (rules telling it which classes to manage and how to wire them).

```text
  Annotation-Based Config                  XML-Based Config
  (@Configuration, @Component, @Bean)      (beans.xml with <bean> tags)
                 │                                       │
                 └───────────────┬───────────────────────┘
                                 ▼
                   Spring IoC Container Reads Metadata
                                 │
                                 ▼
                    Creates BeanDefinition Objects
                                 │
                                 ▼
           Same Exact Bean Lifecycle (Instantiate -> DI -> Init -> Use -> Destroy)
```

* **Annotation-Based Container:** `new AnnotationConfigApplicationContext(AppConfig.class)`
* **XML-Based Container:** `new ClassPathXmlApplicationContext("beans.xml")`

### Pros and Cons of XML Configuration
| Advantage | Disadvantage |
| :--- | :--- |
| Java classes stay pure **POJOs** (zero Spring annotations like `@Component` or `@Autowired` inside your Java code). | XML files become very large, verbose, and hard to maintain in big projects. |
| Helpful for maintaining **legacy projects** and doing **gradual migrations** to annotations. | No compile-time safety — typos in bean IDs, class names, or property names fail only at runtime. |

---

## 2. Creating Your First Bean in XML

### Where Should XML Files Be Stored?
Always place Spring XML files inside **`src/main/resources/`**.
Maven automatically puts everything in `src/main/resources/` onto the **Classpath**, and `ClassPathXmlApplicationContext` searches the classpath to load the file.

> **Common Trap:** If your file is named `beans.xml` and you write `new ClassPathXmlApplicationContext("bean.xml")`, Spring crashes with `FileNotFoundException` (`BeanDefinitionStoreException`).

### Java Class (Plain POJO — No Annotations)
```java
package in.strikes.basic;

public class OrderService {

    public OrderService() {
        // Default XML beans are singleton & eager -> created immediately when container starts
        System.out.println("OrderService Created (via XML)");
    }

    public void placeOrder() {
        System.out.println("Order Placed!");
    }
}
```

### XML File (`src/main/resources/basic-beans.xml`)
You never need to memorize the top `<beans ...>` XSD header — copy it from the official Spring documentation. It simply tells XML which tags are valid.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="[http://www.springframework.org/schema/beans](http://www.springframework.org/schema/beans)"
       xmlns:xsi="[http://www.w3.org/2001/XMLSchema-instance](http://www.w3.org/2001/XMLSchema-instance)"
       xsi:schemaLocation="
        [http://www.springframework.org/schema/beans](http://www.springframework.org/schema/beans)
        [http://www.springframework.org/schema/beans/spring-beans.xsd](http://www.springframework.org/schema/beans/spring-beans.xsd)">

    <!-- Equivalent to creating a @Bean in Java Config -->
    <bean id="orderService"
          name="orderServiceBean, orderServiceAlias"
          class="in.strikes.basic.OrderService"/>

    <!-- Second bean of the SAME class with a different id -> creates a 2nd singleton object -->
    <bean id="orderService2" class="in.strikes.basic.OrderService"/>

</beans>
```

* **`id`:** Unique identifier for a bean (convention: camelCase class name, e.g., `orderService`).
* **`class`:** **Full class path** including package name (`in.strikes.basic.OrderService`).
* **Default Behavior:** Just like annotations, XML beans are **`singleton`** and **Eager** by default.

---

## 3. Fetching Beans (`getBean`), `id` vs `name` Aliases & Duplicate Beans

### 3 Ways to Fetch a Bean (`BasicXmlMain.java`)
```java
package in.strikes.basic;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class BasicXmlMain {
    public static void main(String[] args) {
        ApplicationContext context = new ClassPathXmlApplicationContext("basic-beans.xml");

        // 1. By ID -> returns Object, needs manual type casting
        // Wrong ID throws NoSuchBeanDefinitionException
        OrderService byId = (OrderService) context.getBean("orderService");
        byId.placeOrder();

        // 2. By Type -> no casting, BUT throws NoUniqueBeanDefinitionException if 2 beans share the same class
        // OrderService byType = context.getBean(OrderService.class);

        // 3. By ID + Type (RECOMMENDED) -> type-safe AND works with multiple beans of the same class
        OrderService byIdAndType = context.getBean("orderService", OrderService.class);
        byIdAndType.placeOrder();

        // Fetching via alias from 'name' attribute returns the EXACT same singleton object
        OrderService byAlias = context.getBean("orderServiceAlias", OrderService.class);
        System.out.println("Same bean via id and alias? " + (byIdAndType == byAlias)); // true

        // Second <bean> tag creates a separate singleton instance
        OrderService secondBean = context.getBean("orderService2", OrderService.class);
        System.out.println("Same bean across two <bean> tags? " + (byIdAndType == secondBean)); // false
    }
}
```

### Important Rules for `id`, `name`, and Duplicates
* **Two `<bean>` tags for the same class:** Allowed if their `id`s are different (`orderService` and `orderService2`). Spring creates **2 separate singleton objects** (1 per Bean Definition), so the constructor runs twice.
* **Duplicate `id`s:** **Not allowed.** Two beans with the exact same `id` fail immediately at startup.
* **Is `id` mandatory?** **No.** If you omit `id`, Spring does *not* auto-generate a camelCase ID like `@Component` does — you can only fetch it by Type (`getBean(OrderService.class)`). Always provide an `id`.
* **`id` vs `name` (Aliases):** A bean has only **1 unique `id`**, but can have **multiple aliases** in the `name` attribute (separated by commas or spaces). Fetching by `id` or any alias returns the same bean instance.

---

## 4. Dependency Injection in XML (Constructor & Setter)

> **Why Is Field Injection NOT Possible in XML?**
> In XML configuration, you can only do **Constructor Injection** (`<constructor-arg>`) and **Setter Injection** (`<property>`). You cannot do Field Injection because XML interacts through constructors and public setter methods — it cannot target private fields directly like `@Autowired` does.

### Step A: Interface & Implementations (`in.strikes.di.payment`)
```java
package in.strikes.di.payment;

public interface PaymentService {
    void pay();
}
```

```java
package in.strikes.di.payment;

public class UpiPaymentService implements PaymentService {
    private final String paymentMode;
    private final int retryCount;

    // Values are injected from XML using <constructor-arg value="..."/>
    public UpiPaymentService(String paymentMode, int retryCount) {
        this.paymentMode = paymentMode;
        this.retryCount = retryCount;
    }

    @Override
    public void pay() {
        System.out.println("Paying via " + paymentMode + " (max retries: " + retryCount + ")");
    }
}
```

```java
package in.strikes.di.payment;

public class CardPaymentService implements PaymentService {
    @Override
    public void pay() {
        System.out.println("Paying via Card");
    }
}
```

### Step B: Constructor DI vs Setter DI Classes (`in.strikes.di`)
```java
package in.strikes.di;

import in.strikes.di.payment.PaymentService;

// 1. Constructor Injection
public class OrderService {
    private final PaymentService paymentService;

    public OrderService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public void placeOrder() {
        paymentService.pay();
        System.out.println("Order Placed (Constructor DI)!");
    }
}
```

```java
package in.strikes.di;

import in.strikes.di.payment.PaymentService;

// 2. Setter Injection
public class SetterOrderService {
    private PaymentService paymentService;

    // XML <property name="paymentService" .../> calls setPaymentService(...) automatically!
    public void setPaymentService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public void placeOrder() {
        paymentService.pay();
        System.out.println("Order Placed (Setter DI)!");
    }
}
```

### Step C: XML Wiring (`src/main/resources/di-beans.xml`)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="[http://www.springframework.org/schema/beans](http://www.springframework.org/schema/beans)"
       xmlns:xsi="[http://www.w3.org/2001/XMLSchema-instance](http://www.w3.org/2001/XMLSchema-instance)"
       xsi:schemaLocation="
        [http://www.springframework.org/schema/beans](http://www.springframework.org/schema/beans)
        [http://www.springframework.org/schema/beans/spring-beans.xsd](http://www.springframework.org/schema/beans/spring-beans.xsd)">

    <!-- Injecting String/int values using 'value' + 'name' (order does not matter) -->
    <bean id="upiPaymentService" class="in.strikes.di.payment.UpiPaymentService">
        <constructor-arg name="retryCount" value="3"/>
        <constructor-arg name="paymentMode" value="UPI"/>

        <!-- Alternative using 0-based index (also order-independent):
        <constructor-arg index="0" value="UPI"/>
        <constructor-arg index="1" value="3"/>
        -->
    </bean>

    <bean id="cardPaymentService" class="in.strikes.di.payment.CardPaymentService"/>

    <!-- Constructor Injection using 'ref' (passes another bean's id) -->
    <bean id="orderService" class="in.strikes.di.OrderService">
        <constructor-arg ref="upiPaymentService"/>
    </bean>

    <!-- Setter Injection using <property name="..." ref="..."/> -->
    <bean id="setterOrderService" class="in.strikes.di.SetterOrderService">
        <property name="paymentService" ref="cardPaymentService"/>
    </bean>

</beans>
```

### Key DI Rules & Traps to Remember
* **`value` vs `ref`:**
    * Use **`value`** for simple data (primitives like `int`, `boolean`, and `String`).
    * Use **`ref`** to inject **another Spring Bean** by its `id`.
* **Setter Naming Trap:** In `<property name="paymentService" ref="cardPaymentService"/>`, Spring automatically looks for **`setPaymentService(...)`**. If you rename the Java method to `setPaymentServiceBean(...)`, you must update XML to `name="paymentServiceBean"`.
* **Handling Multiple Implementations:** Unlike annotations (where 2 implementations cause `NoUniqueBeanDefinitionException` without `@Primary` or `@Qualifier`), explicit XML wiring via `ref="upiPaymentService"` or `ref="cardPaymentService"` avoids ambiguity completely.
* **XML Autowiring Options (Legacy Shortcut):** Instead of manual `ref`, XML also supports `autowire="byName"` (matches property name to bean ID), `autowire="byType"` (matches by class type; fails if 2 beans match unless `primary="true"` is set), and `autowire="constructor"` (matches constructor parameters by type). Explicit `ref` is always clearer and safer.
* **IntelliJ Warning Note:** IntelliJ may show a warning on `String`/`int` constructor parameters (*"Could not autowire. No beans of 'String' type found"*). Ignore it — XML injects those values cleanly at runtime.

---

## 5. Collection Injection in XML (`List`, `Set`, `Map`)

Spring XML lets you inject Java Collections using `<list>`, `<set>`, and `<map>` tags.

### Java Class (`UserDirectory.java`)
```java
package in.strikes.collections;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class UserDirectory {
    private final List<String> userNames;
    private final Set<String> roles;
    private final Map<String, String> userEmails;

    public UserDirectory(List<String> userNames, Set<String> roles, Map<String, String> userEmails) {
        this.userNames = userNames;
        this.roles = roles;
        this.userEmails = userEmails;
    }

    public List<String> getUserNames() { return userNames; }
    public Set<String> getRoles() { return roles; }
    public Map<String, String> getUserEmails() { return userEmails; }
}
```

### XML Config (`src/main/resources/collection-beans.xml`)
```xml
<bean id="userDirectory" class="in.strikes.collections.UserDirectory">
    <!-- List<String> -->
    <constructor-arg name="userNames">
        <list>
            <value>Kunal</value>
            <value>Aditya</value>
            <value>Rohit</value>
        </list>
    </constructor-arg>

    <!-- Set<String> (duplicates removed automatically) -->
    <constructor-arg name="roles">
        <set>
            <value>ADMIN</value>
            <value>DEVELOPER</value>
            <value>USER</value>
        </set>
    </constructor-arg>

    <!-- Map<String, String> -->
    <constructor-arg name="userEmails">
        <map>
            <entry key="kunal" value="kunal@example.com"/>
            <entry key="aditya" value="aditya@example.com"/>
        </map>
    </constructor-arg>
</bean>
```

---

## 6. Bean Scopes & Lifecycle Callbacks in XML

You can set bean scopes using the `scope` attribute (`singleton` or `prototype`) and register custom lifecycle methods using **`init-method`** and **`destroy-method`** (no `@PostConstruct` / `@PreDestroy` needed).

### Java Class (`UserService.java`)
```java
package in.strikes.lifecycle;

public class UserService {

    public UserService() {
        System.out.println("1. [Constructor] UserService Created");
    }

    // Runs after DI (XML equivalent of @PostConstruct)
    public void init() {
        System.out.println("2. [init-method] UserService Initialized -> Bean Ready");
    }

    public void useService() {
        System.out.println("3. [Usage] UserService is running business logic");
    }

    // Runs on context.close() for singleton beans ONLY (XML equivalent of @PreDestroy)
    public void cleanup() {
        System.out.println("4. [destroy-method] UserService Cleanup -> Bean Destroyed");
    }
}
```

### XML Config (`src/main/resources/lifecycle-beans.xml`)
```xml
<!-- Singleton (default): Created eagerly at startup; init AND cleanup BOTH run -->
<bean id="singletonUserService"
      class="in.strikes.lifecycle.UserService"
      scope="singleton"
      init-method="init"
      destroy-method="cleanup"/>

<!-- Prototype: Lazy; created fresh on each getBean(); init runs, cleanup NEVER runs -->
<bean id="prototypeUserService"
      class="in.strikes.lifecycle.UserService"
      scope="prototype"
      init-method="init"
      destroy-method="cleanup"/>
```

### Main Class (`LifecycleXmlMain.java`)
```java
package in.strikes.lifecycle;

import org.springframework.context.support.ClassPathXmlApplicationContext;

public class LifecycleXmlMain {
    public static void main(String[] args) {
        // Use ClassPathXmlApplicationContext (or ConfigurableApplicationContext) because base ApplicationContext has no .close()
        ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("lifecycle-beans.xml");

        UserService singletonUser = context.getBean("singletonUserService", UserService.class);
        singletonUser.useService();

        UserService proto1 = context.getBean("prototypeUserService", UserService.class);
        UserService proto2 = context.getBean("prototypeUserService", UserService.class);
        System.out.println("Same prototype object? " + (proto1 == proto2)); // false

        // Triggers destroy-method ONLY for singletonUserService (prototype is skipped!)
        context.close();
    }
}
```

> **Prototype Trap:** Even when `destroy-method="cleanup"` is written on a `prototype` bean, Spring calls the **Constructor** and **`init-method`**, then hands the object over and stops tracking it — so **`destroy-method` never runs** on `context.close()`.

---

## 7. Splitting Large XML Files with `<import>`

In big legacy apps, putting all beans in one `beans.xml` makes it huge and messy. Instead, split beans by feature (`payment-beans.xml`, `user-beans.xml`) and combine them in one master file (`app-config.xml`):

```xml
<!-- src/main/resources/app-config.xml -->
<beans xmlns="[http://www.springframework.org/schema/beans](http://www.springframework.org/schema/beans)"
       xmlns:xsi="[http://www.w3.org/2001/XMLSchema-instance](http://www.w3.org/2001/XMLSchema-instance)"
       xsi:schemaLocation="
        [http://www.springframework.org/schema/beans](http://www.springframework.org/schema/beans)
        [http://www.springframework.org/schema/beans/spring-beans.xsd](http://www.springframework.org/schema/beans/spring-beans.xsd)">

    <import resource="payment-beans.xml"/>
    <import resource="user-beans.xml"/>

</beans>
```

```java
ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("app-config.xml");
```

---

## 8. Can XML and Annotations Work Together? (Hybrid Migration)

**Yes!** When companies upgrade an old XML-based Spring project to Annotations, they migrate it slowly instead of rewriting everything at once.

* **Important Rule:** Do **NOT** create two separate IoC Containers (`ClassPathXmlApplicationContext` + `AnnotationConfigApplicationContext`).
* Keep **one** `ClassPathXmlApplicationContext` and enable component scanning inside XML using Spring's `context` namespace:
  ```xml
  <context:component-scan base-package="in.strikes"/>
  ```
* That single IoC Container reads both `<bean>` tags from XML **and** `@Component` classes from Java, storing all of them as `BeanDefinition`s in one container.

---

## Quick Interview Revision Questions

1. **Does Spring run a different Bean Lifecycle for XML vs Annotations?**
   No. Both produce `BeanDefinition` objects and follow the exact same lifecycle inside the IoC Container.
2. **Why can't you do Field Injection in XML?**
   XML only invokes constructors (`<constructor-arg>`) and public setter methods (`<property>`); it cannot directly inject into private fields like `@Autowired`.
3. **What happens if you omit `id` on a `<bean>` tag?**
   Spring still creates the bean, but does not assign a camelCase name automatically — you can only fetch it by Type (`getBean(OrderService.class)`).
4. **Difference between `id` and `name` in `<bean>`?**
   `id` is one unique identifier; `name` lets you attach multiple comma-separated aliases pointing to the exact same bean.
5. **How do you close an XML container to trigger `destroy-method`?**
   Use `ClassPathXmlApplicationContext` (or `ConfigurableApplicationContext`) instead of base `ApplicationContext`, and call `context.close()`.
