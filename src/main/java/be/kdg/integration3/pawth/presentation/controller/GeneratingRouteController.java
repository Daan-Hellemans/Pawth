package be.kdg.integration3.pawth.presentation.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
@RequestMapping("/generatingRoute")
public class GeneratingRouteController {
    @GetMapping
    public String generatingRoute(){
        return "generatingRoute";
    }
}
