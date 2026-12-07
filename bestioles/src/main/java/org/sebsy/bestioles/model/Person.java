package org.sebsy.bestioles.model;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

@Entity
public class Person {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String firstname;

	private String lastname;

	private Integer age;

	private String login;

	@JsonIgnore
	private String mdp;

	private boolean active = true;

	@ManyToMany
	private Set<Animal> animals = new HashSet<>();

	protected Person() {
	}

	public Person(String firstname, String lastname, Integer age, String login, String mdp) {
		this.firstname = firstname;
		this.lastname = lastname;
		this.age = age;
		this.login = login;
		this.mdp = mdp;
	}

	public Integer getId() {
		return id;
	}

	public String getFirstname() {
		return firstname;
	}

	public String getLastname() {
		return lastname;
	}

	public Integer getAge() {
		return age;
	}

	public String getLogin() {
		return login;
	}

	public String getMdp() {
		return mdp;
	}

	public boolean isActive() {
		return active;
	}

	public Set<Animal> getAnimals() {
		return animals;
	}

	@Override
	public String toString() {
		return "Person[" + id + ", " + firstname + " " + lastname + "]";
	}

}
