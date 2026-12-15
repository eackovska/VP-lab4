package mk.ukim.finki.wp.lab.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Setter
@Getter
@NoArgsConstructor
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Workshop workshop;

    private String participantName;
    private String participantEmail;
    private int numberOfSeats;
    private String username;

    public Registration(Workshop workshop, String participantName, String participantEmail, int numberOfSeats) {
        this.workshop = workshop;
        this.participantName = participantName;
        this.participantEmail = participantEmail;
        this.numberOfSeats = numberOfSeats;
    }
}
