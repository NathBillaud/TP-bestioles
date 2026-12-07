package org.sebsy.bestioles.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.sebsy.bestioles.model.Sex;

public record AnimalForm(
        @NotBlank @Size(max = 50) String name,
        @NotNull Sex sex,
        @Size(max = 50) String color,
        @NotNull Integer especeId) {
}