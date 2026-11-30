
package kz.careerboost.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {

    @GetMapping
    public Set<String> available() {
        return Set.of("CLASSIC", "MODERN");
    }
}
