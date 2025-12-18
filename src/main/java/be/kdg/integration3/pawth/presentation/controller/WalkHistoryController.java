package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.route.completed.RouteConditions;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.service.users.UserService;
import be.kdg.integration3.pawth.service.WalkHistoryService;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequestMapping("/history")
@PawthTiersApplied
public class WalkHistoryController {

    private final WalkHistoryService service;
    private final UserService userService;

    public WalkHistoryController(WalkHistoryService service, UserService userService) {
        this.service = service;
        this.userService = userService;
    }

    @GetMapping
    public String history(Model model) {
        User user = userService.getCurrentUser();
        List<WalkedRoute> walks = service.getWalkHistory(user.getId().intValue());

        String userTimezone = user.getPreferences().getTimezoneCode();

        Map<Long, String> formattedDates = walks.stream()
                .collect(Collectors.toMap(
                        WalkedRoute::getId,
                        walk -> service.formattedWalkDate(walk.getStartedAt(), userTimezone)
                ));

        model.addAttribute("walks", walks);
        model.addAttribute("walkDates", formattedDates);
        log.info("Showing walk history");
        return "history";
    }

    @GetMapping("/{id}")
    public String walkDetails(@PathVariable("id") int id, Model model) {

        WalkedRoute walk = service.getWalkById(id);

        if (walk.getConditions() == null) {
            walk.setConditions(RouteConditions.ACCEPTABLE);
        }
        if (walk.getNote() == null) {
            walk.setNote("");
        }
        model.addAttribute("walk", walk);
        if (walk.getIsSatisfied() == null) {
            walk.setIsSatisfied(false);
        }
        String userTimezone = userService.getCurrentUser()
                .getPreferences()
                .getTimezoneCode();

        String formattedDate = service.formattedWalkDate(walk.getStartedAt(), userTimezone);

        model.addAttribute("walk", walk);
        model.addAttribute("formattedDate", formattedDate);

        log.info("Showing walk details from history");
        return "walk-details";
    }

    @PostMapping(value = {"/{id}/edit-note", "/{id}/edit/note"})
    public String editWalkNote(@PathVariable("id") Long id, @RequestParam(name = "note", required = false) String note) {
        service.updateNote(id, note);
        return "redirect:/history/" + id;
    }

}