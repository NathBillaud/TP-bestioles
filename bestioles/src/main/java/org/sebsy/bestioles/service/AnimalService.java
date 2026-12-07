package org.sebsy.bestioles.service;

import java.util.List;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Species;
import org.sebsy.bestioles.repository.AnimalRepository;
import org.sebsy.bestioles.repository.SpeciesRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AnimalService {

    private final AnimalRepository animaux;
    private final SpeciesRepository especes;

    public AnimalService(AnimalRepository animaux, SpeciesRepository especes) {
        this.animaux = animaux;
        this.especes = especes;
    }

    public Page<AnimalDto> lister(Pageable pageable) {
        return animaux.findAll(pageable).map(AnimalDto::of);
    }

    public AnimalDto trouver(Integer id) {
        return AnimalDto.of(animalOuErreur(id));
    }

    public List<EspeceDto> especes() {
        return especes.findAllOrderedByCommonName().stream()
                .map(EspeceDto::of)
                .toList();
    }

    @Transactional
    public AnimalDto creer(AnimalForm form) {
        Species species = especes.getReferenceById(form.especeId());
        Animal animal = new Animal(form.name(), form.sex(), form.color(), species, null);
        return AnimalDto.of(animaux.save(animal));
    }

    @Transactional
    public AnimalDto modifier(Integer id, AnimalForm form) {
        Animal animal = animalOuErreur(id);
        Species species = especes.getReferenceById(form.especeId());
        animal.modifier(form.name(), form.sex(), form.color(), species);
        return AnimalDto.of(animal);
    }

    @Transactional
    public void supprimer(Integer id) {
        animaux.delete(animalOuErreur(id));
    }

    private Animal animalOuErreur(Integer id) {
        return animaux.findById(id)
                .orElseThrow(() -> new AnimalNotFoundException(id));
    }
}