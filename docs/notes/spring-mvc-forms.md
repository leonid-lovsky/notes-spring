# Forms in Spring MVC

A page with a form is served by a controller of Spring MVC and rendered by Thymeleaf. This note describes how the data of a request reaches the template, how a message survives the redirect after a form is submitted, and what a form needs once Spring Security protects it. The decisions stay in the stage `README.md` files.

## The model of the view

A method of a `@Controller` that returns a `String` returns the name of a view rather than the body of the response. Spring Boot configures a `ThymeleafViewResolver` with the prefix `classpath:/templates/` and the suffix `.html`, so `"signup"` becomes `templates/signup.html`. A `@RestController`, which adds `@ResponseBody`, writes the returned string into the body instead.

The data for the template is the model of the view: a map from names to values that lives for one request. A controller adds to it through a `Model` parameter, and the template reads the values by name, such as `${message}`. This model is unrelated to the model of the domain, such as `User` and `Note`, so the documentation of the project names it the model of the view.

Objects of the current request, such as `Model`, `RedirectAttributes`, `HttpSession` or `Authentication`, are parameters of the method rather than fields of the controller: a controller is a singleton shared by every request, and Spring MVC resolves each parameter for the current request through a `HandlerMethodArgumentResolver`.

## Post/Redirect/Get

A method that handles a submitted form answers with a redirect, `redirect:/signup`, instead of rendering a page. The browser then loads the page with `GET`, so reloading it repeats the safe `GET` rather than submitting the form again. The redirect is a new request, and the model of the first one does not reach it. The pattern, described by Michael Jouravlev in "Redirect After Post" (2004), covers a successful submission only: a rejected form changes nothing, so it is rendered again in the answer to the `POST`, with the error and the typed values in the model of the view, and submitting it again does no harm.

`RedirectAttributes`, an extension of `Model`, holds what passes through the redirect. It is used only when the method returns `redirect:`, and it offers two ways:

| Method | Where the value goes | How long it lives |
|---|---|---|
| `addAttribute` | into the URL, as a query parameter or a URI template variable such as `{id}` | as long as the URL |
| `addFlashAttribute` | into a `FlashMap` in the `HttpSession` | until the next request |

A query parameter is read in a template as `${param.message[0]}`, because a parameter may have several values. It stays in the address, in bookmarks and in the history, it is shown again on every reload, and anyone can open the page with a text of their own in it, so it suits data that belongs in the address, such as an identifier, rather than a message about a result.

## Flash attributes

A flash attribute travels through the session:

1. `DispatcherServlet` creates an empty output `FlashMap` for the request that submits the form.
2. When the method returns `redirect:`, `RequestMappingHandlerAdapter` moves the flash attributes of `RedirectAttributes` into the output `FlashMap`.
3. `RedirectView` marks the `FlashMap` with the target path and saves it through the `FlashMapManager`; the default `SessionFlashMapManager` keeps it in the `HttpSession` for 180 seconds.
4. On the following `GET`, `DispatcherServlet` asks the `FlashMapManager` for the `FlashMap` that matches the request, removes it from the session and exposes it as the input `FlashMap`.
5. `RequestMappingHandlerAdapter` copies the input `FlashMap` into the model of the view, so the template reads `${message}` without code in the controller, and a reload no longer shows it.

IntelliJ IDEA infers the variables of a template from the controller methods that return its name, so it does not see a flash attribute and reports `Cannot resolve`. The template declares such a variable with a hint in a parser-level comment, which Thymeleaf removes from the page, and names its type in full: `<!--/*@thymesVar id="message" type="java.lang.String"*/-->`. The hint is a declaration rather than a check, so its type is kept equal to the type that the controller puts into the flash attribute.

The session is kept in the memory of one process, so a flash attribute is lost when the `GET` reaches another instance; Spring Session in 28 moves the session to Redis.

A servlet container that does not yet know whether the browser accepts cookies writes the session identifier into the address of the redirect, as `;jsessionid=…`. Spring Security prevents this by default (`enableSessionUrlRewriting` is `false`), because an identifier in the address leaks to logs and other sites.

## Forms and CSRF

Spring Security turns on protection against cross-site request forgery by default: a request that changes state, such as `POST`, must carry a token bound to the session, which another site cannot read, or it is rejected with `403 Forbidden`.

A form declares its target with `th:action="@{/signup}"` rather than a plain `action`. Spring Security registers a `CsrfRequestDataValueProcessor`, and Thymeleaf calls it while it processes `th:action`, so it adds the hidden field `_csrf` with the token to the form by itself; a plain `action` is left as it is, and the form is rejected. The link expression `@{...}` also adds the context path of the application.
