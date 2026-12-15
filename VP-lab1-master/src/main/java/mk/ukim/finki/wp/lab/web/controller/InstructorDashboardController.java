package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class InstructorDashboardController {
    private final WorkshopService workshopService;
    private final RegistrationService registrationService;

    public InstructorDashboardController(WorkshopService workshopService, RegistrationService registrationService) {
        this.workshopService = workshopService;
        this.registrationService = registrationService;
    }

    @GetMapping("/my-workshops")
    public String getMyWorkshops(HttpServletRequest request, Model model) {
        String username = request.getRemoteUser();
        List<Workshop> workshops = workshopService.findAllByInstructorUsername(username);

        Map<Long, Integer> registrationCounts = new HashMap<Long, Integer>();
        Map<Long, Integer> reservedSeats = new HashMap<Long, Integer>();
        for(Workshop workshop : workshops){
            List<Registration> registrations = registrationService.findAllByWorkshopId(workshop.getId());

            registrationCounts.put(workshop.getId(), registrations.size());
            reservedSeats.put(workshop.getId(), registrations.stream().mapToInt(Registration::getNumberOfSeats).sum());
        }
        model.addAttribute("workshops", workshops);
        model.addAttribute("registrationCounts", registrationCounts);
        model.addAttribute("reservedSeats", reservedSeats);
        return "myWorkshops";
    }

    @GetMapping("/my-workshops/{id}/participants")
    public String getMyWorkshopsParticipants(@PathVariable Long id, HttpServletRequest request, Model model) {
        String username = request.getRemoteUser();
        if(!workshopService.canEdit(id,username,false)){
            throw new AccessDeniedException("You cannot view this workshop!");
        }
        Workshop workshop = workshopService.findById(id).orElseThrow(() -> new IllegalArgumentException("Workshop not found!"));
        List<Registration> registrations = registrationService.findAllByWorkshopId(workshop.getId());
        model.addAttribute("workshop", workshop);
        model.addAttribute("registrations", registrations);

        return "workshopParticipants";
    }
}
