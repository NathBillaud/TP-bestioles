package org.sebsy.bestioles.web;

import java.net.URI;

import jakarta.validation.Valid;
import org.sebsy.bestioles.service.AnimalDto;
import org.sebsy.bestioles.service.AnimalForm;
import org.sebsy.bestioles.service.AnimalService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/animaux")
public class AnimalController {

    private final AnimalService service;

    public AnimalController(AnimalService service) {
        this.service = service;
    }

    @GetMapping
    public Page<AnimalDto> lister(@PageableDefault(sort = "name") Pageable pageable) {
        return service.lister(pageable);
    }

    @GetMapping("/{id}")
    public AnimalDto trouver(@PathVariable Integer id) {
        return service.trouver(id);
    }

    @PostMapping
    public ResponseEntity<AnimalDto> creer(@Valid @RequestBody AnimalForm form) {
        AnimalDto animal = service.creer(form);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(animal.id())
                .toUri();
        return ResponseEntity.created(location).body(animal);
    }

    @PutMapping("/{id}")
    public AnimalDto modifier(@PathVariable Integer id, @Valid @RequestBody AnimalForm form) {
        return service.modifier(id, form);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Integer id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}