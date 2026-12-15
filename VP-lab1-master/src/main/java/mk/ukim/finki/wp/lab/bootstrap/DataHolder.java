package mk.ukim.finki.wp.lab.bootstrap;


import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataHolder {

    private final InstructorRepository instructorRepository;
    private final WorkshopRepository workshopRepository;

    public DataHolder(InstructorRepository instructorRepository, WorkshopRepository workshopRepository) {
        this.instructorRepository = instructorRepository;
        this.workshopRepository = workshopRepository;
    }

    @PostConstruct
    public void init() {
        if (instructorRepository.count() == 0) {
            Instructor ana = new Instructor("Ана", "Стојанова", "ana.stojanova@example.com", "Design & Marketing");
            ana.setUsername("ana.stojanova");
            instructorRepository.save(ana);

            Instructor marko = new Instructor("Марко", "Петровски", "marko.petrovski@example.com", "Data Science & Security");
            marko.setUsername("marko.petrovski");
            instructorRepository.save(marko);

            Instructor elena = new Instructor("Елена", "Јовановска", "elena.jovanovska@example.com", "Programming & DevOps");
            elena.setUsername("elena.jovanovska");
            instructorRepository.save(elena);
        }
        if (workshopRepository.count() == 0) {
            List<Instructor> instructors = instructorRepository.findAll();

            Instructor ana = instructors.stream()
                    .filter(i -> i.getEmail().equals("ana.stojanova@example.com"))
                    .findFirst().orElseThrow();

            Instructor marko = instructors.stream()
                    .filter(i -> i.getEmail().equals("marko.petrovski@example.com"))
                    .findFirst().orElseThrow();

            Instructor elena = instructors.stream()
                    .filter(i -> i.getEmail().equals("elena.jovanovska@example.com"))
                    .findFirst().orElseThrow();

            workshopRepository.save(new Workshop(
                    "Java Basics", "Programming", 1500, 20, elena));

            workshopRepository.save(new Workshop(
                    "Spring Boot", "Programming", 2500, 15, elena));

            workshopRepository.save(new Workshop(
                    "Web Design", "Design", 1800, 10, ana));

            workshopRepository.save(new Workshop(
                    "UI/UX Fundamentals", "Design", 2000, 12, ana));

            workshopRepository.save(new Workshop(
                    "Digital Marketing", "Marketing", 1200, 25, ana));

            workshopRepository.save(new Workshop(
                    "SEO Masterclass", "Marketing", 1700, 8, ana));

            workshopRepository.save(new Workshop(
                    "Data Analysis", "Data", 2200, 14, marko));

            workshopRepository.save(new Workshop(
                    "Machine Learning", "Data", 3000, 5, marko));

            workshopRepository.save(new Workshop(
                    "Docker & DevOps", "DevOps", 2700, 0, elena));

            workshopRepository.save(new Workshop(
                    "Cyber Security", "Security", 2900, 7, marko));
        }
    }
}

