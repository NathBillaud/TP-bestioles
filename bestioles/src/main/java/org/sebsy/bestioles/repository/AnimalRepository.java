package org.sebsy.bestioles.repository;

import java.util.Collection;
import java.util.List;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Sex;
import org.sebsy.bestioles.model.Species;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;

@RepositoryRestResource(path = "animaux", collectionResourceRel = "animaux", itemResourceRel = "animal")
public interface AnimalRepository extends JpaRepository<Animal, Integer> {

	List<Animal> findBySpecies(Species species);

	@RestResource(exported = false)
	List<Animal> findBySpeciesCommonName(String commonName);

	Slice<Animal> findBySpeciesCommonName(String commonName, Pageable pageable);

	List<Animal> findByColorIn(Collection<String> colors);

	long countBySex(Sex sex);

	@Query(value = "select * from animal where name like concat(:prefix, '%')", nativeQuery = true)
	List<Animal> findByNameStartingWithNative(@Param("prefix") String prefix);

	List<Animal> findBySexAndSpeciesCommonNameAndColorIsNotNull(Sex sex, String commonName);

	@Query("""
			select a from Animal a
			where a.sex = :sex and a.species.commonName = :commonName and a.color is not null
			""")
	List<Animal> findMaleWithKnownColorQuery(@Param("sex") Sex sex, @Param("commonName") String commonName);

	@Query("select a from Animal a where not exists (select p.id from Person p where a member of p.animals)")
	List<Animal> findWithoutOwner();

	@Query("select count(p) > 0 from Person p where :animal member of p.animals")
	boolean hasOwner(@Param("animal") Animal animal);

	@RestResource(exported = false)
	@Query("""
			select new org.sebsy.bestioles.repository.ParEspece(s.commonName, count(a))
			from Animal a join a.species s
			group by s.commonName
			order by count(a) desc, s.commonName
			""")
	List<ParEspece> compterParEspece();

	@RestResource(exported = false)
	@Modifying(clearAutomatically = true)
	@Query("update Animal a set a.color = :nouvelle where a.color = :ancienne")
	int recolorer(@Param("ancienne") String ancienne, @Param("nouvelle") String nouvelle);

	@EntityGraph(attributePaths = "species")
	List<Animal> findBySex(Sex sex);

}
