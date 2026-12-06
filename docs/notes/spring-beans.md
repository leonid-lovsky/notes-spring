# Beans and configuration classes

Spring creates and connects the objects of an application, its beans, in two ways: it finds the classes of the application by scanning their packages, or it calls methods that the application writes to create an object itself. This note describes the annotations of both ways as of Spring Framework 7. The decisions stay in the `README.md` of each stage.

## Components

`@Component` on a class makes it a bean that the scanning of the packages finds and that Spring creates through its constructor. `@Controller`, `@Service` and `@Repository` are `@Component` as well: they name the role of the class in its layer, and some of them add a behaviour of their own, such as the translation of the exceptions of the storage for `@Repository`. A component is the way for a class of the application that Spring can create as it is.

## Configuration classes and @Bean

`@Bean` is put on a method rather than on a class: the object that the method returns becomes a bean. It is the way for an object that Spring cannot find by scanning, because its class belongs to a library, such as the `SecurityFilterChain` of Spring Security or a `PasswordEncoder`, or because it is configured when it is created. The parameters of the method receive other beans, as the parameters of a constructor do.

`@Configuration` marks a class that declares beans with `@Bean` methods. It is a `@Component` itself, so the scanning finds it, and by default (`proxyBeanMethods = true`) Spring replaces the class with a generated subclass that intercepts the calls of its `@Bean` methods: a `@Bean` method that calls another one gets the same bean, not a new object. A `@Bean` method in a plain `@Component` works as well but without that interception, so a call of such a method from another one creates a new object.

Spring Boot itself declares its defaults as `@Bean` methods of auto-configuration classes, most of them conditional on the absence of a bean of the same type, so a `@Bean` of the application replaces a default rather than adding a second one, such as a `SecurityFilterChain` of the application, which replaces the chain of Spring Boot.

## Sources

- [Basic Concepts: @Bean and @Configuration](https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html), Spring Framework reference
- [Classpath Scanning and Managed Components](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html), Spring Framework reference
- [Auto-configuration](https://docs.spring.io/spring-boot/reference/using/auto-configuration.html), Spring Boot reference
