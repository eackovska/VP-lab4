package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class MyRegistrationsController {

    private final RegistrationService registrationService;

    public MyRegistrationsController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/my-registrations")
    public String getMyRegistrations(HttpServletRequest request, Model model){
        String username = request.getRemoteUser();
        model.addAttribute("registrations", registrationService.findAllByUsername(username));
        return "myRegistrations";
    }

    @PostMapping("/my-registrations/{id}/cancel")
    public String cancelRegistration(@PathVariable Long id, HttpServletRequest request){
        registrationService.cancel(id,request.getRemoteUser());
        return "redirect:/my-registrations";
    }
}
