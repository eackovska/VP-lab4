package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Controller
public class WorkshopController {
    private final WorkshopService workshopService;
    private final InstructorService instructorService;

    public WorkshopController(WorkshopService workshopService, InstructorService instructorService) {
        this.workshopService = workshopService;
        this.instructorService = instructorService;
    }

    @GetMapping("/")
    public String redirectToWorkshops(){
        return "redirect:/workshops";
    }

    @GetMapping("/workshops")
    public String getWorkshopsPage(@RequestParam(required = false) String text,
                                   @RequestParam(required = false) Double maxPrice,
                                   @RequestParam (required = false) Long instructorId,
                                   @RequestParam(required = false) String errorMessage,
                                   HttpServletRequest request,
                                   Model model){
        if (text != null && text.isBlank()){
            text = null;
        }
        List<Workshop> workshops;
        if(instructorId != null){
            workshops = workshopService.findAllByInstructor(instructorId);
        }
        else if (text !=null || maxPrice != null){
            workshops = workshopService.search(text,maxPrice);
        }else{
            workshops = workshopService.listAll();
        }

        if(errorMessage != null){
            model.addAttribute("errorMessage", errorMessage);
        }
        model.addAttribute("workshops", workshops);
        model.addAttribute("text", text);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("instructorId", instructorId);
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("currentUsername",request.getRemoteUser());

        return "listWorkshops";
    }

    @PostMapping("/workshops/add")
    public String saveWorkshop(@RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam(required = false) Long instructorId,
                               HttpServletRequest request){
        if(request.isUserInRole("INSTRUCTOR")){
            instructorId = instructorService.findByUsername(request.getRemoteUser())
                    .orElseThrow(() -> new AccessDeniedException("Instructor not found!"))
                    .getId();
        }
        try{
            workshopService.create(title,category,price,capacity,instructorId);
            return "redirect:/workshops";

        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage="+ URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/workshops/edit/{workshopId}")
    public String editWorkshop(@PathVariable Long workshopId,
                               @RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam(required = false) Long instructorId,
                               HttpServletRequest request){
        if(!workshopService.canEdit(
                workshopId,
                request.getRemoteUser(),
                request.isUserInRole("ADMIN"))){
            throw new AccessDeniedException("You are not allowed to edit this workshop");
        }

        if(request.isUserInRole("INSTRUCTOR")){
            instructorId = instructorService.findByUsername(request.getRemoteUser())
                    .orElseThrow(() -> new AccessDeniedException("Instructor not found!"))
                    .getId();
        }
        try{
            workshopService.update(workshopId,title,category,price,capacity,instructorId);
            return "redirect:/workshops";

        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage="+ URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/workshops/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id){
        workshopService.deleteById(id);
        return "redirect:/workshops";

    }
    @GetMapping("/workshops/workshop-form")
    public String getAddWorkshopPage(Model model, HttpServletRequest request) {
        System.out.println("GET WORKSHOP FORM METHOD CALLED");
        if(request.isUserInRole("ADMIN")) {
            model.addAttribute("instructors", instructorService.findAll());
        } else if(request.isUserInRole("INSTRUCTOR")){
            Instructor instructor = instructorService.findByUsername(request.getRemoteUser())
                    .orElseThrow(() -> new AccessDeniedException("Instructor not found!"));
            model.addAttribute("instructor", instructor);
        }
        System.out.println("USERNAME: " + request.getRemoteUser());
        System.out.println("INSTRUCTOR: " + model.getAttribute("instructor"));
        return "workshop-form";
    }

    @GetMapping("/workshops/workshop-form/{id}")
    public String getEditWorkshopForm(@PathVariable Long id, Model model, HttpServletRequest request) {
        if(!workshopService.canEdit(id,request.getRemoteUser(),request.isUserInRole("ADMIN"))){
            throw new AccessDeniedException("You are not allowed to edit this workshop");
        }
        Optional<Workshop> workshop = workshopService.findById(id);
        if (workshop.isEmpty()) {
            return "redirect:/workshops?errorMessage=WorkshopNotFound";
        }
        model.addAttribute("workshop", workshop.get());
        if(request.isUserInRole("ADMIN")) {
            model.addAttribute("instructors", instructorService.findAll());
        } else if(request.isUserInRole("INSTRUCTOR")){
            Instructor instructor = instructorService.findByUsername(request.getRemoteUser())
                    .orElseThrow(() -> new AccessDeniedException("Instructor not found!"));
            model.addAttribute("instructor", instructor);
        }
        return "workshop-form";
    }


}
