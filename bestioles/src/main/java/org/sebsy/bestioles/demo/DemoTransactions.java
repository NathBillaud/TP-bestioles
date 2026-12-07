package org.sebsy.bestioles.demo;

import org.sebsy.bestioles.repository.AnimalRepository;
import org.sebsy.bestioles.repository.RoleRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("transactions")
public class DemoTransactions implements ApplicationRunner {

    private final RoleRepository roles;
    private final ExperiencesTransactions experiences;
    private final AnimalRepository animaux;

    public DemoTransactions(RoleRepository roles, ExperiencesTransactions experiences, AnimalRepository animaux) {
        this.roles = roles;
        this.experiences = experiences;
        this.animaux = animaux;
    }

    @Override
    public void run(ApplicationArguments args) {
        compter("avant tout");

        try {
            roles.deleteByLabel("ROLE_ADMIN");
        } catch (Exception e) {
            System.out.println(">>> " + e.getMessage());
        }
        compter("après deleteBy");

        try {
            experiences.retirerEmployePuisEchouer();
        } catch (Exception e) {
            System.out.println(">>> " + e.getMessage());
        }
        compter("après retirerEmployePuisEchouer()");

        try {
            experiences.retirerUserPuisPlanter();
        } catch (Exception e) {
            System.out.println(">>> " + e.getMessage());
        }
        compter("après retirerUserPuisPlanter()");

        try {
            experiences.nettoyer();
        } catch (Exception e) {
            System.out.println(">>> " + e.getMessage());
        }
        compter("après nettoyer()");

        try {
            System.out.println("=== recolorer depuis le runner : " + animaux.recolorer("Tigré", "Rayé"));
        } catch (Exception e) {
            System.out.println(">>> " + e.getMessage());
        }

        try {
            System.out.println("=== rayerTigres() : " + experiences.rayerTigres());
        } catch (Exception e) {
            System.out.println(">>> " + e.getMessage());
        }
    }

    private void compter(String etape) {
        System.out.println("=== count " + etape + " : " + roles.count());
    }

}