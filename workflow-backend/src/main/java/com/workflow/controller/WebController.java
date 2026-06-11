package com.workflow.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class WebController {

    @RequestMapping(value = {
        "",
        "/",
        "/{path:[^\\.]*}",
        "/**/{path:[^\\.]*}"
    })
    public String forward(HttpServletRequest request) {
        String uri = request.getRequestURI();
        // Evitar interceptar peticiones destinadas a la API
        if (uri.startsWith("/api")) {
            return "forward:/api-not-found";
        }
        return "forward:/index.html";
    }
}
