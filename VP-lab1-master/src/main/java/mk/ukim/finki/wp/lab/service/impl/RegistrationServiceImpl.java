package mk.ukim.finki.wp.lab.service.impl;

import jakarta.transaction.Transactional;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final WorkshopRepository workshopRepository;

    public RegistrationServiceImpl(RegistrationRepository registrationRepository, WorkshopRepository workshopRepository) {
        this.registrationRepository = registrationRepository;
        this.workshopRepository = workshopRepository;
    }

    @Transactional
    @Override
    public Registration register(String workshopTitle, String participantName, String participantEmail, int numberOfSeats, String username) {
        if(workshopTitle == null || workshopTitle.isEmpty()
                || participantName == null || participantName.isEmpty()
                || participantEmail == null || participantEmail.isEmpty()
                || numberOfSeats < 1 ) {
            throw new IllegalArgumentException("Invalid input");
        }

        Workshop workshop = workshopRepository.findByTitle(workshopTitle).orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        if(registrationRepository.existsByUsernameAndWorkshop_Id(username, workshop.getId())){
            throw new IllegalArgumentException("Already registered for this workshop.");
        }
        if(numberOfSeats > workshop.getCapacity()) {
            throw new IllegalArgumentException("Not enough free seats");
        }

        workshop.setCapacity(workshop.getCapacity() - numberOfSeats);
        workshopRepository.save(workshop);
        Registration registration = new Registration(workshop, participantName, participantEmail, numberOfSeats);
        registration.setUsername(username);
        return registrationRepository.save(registration);
    }

    @Override
    public List<Registration> findAllByUsername(String username) {
        return registrationRepository.findAllByUsername(username);
    }

    @Transactional
    @Override
    public void cancel(Long registrationId, String username) {
        Registration registration = registrationRepository.findById(registrationId).orElseThrow(() -> new IllegalArgumentException("Registration not found."));
        if(!registration.getUsername().equals(username)){
            throw new AccessDeniedException("You cannot cancel another user's registration.");
        }
        Workshop workshop = registration.getWorkshop();
        workshop.setCapacity(workshop.getCapacity()+registration.getNumberOfSeats());
        workshopRepository.save(workshop);
        registrationRepository.delete(registration);
    }

    @Override
    public List<Registration> findAllByWorkshopId(Long workshopId) {
        return registrationRepository.findAllByWorkshop_Id(workshopId);
    }
}
