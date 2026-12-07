package org.sebsy.bestioles.service;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Sex;

public record AnimalDto(Integer id, String name, Sex sex, String color, String espece) {
    public static AnimalDto of(Animal animal) {
        return new AnimalDto(
                animal.getId(),
                animal.getName(),
                animal.getSex(),
                animal.getColor(),
                animal.getSpecies().getCommonName());
    }
}