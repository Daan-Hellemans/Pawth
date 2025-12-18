package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.presentation.viewmodel.dogs.DogForm;
import be.kdg.integration3.pawth.presentation.viewmodel.dogs.DogPreferencesForm;
import be.kdg.integration3.pawth.presentation.viewmodel.dogs.FullDogForm;
import be.kdg.integration3.pawth.service.dog.DogService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Controller
@RequestMapping(value = {"/dog", "/dogs"})
@PawthTiersApplied
public class DogController {

    private final DogService dogService;

    public DogController(DogService dogService) {
        this.dogService = dogService;
    }

    @GetMapping(value = {"", "/all", "/all-dogs"})
    public String fetchDogs(Model model) {
        model.addAttribute("dogs", dogService.getCurrentUsersDogsSorted());
        return "dog/all-dogs";
    }

    @GetMapping("/{id}")
    @PreAuthorize("@dogSecurity.canAccessDog(#id)")
    public String fetchDog(@P("id") @PathVariable("id") Long id, Model model) {
        model.addAttribute("fullDog", dogService.getDogByIdWithPreferencesAsForm(id));
        model.addAttribute("dogId", id);
        model.addAttribute("avatars", dogService.getAvatarUrls());
        return "dog/profile";
    }

    @GetMapping(value = {"/add-new", "/add"})
    public String showDogForm(Model model) {
        model.addAttribute("avatars", dogService.getAvatarUrls());
        model.addAttribute("dog", new DogForm());
        return "dog/add-new";
    }

    @PostMapping(value = {"/add-new", "/add"})
    public String saveDog(@Valid @ModelAttribute("dog") DogForm form,
                          BindingResult result, Model model,
                          @RequestParam(value = "customAvatar", required = false) MultipartFile customAvatar) {
        if (result.hasErrors()) {
            model.addAttribute("avatars", dogService.getAvatarUrls());
            model.addAttribute("dog", form);
            return "dog/add-new";
        }
        Long id = dogService.addDog(form, customAvatar);
        return "redirect:/dog/" + id + "/preferences#main";
    }

    @GetMapping("/{id}/preferences")
    @PreAuthorize("@dogSecurity.canAccessDog(#id)")
    public String showPreferencesForm(@P("id") @PathVariable("id") Long id, Model model) {
        model.addAttribute("preferences", new DogPreferencesForm());
        model.addAttribute("dogId", id);
        model.addAttribute("dogName", dogService.getDogById(id).getName());
        return "dog/add-preferences";
    }

    @PostMapping("/{id}/preferences")
    @PreAuthorize("@dogSecurity.canAccessDog(#id)")
    public String savePreferences(@Valid @ModelAttribute("preferences") DogPreferencesForm form,
                                  BindingResult result, @P("id") @PathVariable("id") Long id, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("preferences", form);
            model.addAttribute("dogId", id);
            model.addAttribute("dogName", dogService.getDogById(id).getName());
            return "dog/add-preferences";
        }
        dogService.addPreferences(id, form);
        return "redirect:/dog/all-dogs";
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("@dogSecurity.canAccessDog(#id)")
    public String updateDog(@P("id") @PathVariable("id") Long id, @Valid @ModelAttribute("fullDog") FullDogForm form, BindingResult result, Model model) {
        if (result.hasErrors()) {
            FullDogForm current = dogService.getDogByIdWithPreferencesAsForm(id);
            form.setAvatarUrl(current.getAvatarUrl());
            model.addAttribute("avatars", dogService.getAvatarUrls());
            model.addAttribute("dogId", id);
            model.addAttribute("fullDog", form);
            return "dog/profile";
        }
        dogService.updateDog(id, form);
        return "redirect:/dog/" + id;
    }

    @PostMapping("/{id}/edit-avatar")
    @PreAuthorize("@dogSecurity.canAccessDog(#id)")
    public String updateDogAvatar(@P("id") @PathVariable("id") Long id,
                                  @RequestParam(value = "avatarUrl", required = false) String avatarUrl,
                                  @RequestParam(value = "customAvatar", required = false) MultipartFile customAvatar, Model model) {
        dogService.updateDogAvatar(id, avatarUrl, customAvatar);
        return "redirect:/dog/" + id;
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("@dogSecurity.canAccessDog(#id)")
    public String deleteDog(@P("id") @PathVariable("id") Long id) {
        dogService.removeDog(id);
        return "redirect:/dog/all-dogs";
    }

}
