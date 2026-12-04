package org.sebsy.bestioles.demo;

import java.util.List;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Sex;
import org.sebsy.bestioles.model.Species;
import org.sebsy.bestioles.repository.AnimalRepository;
import org.sebsy.bestioles.repository.PersonRepository;
import org.sebsy.bestioles.repository.RoleRepository;
import org.sebsy.bestioles.repository.SpeciesRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("requetes")
public class DemoRequetes implements ApplicationRunner {


	private static final Logger log = LoggerFactory.getLogger(DemoRequetes.class);

	private final SpeciesRepository speciesRepository;
	private final AnimalRepository animalRepository;
	private final PersonRepository personRepository;
	private final RoleRepository roleRepository;

	public DemoRequetes(SpeciesRepository speciesRepository, AnimalRepository animalRepository,
			PersonRepository personRepository, RoleRepository roleRepository) {
		this.speciesRepository = speciesRepository;
		this.animalRepository = animalRepository;
		this.personRepository = personRepository;
		this.roleRepository = roleRepository;
	}

	@Override
	public void run(ApplicationArguments args) {
		log.debug("Début de la démo des requêtes");
		// Requêtes dérivées
		afficher("findFirstByCommonName(Chat)", speciesRepository.findFirstByCommonName("Chat"));
		afficher("findByLatinNameContainingIgnoreCase(LUPUS)",
				speciesRepository.findByLatinNameContainingIgnoreCase("LUPUS"));
		afficher("findByLastnameOrFirstname(Martin, Karim)",
				personRepository.findByLastnameOrFirstname("Martin", "Karim"));
		afficher("findByAgeGreaterThanEqual(30)", personRepository.findByAgeGreaterThanEqual(30));
		afficher("findByActiveTrue()", personRepository.findByActiveTrue());

		Species chat = speciesRepository.findFirstByCommonName("Chat").orElseThrow();
		afficher("findBySpecies(" + chat + ")", animalRepository.findBySpecies(chat));
		afficher("findBySpeciesCommonName(Lapin)", animalRepository.findBySpeciesCommonName("Lapin"));
		afficher("findByColorIn(Roux, Gris)", animalRepository.findByColorIn(List.of("Roux", "Gris")));
		afficher("countBySex(F)", animalRepository.countBySex(Sex.F));

		// @Query JPQL
		afficher("findAllOrderedByCommonName()", speciesRepository.findAllOrderedByCommonName());
		afficher("findByCommonNameLike(C%)", speciesRepository.findByCommonNameLike("C%"));
		afficher("findByAgeBetweenOrdered(25, 40)", personRepository.findByAgeBetweenOrdered(25, 40));

		// @Query native
		afficher("findByNameStartingWithNative(Ca)", animalRepository.findByNameStartingWithNative("Ca"));

		// Trois critères : dérivée puis @Query
		afficher("findBySexAndSpeciesCommonNameAndColorIsNotNull(M, Chien)",
				animalRepository.findBySexAndSpeciesCommonNameAndColorIsNotNull(Sex.M, "Chien"));
		afficher("findMaleWithKnownColorQuery(M, Chien)",
				animalRepository.findMaleWithKnownColorQuery(Sex.M, "Chien"));

		// Propriétaires
		Animal mia = animalRepository.findById(2).orElseThrow();
		afficher("findOwnersOf(" + mia + ")", personRepository.findOwnersOf(mia));
		afficher("findWithoutOwner()", animalRepository.findWithoutOwner());
		afficher("hasOwner(" + mia + ")", animalRepository.hasOwner(mia));
		log.debug("Fin de la démo des requêtes");
	}

	private void afficher(String appel, Object resultat) {
		log.debug("Appel terminé : {}", appel);
		log.debug("Résultat : {}", resultat);
		System.out.println(">>> " + appel + " = " + resultat);
	}

}
