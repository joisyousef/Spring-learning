# Spring Core: Component Scanning, Dependency Injection, Bean Selection & Registration

> Quick-revisit notes for Examples 4, 5 and 6. For each concept: **why it exists, what problem it solves, when to use it, and how it works.**

## 1. `@ComponentScan` and `@Component` — Example 4

**Problem:** Spring cannot manage classes it has not been told to register as beans.

```java
@Configuration
@ComponentScan(basePackages = "com.youssef.ex4.beans")
public class ProjectConfig { }
```

```java
@Component
public class Car { }

@Component
public class Engine { }
```

- `@Component` marks a class as eligible for automatic Spring bean registration.
- `@ComponentScan` tells Spring which package(s) to search for component classes.
- Use this for application classes that Spring should discover automatically.
- The default bean name is the class name with a lowercase first letter (`Car` → `car`). You can choose a name: `@Component("myCar")`.

**Important:** `Person` and `Vehicle` in Example 4 are not annotated with `@Component`. They are still beans because `ProjectConfig` registers them using `@Bean` methods. Component scanning and `@Bean` registration are two different ways to register beans.

## 2. `@Bean` method parameters — injecting one bean into another

```java
@Bean
Vehicle vehicle() {
    Vehicle vehicle = new Vehicle();
    vehicle.setName("Porsche");
    return vehicle;
}

@Bean
Person person(Vehicle vehicle) {
    Person person = new Person();
    person.setName("Youssef");
    person.setVehicle(vehicle);
    return person;
}
```

- **Why:** `Person` needs a `Vehicle`. It should not create that dependency itself.
- **Problem solved:** avoids tightly coupling `Person` to the way a `Vehicle` is constructed.
- **How:** Spring sees the `Vehicle` parameter, finds the matching bean, and supplies it when invoking `person(...)`.
- **When:** use method-parameter injection when one `@Bean` method needs another Spring bean.

