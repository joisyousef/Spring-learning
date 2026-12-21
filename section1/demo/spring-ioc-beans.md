# Spring IoC Container and Beans

## 1. Inversion of Control (IoC)
IoC means handing object creation and management over to Spring instead of creating and wiring every dependency manually.

## 2. Spring Bean
A **Spring Bean** is an object managed by the Spring IoC container. An object created with `new` is not automatically a Spring Bean.

```java
Vehicle vehicle = new Vehicle(); // ordinary Java object
```

## 3. Configuration and Bean Definition
- `@Configuration`: marks a class as a source of Spring configuration.
- `@Bean`: tells Spring to call the method and register its returned object as a Bean.
- By default, the method name is the Bean name.

```java
@Configuration
public class ProjectConfig {

    @Bean
    Vehicle vehicle() {
        var vehicle = new Vehicle();
        vehicle.setName("Tesla");
        return vehicle;
    }
}
```

## 4. Creating the Container
```java
var context = new AnnotationConfigApplicationContext(ProjectConfig.class);
```

`ApplicationContext` is Spring's IoC container interface. `AnnotationConfigApplicationContext` is an implementation that can load Java-based configuration.

## 5. Retrieving Beans
Retrieve by type:

```java
Vehicle vehicle = context.getBean(Vehicle.class);
```

Retrieve by name and type:

```java
Vehicle vehicle = context.getBean("vehicle", Vehicle.class);
```

- No matching Bean: `NoSuchBeanDefinitionException`.
- Multiple matching Beans when retrieving by type: `NoUniqueBeanDefinitionException`.

## 6. Default Scope: Singleton
Spring's default Bean scope is `singleton`: one instance per Bean definition per container. Repeated lookups return the same instance.

```java
Vehicle first = context.getBean(Vehicle.class);
Vehicle second = context.getBean(Vehicle.class);

System.out.println(first == second); // true
```

## 7. Dependency Injection (DI)
DI means Spring supplies a class's dependencies rather than the class creating them itself. Constructor injection is generally preferred for required dependencies.

```java
@Bean
VehicleService vehicleService(Vehicle vehicle) {
    return new VehicleService(vehicle);
}
```

Spring resolves the `Vehicle` parameter from the Beans in its container.

## 8. Package Naming
Java package declarations must match the source directory structure. For example:

```text
src/main/java/com/youssef/demo/
├── DemoMainClass.java        # package com.youssef.demo
├── beans/Vehicle.java        # package com.youssef.demo.beans
└── config/ProjectConfig.java # package com.youssef.demo.config
```

Maven `groupId` (for example, `com.youssef`) is a project coordinate; it does not automatically set Java package names.

## Key Takeaways
- **IoC**: Spring takes responsibility for creating and managing objects.
- **Bean**: an object managed by Spring.
- **`@Configuration`**: declares configuration for Spring to process.
- **`@Bean`**: registers a method's returned object.
- **`ApplicationContext`**: the IoC container interface.
- **DI**: Spring provides the dependencies a Bean needs.
- **Singleton**: the default scope; one instance per container.

Close manually created application contexts when finished:

```java
context.close();
```
