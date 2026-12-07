package org.sebsy.bestioles.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

public class PersonRepositoryCustomImpl implements PersonRepositoryCustom {

	@PersistenceContext
	private EntityManager em;

	@Override
	public int desactiverSansAnimal() {
		return em.createQuery("update Person p set p.active = false where p.active = true and p.animals is empty")
				.executeUpdate();
	}

}
