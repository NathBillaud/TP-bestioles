package org.sebsy.bestioles.demo;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Person;
import org.sebsy.bestioles.model.Sex;
import org.sebsy.bestioles.repository.AnimalRepository;
import org.sebsy.bestioles.repository.PersonRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
@Profile("pages")
public class DemoPages implements ApplicationRunner {

	private final PersonRepository personRepository;
	private final AnimalRepository animalRepository;

	public DemoPages(PersonRepository personRepository, AnimalRepository animalRepository) {
		this.personRepository = personRepository;
		this.animalRepository = animalRepository;
	}

	@Override
	public void run(ApplicationArguments args) {
		etape(1, "findByAgeLessThan(40), page 0, 2 par page, tri firstname");
		Page<Person> moinsDe40 = personRepository.findByAgeLessThan(40, PageRequest.of(0, 2, Sort.by("firstname")));
		afficherPage(moinsDe40);

		etape(2, "findByAgeLessThan(60), page 0, 10 par page, tri firstname");
		Page<Person> moinsDe60 = personRepository.findByAgeLessThan(60, PageRequest.of(0, 10, Sort.by("firstname")));
		afficherPage(moinsDe60);

		etape(3, "findAll(page 1, 2 par page, tri name)");
		Page<Animal> animaux = animalRepository.findAll(PageRequest.of(1, 2, Sort.by("name")));
		afficherPage(animaux);

		etape(4, "findBySpeciesCommonName(Chat), page 0, 2 par page -> Slice");
		Slice<Animal> chats = animalRepository.findBySpeciesCommonName("Chat", PageRequest.of(0, 2));
		System.out.println("    résultat : " + chats.getContent() + ", hasNext : " + chats.hasNext());

		etape(7, "findByActiveTrue(), projection NomComplet");
		personRepository.findByActiveTrue()
				.forEach(p -> System.out.println("    " + p.getFirstname() + " " + p.getLastname()));

		etape(8, "compterParEspece(), record ParEspece");
		animalRepository.compterParEspece().forEach(e -> System.out.println("    " + e));

		etape(10, "findBySpeciesCommonName(Lapin), List, nom et espèce de chaque lapin");
		for (Animal lapin : animalRepository.findBySpeciesCommonName("Lapin")) {
			System.out.print("    " + lapin.getName() + " · ");
			try {
				System.out.println(lapin.getSpecies().getCommonName());
			} catch (RuntimeException e) {
				System.out.println("exception : " + e.getClass().getName() + " : " + e.getMessage());
			}
		}

		etape(11, "findBySex(M) avec @EntityGraph(species), nom et espèce");
		for (Animal male : animalRepository.findBySex(Sex.M)) {
			System.out.println("    " + male.getName() + " · " + male.getSpecies().getCommonName());
		}
	}

	private static void etape(int numero, String appel) {
		System.out.println(">>> étape " + numero + " · " + appel);
	}

	private static void afficherPage(Page<?> page) {
		System.out.println("    résultat : " + page.getContent() + ", pages : " + page.getTotalPages()
				+ ", total : " + page.getTotalElements());
	}

}
