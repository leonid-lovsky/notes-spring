# Java web basics

A request of a browser passes several layers before it reaches a controller of the application: the Java platform, the Servlet specification, a servlet container, Spring MVC and Spring Boot. This note explains what each layer does and how they fit together, with the terms Servlet API, servlet, dispatch and `DispatcherServlet`, and lists the alternatives to each layer. The versions are those of `01-monolith`: Spring Boot 4.2.0, Spring MVC 7.1.0 and Tomcat 11.0.27, which implements Servlet 6.1 of Jakarta EE 11.

## The layers

| Layer | What it is | In the project |
|---|---|---|
| Java platform | the language, the JVM and the standard library | Java |
| Jakarta EE | specifications of enterprise Java, such as Servlet, Persistence and Validation, implemented by other products | Servlet 6.1 |
| servlet container | a server that implements the Servlet specification: it accepts connections, parses HTTP and calls servlets and filters | Tomcat, embedded |
| Spring Framework and Spring MVC | the container of beans and the web framework on top of the Servlet API | `DispatcherServlet`, controllers |
| Spring Boot | auto-configuration, starters and the embedded server, so the application starts as a plain Java program | `spring-boot-starter-webmvc` |

Jakarta EE was called Java EE until it moved to the Eclipse Foundation; since Jakarta EE 9 its packages are named `jakarta.*` instead of `javax.*`, which is why the project imports `jakarta.servlet` and `jakarta.validation`.

## Servlet API

The Servlet API is the set of interfaces that the Servlet specification defines in the package `jakarta.servlet` and that a servlet container implements, so an application written against it runs in any container. Its main parts are described in the sections below:

- `Servlet`, the object that answers requests;
- `HttpServletRequest` and `HttpServletResponse`, the request with its path, headers, parameters and cookies, and the response with its status, headers and body;
- `Filter`, which a request passes before it reaches a servlet;
- `HttpSession`, the session of a user between requests, in which Spring Security keeps the user who is signed in, as described in [sessions-and-tokens.md](sessions-and-tokens.md);
- `DispatcherType`, the type of a dispatch.

Spring MVC and Spring Security are built on the Servlet API, so the code of the application rarely uses it directly; it appears where Spring passes it through, such as `DispatcherType` in the rules of access of `SecurityConfiguration`.

## Servlet

A servlet is a Java class that receives an HTTP request and writes the response. It implements `jakarta.servlet.Servlet`, in practice by extending `HttpServlet`:

```java
@WebServlet("/hello")
public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain");
        response.getWriter().write("Hello");
    }
}
```

A servlet knows nothing about the network: the container gives it an `HttpServletRequest` and an `HttpServletResponse`. The container creates one instance of each servlet and calls `init()` once, `service()` for every request, which passes the request to `doGet`, `doPost` and the other methods, and `destroy()` when it stops. One instance serves many requests at the same time in different threads, so a servlet keeps no data of a request in its fields.

## Servlet container

A servlet container, such as Tomcat, does everything except the logic of the application: it opens a port, accepts connections, parses HTTP, gives each request a thread, chooses the servlet by the path, and passes the request through the filters to that servlet. It also handles errors: when a servlet throws an exception or sets an error status, the container sends the request to the error page registered for it.

## Filter

A filter, `jakarta.servlet.Filter`, stands in front of a servlet: it may inspect or change the request and the response, or stop the request and answer itself. Filters form a chain, and each one passes the request to the next with `chain.doFilter(request, response)`. Spring Security is built of filters: its `FilterChainProxy` is registered as one filter of the container and runs the filters of the matching `SecurityFilterChain` inside it.

## Dispatch

A dispatch is one passing of a request to a servlet by the container. A request of a browser is dispatched at least once, and the container may dispatch it again inside the server; the type of each dispatch is an enum `jakarta.servlet.DispatcherType`, which a filter or a servlet reads with `request.getDispatcherType()`:

