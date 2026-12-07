package org.sebsy.bestioles.demo;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.repository.AnimalRepository;
import org.sebsy.bestioles.repository.PersonRepository;
import org.sebsy.bestioles.service.AdoptionService;
import org.sebsy.bestioles.service.RefugeService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("adoption")
public class DemoAdoption implements ApplicationRunner {

    private final RefugeService refuge;
    private final AdoptionService adoption;
    private final PersonRepository personnes;
    private final AnimalRepository animaux;

    public DemoAdoption(RefugeService refuge, AdoptionService adoption, PersonRepository personnes,
            AnimalRepository animaux) {
        this.refuge = refuge;
        this.adoption = adoption;
        this.personnes = personnes;
        this.animaux = animaux;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println(">>> desactiverSansAnimal() : " + refuge.desactiverSansAnimal());

        personnes.findByActiveTrue()
                .forEach(p -> System.out.println(">>> actif : " + p.getFirstname()));

        adoption.adopter(1, 3);

        Animal animal = animaux.findById(3).orElseThrow();
        personnes.findOwnersOf(animal)
                .forEach(p -> System.out.println(">>> propriétaire de " + animal.getName() + " : " + p.getFirstname()));
    }

}
