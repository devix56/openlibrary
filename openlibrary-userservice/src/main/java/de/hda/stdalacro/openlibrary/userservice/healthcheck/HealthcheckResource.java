package de.hda.stdalacro.openlibrary.userservice.healthcheck;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("health")
public class HealthcheckResource {

    @GetMapping
    public String healthcheck() {
        return "OK";
    }
}
