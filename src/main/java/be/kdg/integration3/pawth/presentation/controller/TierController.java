package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.presentation.viewmodel.TierForm;
import be.kdg.integration3.pawth.service.tier.TierService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;

@Slf4j
@Controller
@RequestMapping("/tiers")
public class TierController {

    private final TierService tierService;

    public TierController(TierService tierService) {
        this.tierService = tierService;
    }

    @GetMapping("/all")
    public String showAllTiers(Model model) {
        model.addAttribute("tiers", tierService.getAllTiers());
        return "tiers/all-tiers";
    }

    @GetMapping("/create")
    public String showCreateTierForm(Model model) {
        model.addAttribute("tierForm", new TierForm());
        return "tiers/create-tier";
    }

    @PostMapping("/create")
    public String createTier(@Valid @ModelAttribute("tierForm") TierForm tierForm,
                            BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("tierForm", tierForm);
            return "tiers/create-tier";
        }

        Long tierId = tierService.createTier(tierForm);
        log.info("Created new tier with id: {}", tierId);

        return "redirect:/tiers/all";
    }

    @GetMapping("/edit/{id}")
    public String showEditTierForm(@PathVariable("id") Long id, Model model) {
        TierForm tierForm = tierService.getTierAsForm(id);
        model.addAttribute("tierForm", tierForm);
        model.addAttribute("tierId", id);
        return "tiers/edit-tier";
    }

    @PostMapping("/edit/{id}")
    public String updateTier(@PathVariable("id") Long id,
                            @Valid @ModelAttribute("tierForm") TierForm tierForm,
                            BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("tierForm", tierForm);
            model.addAttribute("tierId", id);
            return "tiers/edit-tier";
        }

        tierService.updateTier(id, tierForm);
        log.info("Updated tier with id: {}", id);

        return "redirect:/tiers/all";
    }

    @PostMapping("/delete/{id}")
    public String deleteTier(@PathVariable("id") Long id) {
        tierService.deleteTier(id);
        log.info("Deleted tier with id: {}", id);

        return "redirect:/tiers/all";
    }

}
