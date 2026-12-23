package ma.ens.educompetence.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
class NavigationAdvice {
    @ModelAttribute("connecte")
    boolean connecte(HttpServletRequest request) {
        return request.getUserPrincipal() != null;
    }

    @ModelAttribute("administrateur")
    boolean administrateur(HttpServletRequest request) {
        return request.isUserInRole("ADMIN");
    }
}
