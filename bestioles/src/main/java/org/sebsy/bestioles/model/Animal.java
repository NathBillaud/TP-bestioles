package org.sebsy.bestioles.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;


@Entity
public class Animal {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String name;

	@Enumerated(EnumType.STRING)
	private Sex sex;

	private String color;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "species_id")
	private Species species;

	private LocalDate vaccine;

	public LocalDate getVaccine() {
    return vaccine;
	}

	protected Animal() {
	}

	public Animal(String name, Sex sex, String color, Species species, LocalDate vaccine) {
		this.name = name;
		this.sex = sex;
		this.color = color;
		this.species = species;
		this.vaccine = vaccine;
	}

	public Integer getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public Sex getSex() {
		return sex;
	}

	public String getColor() {
		return color;
	}

	public Species getSpecies() {
		return species;
	}

	@Override
	public String toString() {
		return "Animal[" + id + ", " + name + "]";
	}

	public void modifier(String name, Sex sex, String color, Species species) {
    this.name = name;
    this.sex = sex;
    this.color = color;
    this.species = species;
}

}
