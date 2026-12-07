package org.sebsy.bestioles.web;

import java.util.List;

import org.sebsy.bestioles.service.AnimalService;
import org.sebsy.bestioles.service.EspeceDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/especes")
public class EspeceController {

    private final AnimalService service;

    public EspeceController(AnimalService service) {
        this.service = service;
    }

    @GetMapping
    public List<EspeceDto> lister() {
        return service.especes();
    }
}