package org.sebsy.bestioles.demo;

import org.sebsy.bestioles.repository.AnimalRepository;
import org.sebsy.bestioles.repository.RoleRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("transactions")
public class ExperiencesTransactions {

    private final RoleRepository roles;
    private final AnimalRepository animaux;

    public ExperiencesTransactions(RoleRepository roles, AnimalRepository animaux) {
        this.roles = roles;
        this.animaux = animaux;
    }

    @Transactional
    public void retirerEmployePuisEchouer() throws Exception {
        roles.deleteByLabel("ROLE_EMPLOYE");
        throw new Exception("contrôle échoué");
    }

    @Transactional
    public void retirerUserPuisPlanter() {
        roles.deleteByLabel("ROLE_USER");
        throw new IllegalStateException("contrôle échoué");
    }

    @Transactional
    public void nettoyer() {
        retirerAdmin();
    }

    @Transactional
    public void retirerAdmin() {
        roles.deleteByLabel("ROLE_ADMIN");
    }

    @Transactional
    public int rayerTigres() {
        return animaux.recolorer("Tigré", "Rayé");
    }

}