Prefer this over manually calling `vehicle()` inside `person()`. It makes the dependency explicit and works clearly even with lite configuration classes. (The original sample's value `"Porch"` may be a typo if you intended `"Porsche"`.)

## 3. Dependency Injection (DI) styles — Example 4

### Setter injection

```java
@Component
public class Car {
    private Engine engine;

    @Autowired
    public void setEngine(Engine engine) {
        this.engine = engine;
    }
}
```

- **Why:** `Car` needs an `Engine`, but Spring should supply it rather than `Car` constructing it with `new`.
- **How:** Spring finds the `Engine` bean and calls the setter during bean creation.
- **When:** useful when a dependency is optional or needs to be replaceable after construction. For required dependencies, constructor injection is usually preferred.

### Constructor injection — Example 5

```java
@Component
public class CoffeeShop {
    private final Coffee coffee;

    public CoffeeShop(@Qualifier("cappuccino") Coffee coffee) {
        this.coffee = coffee;
    }
}
```

- Spring passes the required dependency into the constructor.
- `final` ensures the reference is assigned once during construction.
- For a class with one constructor, `@Autowired` is optional in modern Spring. It is shown in the course, but can be omitted.
- **Prefer constructor injection** for required dependencies: the object cannot be created in an invalid state without them, and the dependencies are visible in the constructor.

### Field injection (know it, but usually avoid it)

```java
@Autowired
private Engine engine;
```

Spring injects directly into the field. It is concise, but hides dependencies and makes ordinary unit testing harder. Prefer constructor injection for required dependencies. In your `Car` code, `// @Autowired` is commented out, so it does nothing; the setter's `@Autowired` is the active injection point.

## 4. `@PostConstruct` — initialization after injection

```java
@PostConstruct
public void initialize() {
    this.name = "Kia";
}
```

- **Why:** sometimes a bean needs setup after Spring has constructed it and injected its dependencies.
- **How:** Spring calls the annotated method after dependency injection and before the bean is made available for normal use.
- **When:** use for small initialization that requires injected dependencies. Do not use it as a substitute for a constructor or for lengthy application startup work.
- In modern Spring, import `jakarta.annotation.PostConstruct` (as your code does).

Simplified lifecycle: **instantiate → inject dependencies → `@PostConstruct` → bean ready for use**.

## 5. Singleton vs Prototype scope

Scope answers: **how many bean instances does Spring create and reuse?**

### Singleton (default)

```java
@Component // singleton by default
public class Engine { }
```

- One shared instance per bean definition per Spring container.
- Repeated `getBean(Engine.class)` calls normally return the same object.
- **Use when:** the bean is stateless or safely shareable, which is common for services and repositories.
- **Watch out:** mutable fields in a shared singleton can cause data to leak between requests or threads. Avoid storing per-request/user state in singleton services.

### Prototype

```java
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Engine { }
```

Or on a `@Bean` method: `@Scope("prototype")`.

- Spring creates a new instance each time that bean is requested from the container.
- **Use when:** each lookup needs a separate, independently mutable object.
- Spring creates, configures and initializes prototype beans, but does not manage their full destruction lifecycle after handing them to the caller; the caller is responsible for cleanup when needed.

**Common trap:** injecting a prototype directly into a singleton constructor does not give the singleton a fresh prototype every time it uses the field. The dependency is resolved when the singleton is created, so it keeps that one instance. For repeated fresh instances, inject `ObjectProvider<YourType>` and call `getObject()` when needed.

## 6. Eager vs Lazy initialization

Initialization timing answers: **when does Spring create the bean?** This is separate from scope.

### Eager (default for singleton beans)

- Spring creates non-lazy singleton beans while the application context starts.
- **Why/use:** startup detects missing dependencies or configuration problems early, before a user request needs the bean.
- Cost: can increase startup time and create beans that may never be used.

### Lazy

```java
@Component
@Lazy
public class HeavyReportService { }
```

Or:

```java
@Bean
@Lazy
HeavyReportService reportService() { ... }
```

- Spring delays creating the bean until it is first requested.
- **Use when:** bean creation is expensive and the bean may not be needed in every run.
- Trade-off: startup may be faster, but the first use becomes slower and startup won't reveal failures in that bean until it is requested.

**Important:** a lazy bean required by an eager singleton may still be created during startup to satisfy that dependency. `@Lazy` on an injection point can defer resolving that dependency through a proxy.

**Keep the dimensions separate:** singleton/prototype = instance reuse; eager/lazy = creation timing. A singleton can be lazy or eager. Prototype beans are normally created when requested.

## 7. Interface-based injection, `@Qualifier` and `@Primary` — Example 5

```java
public interface Coffee {
    String makeCoffee();
}

@Component("cappuccino")
public class Cappuccino implements Coffee { ... }

@Component("espresso")
@Primary
public class Espresso implements Coffee { ... }
```

```java
@Component
public class CoffeeShop {
    private final Coffee coffee;

    public CoffeeShop(@Qualifier("cappuccino") Coffee coffee) {
        this.coffee = coffee;
    }
}
```

- **Program to an interface:** `CoffeeShop` depends on the `Coffee` contract, not a specific implementation. This makes implementations easier to replace and test.
- `@Component("cappuccino")` registers the bean with the explicit name `cappuccino`.
- `@Primary` marks a preferred candidate when Spring must choose among multiple beans of the same type.
- `@Qualifier("cappuccino")` explicitly selects the named candidate at this injection point.
- **Qualifier wins over Primary** when both are present: this constructor receives `Cappuccino`, even though `Espresso` is `@Primary`.
- **When:** use `@Primary` for the usual/default implementation; use `@Qualifier` when a particular dependency needs a specific implementation.

Without the qualifier, Spring would choose `Espresso` because it is primary. Without either a qualifier or a primary candidate, two `Coffee` beans would make injection ambiguous.

**Config class correction:** in Example 5, use `@Configuration` instead of `@Component` on `ProjectConfig`:

```java
@Configuration
@ComponentScan("com.youssef.ex5.beans")
public class ProjectConfig { }
```

`@Configuration` communicates that this class supplies Spring configuration. `@ComponentScan` performs the scan. `@Component` is intended for ordinary component classes.

## 8. `@Import` and `BeanRegistrar` — Example 6

```java
@Configuration
@Import(MyBeanRegistrar.class)
public class ProjectConfig { }
```

- **Why:** sometimes the beans to register depend on runtime conditions or programmatic logic, rather than a fixed list of `@Bean` methods.
- **How:** `@Import` tells Spring to include the registrar while building the application context. Spring calls its `register(...)` method to register bean definitions.
- **When:** use `BeanRegistrar` for advanced/dynamic registration (for example, conditionally registering a set of related beans). For ordinary fixed beans, prefer `@Component` scanning or `@Bean` methods because they are simpler.
- `BeanRegistrar` and this programmatic registration API were introduced in Spring Framework 7.

```java
public class MyBeanRegistrar implements BeanRegistrar {
    @Override
    public void register(BeanRegistry registry, Environment env) {
        registry.registerBean("engine", Engine.class,
            spec -> spec.supplier(context -> {
                Engine engine = new Engine();
                engine.setName("V8 Turbo");
                return engine;
            }));
    }
}
```

What each part does:

1. `registry.registerBean("engine", Engine.class, ...)` registers a bean definition named `engine` of type `Engine`.
2. `spec -> ...` customizes that bean definition. Here it configures the instance supplier.
3. `context -> ...` tells Spring how to construct the actual instance when it needs to create the bean.
4. `context.bean(Engine.class)` retrieves another bean from the registration supplier context. Your `Vehicle` supplier uses this to pass the registered `Engine` into `new Vehicle(...)`.

Your random condition means the context registers **either** `engine` and `vehicle` (even number) **or** `bike` (odd number). Therefore, the `containsBean(...)` checks are useful before calling `getBean(...)` for a bean that may not exist.

### How do you know `registerBean` accepts a lambda?

Do not guess from the call site. Check the method signature:

- In IntelliJ, **Ctrl+Click** (or **Cmd+Click** on macOS) `registerBean`, or place the cursor on it and use **Quick Documentation**.
- Look at the third parameter. Spring's method signature is effectively:

```java
<T> void registerBean(
    String name,
    Class<T> beanClass,
    Consumer<BeanRegistry.Spec<T>> customizer
)
```

- `Consumer<BeanRegistry.Spec<T>>` is a functional interface: it has one abstract method that accepts a `Spec<T>` and returns `void`. That is why this fits:

```java
spec -> spec.supplier(...)
```

The `.supplier(...)` method accepts a `Function<BeanRegistry.SupplierContext, T>`, so its lambda receives a context and must return an object of type `T`:

```java
context -> {
    Engine engine = new Engine();
    return engine;
}
```

**Lambda rule:** a lambda can be used where Java expects a functional interface (an interface with one abstract method). The expected parameter type and return type tell you what the lambda must accept and return. You can always verify this by navigating to the method declaration or reading its Javadoc.

## 9. `containsBean()` and bean lookup

```java
if (context.containsBean("engine")) {
    Engine engine = context.getBean(Engine.class);
}
```

- `containsBean("engine")` checks whether a bean with that name exists in the container.
- Use it when registration is conditional and the bean may be absent.
- `getBean(Engine.class)` retrieves by type; `getBean("engine", Engine.class)` retrieves by name and type.
- In ordinary application code, prefer dependency injection over repeatedly looking beans up manually. Direct lookup is useful in examples, bootstrapping code and cases where lookup is genuinely dynamic.

## 10. What does overriding `toString()` do?

```java
@Override
public String toString() {
    return "Engine{name='" + name + "'}";
}
```

- Every Java class inherits `toString()` from `Object`.
- The default output is usually a class name plus a hash-like value, which is not very informative.
- Overriding it gives the object a readable text representation, useful for debugging and logging.
- `System.out.println(engine)` calls `String.valueOf(engine)`, which calls `engine.toString()` when the object is not `null`.
- It does **not** change the object, serialize it to JSON, or control how Spring manages it.

## 11. Small fixes / things to notice in the course code

- In Example 5, prefer `@Configuration` rather than `@Component` on `ProjectConfig`.
- In Example 6, if your project targets Java 21, use the standard entry point `public static void main(String[] args)`. `static void main()` is not the normal Java 21 entry point.
- Keep package declarations aligned with folders (`com.youssef.ex5.beans` → `.../com/youssef/ex5/beans`).
- Close the context after use (`context.close()`), as the examples do.

## Quick mental checklist

| Question | Concept |
|---|---|
| How does Spring discover a class? | `@Component` + `@ComponentScan` |
| How do I define a bean manually? | `@Bean` |
| How does one bean receive another? | Dependency Injection |
| When should setup run after injection? | `@PostConstruct` |
| Which implementation should be injected? | `@Primary` / `@Qualifier` |
| How many instances are reused? | Singleton / Prototype scope |
| When is an instance created? | Eager / Lazy initialization |
| How do I register beans conditionally in Spring 7? | `@Import` + `BeanRegistrar` / `BeanRegistry` |
| Why does the `registerBean` argument accept a lambda? | The parameter is a functional interface (`Consumer<Spec<T>>`) |
| How do I print a useful object representation? | Override `toString()` |

## Official Spring references

- [Component scanning and Java configuration](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html)
- [Bean scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)
- [Lazy-initialized beans](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-lazy-init.html)
- [Programmatic bean registration (Spring Framework 7)](https://docs.spring.io/spring-framework/reference/7.1/core/beans/java/programmatic-bean-registration.html)
- [BeanRegistry Javadoc](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/beans/factory/BeanRegistry.html)
