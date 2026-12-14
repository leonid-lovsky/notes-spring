# 28 · Progressive Web App

Level: junior. Status: not started.

## Change

The application can be installed on a phone and on a computer, opens in a window of its own and shows a page of its own when there is no connection.

## Why

In 27 the application is only a page of the browser: it has no icon among the applications of the device, and without a connection the browser shows its own error.

## Tools

A web app manifest with icons and a service worker, both served next to the pages of Thymeleaf. A single-page application is not needed for either. The stage follows 27, because a browser installs an application only over HTTPS or from `localhost`.

The service worker keeps the style sheet, the scripts and the page shown without a connection. It does not keep the pages with notes: they would stay on the device after the user has signed out. Reading and editing notes without a connection comes in 52.

## Proof

- The browser offers to install the application, and the installed one opens in a window of its own.
- Without a connection the application shows its own page in the language of the user.
- After signing out no note is left in the cache of the browser.
