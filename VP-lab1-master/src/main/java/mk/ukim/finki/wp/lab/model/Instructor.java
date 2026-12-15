package mk.ukim.finki.wp.lab.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Setter
@Getter
@NoArgsConstructor
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String surname;
    private String email;
    private String expertise;

    @OneToMany(mappedBy = "instructor")
    private List<Workshop> workshops = new ArrayList<>();

    public Instructor(String name, String surname, String email, String expertise) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.expertise = expertise;
    }

    @Column(unique = true)
    private String username;
}