| Type | When |
|---|---|
| `REQUEST` | the request of the client, the first dispatch |
| `FORWARD` | the server passes the request to another resource with `RequestDispatcher.forward(...)` |
| `INCLUDE` | the server inserts the response of another resource with `RequestDispatcher.include(...)` |
| `ASYNC` | an asynchronous request continues in another thread |
| `ERROR` | the container sends a failed request to the error page |

The filters run on every dispatch that they are registered for, so a filter sees one request of a browser several times and can tell the passes apart by their type. The browser sees none of this: it sends one request and receives one response.

## DispatcherServlet

`DispatcherServlet` (`org.springframework.web.servlet`, in `spring-webmvc`) is the single servlet of Spring MVC, an implementation of the pattern Front Controller: one entry point receives every request and passes it to the right controller. The word "dispatcher" in its name means that it distributes the requests among the controllers; it is not the dispatch of the container, but the servlet that receives the dispatches. Spring Boot registers it in the embedded container at `/`, so every request reaches it, and the controllers of the application are plain classes that it calls:

1. a `HandlerMapping` finds the method for the path and the HTTP method;
2. a `HandlerAdapter` prepares the arguments — binds the fields of a form, validates them with `@Valid` — and calls the method;
3. a `HandlerExceptionResolver` handles an exception that the method throws, for example with an `@ExceptionHandler`, and leaves the rest to the container;
4. a `ViewResolver` turns the name of a view, such as `signup`, into a template, which is rendered with the model.

The details are in [spring-mvc-request-handling.md](spring-mvc-request-handling.md).

## The path of a request

```
browser → Tomcat → filters (Spring Security) → DispatcherServlet → controller
```

A failed request passes this path twice. An anonymous user sends `POST /signup`, and the controller throws an exception:

1. The `REQUEST` dispatch: Tomcat passes the request through the filters, Spring Security lets it through because `/signup` is open, `DispatcherServlet` calls the controller, and the exception leaves Spring MVC.
2. The `ERROR` dispatch: Tomcat sends the same request to `/error`, the error page that Spring Boot registers; the filters run again, Spring Security checks access again, `DispatcherServlet` calls `BasicErrorController`, and its page is the response to the original `POST /signup`.

How Spring Security decides on the second pass is described in [spring-security-defaults.md](spring-security-defaults.md).

## Spring Boot and the embedded server

A classic Java web application is a WAR file deployed into a server that runs separately. Spring Boot reverses this: the server is a library of the application, started from its `main` method, so the application is one executable JAR. `spring-boot-starter-webmvc` brings Spring MVC and embedded Tomcat, and Spring Boot registers `DispatcherServlet`, the filters such as that of Spring Security, and the error page without code of the application.

## Alternatives

Each layer has alternatives, and the project uses a standard abstraction wherever it exists, so that a replacement changes dependencies and settings rather than code.

- Servlet containers. Spring Boot 4 supports embedded Tomcat, the default, and Jetty, selected by replacing the starter. Undertow is no longer supported: "Spring Boot 4 requires a Servlet 6.1 baseline, with which Undertow is not yet compatible."
- The reactive stack. Spring WebFlux does not use the Servlet API: it runs on Reactor Netty by default, and its counterpart of `DispatcherServlet` is `DispatcherHandler`, with `WebFilter` in place of the filters. The project compares the two stacks in 75.
- Other frameworks. Jakarta EE application servers, such as WildFly, Open Liberty, Payara and GlassFish, implement the whole platform, with Jakarta REST in place of Spring MVC and CDI in place of the container of Spring. Quarkus, Micronaut and Helidon are frameworks that, like Spring Boot, start an embedded server from the application; they move much of the work of Spring from the start of the application to its build. Javalin and Vert.x are lighter libraries without a container of beans.

## Sources

- [Jakarta Servlet 6.1](https://jakarta.ee/specifications/servlet/6.1/), Jakarta EE specification
- [DispatcherServlet](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-servlet.html), Spring Framework reference
- [Embedded Web Servers](https://docs.spring.io/spring-boot/how-to/webserver.html), Spring Boot reference
- [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide), Spring Boot wiki
- [DispatcherHandler](https://docs.spring.io/spring-framework/reference/web/webflux/dispatcher-handler.html), Spring Framework reference
