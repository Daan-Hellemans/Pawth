package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.GoalType;
import be.kdg.integration3.pawth.domain.route.completed.StepType;
import be.kdg.integration3.pawth.presentation.viewmodel.DogForm;
import be.kdg.integration3.pawth.presentation.viewmodel.DogPreferencesForm;
import be.kdg.integration3.pawth.service.DogService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Controller
@RequestMapping("/dog")
public class DogController {

    private final DogService dogService;

    public DogController(DogService dogService) {
        this.dogService = dogService;
    }

    @GetMapping("/all-dogs")
    public String fetchDogs(Model model) {
        model.addAttribute("dogs", dogService.getCurrentUsersDogs());
        return "dog/all-dogs";
    }

    @GetMapping("/{id}")
    public String fetchDog(@PathVariable("id") Long id, Model model) {
        model.addAttribute("dog", dogService.getDogById(id));
        return "dog/profile";
    }

    @GetMapping("/add-new")
    public String showDogForm(Model model) {
        model.addAttribute("avatars", dogService.getAvatarUrls());
        model.addAttribute("dog", new DogForm());
        return "dog/add-new";
    }

    @PostMapping("/add-new")
    public String saveDog(@Valid @ModelAttribute("dog") DogForm form,
                          BindingResult result, Model model,
                          @RequestParam(value = "customAvatar", required = false) MultipartFile customAvatar) {
        if (result.hasErrors()) {
            model.addAttribute("avatars", dogService.getAvatarUrls());
            model.addAttribute("dog", form);
            return "dog/add-new";
        }
        Long id = dogService.addDog(form, customAvatar);
        return "redirect:/dog/" + id + "/preferences";
    }

    @GetMapping("/{id}/preferences")
    public String showPreferencesForm(@PathVariable("id") Long id, Model model) {
        DogPreferencesForm form = new DogPreferencesForm();
        form.setMaxDistance(0);
        form.setMaxDuration(0);
        model.addAttribute("preferences", form);
        model.addAttribute("stepTypes", StepType.values());
        model.addAttribute("goalTypes", GoalType.values());
        model.addAttribute("dogId", id);
        return "dog/add-preferences";
    }

    @PostMapping("/{id}/preferences")
    public String savePreferences(@Valid @ModelAttribute("preferences") DogPreferencesForm form,
                                  @PathVariable("id") Long id, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("preferences", form);
            model.addAttribute("stepTypes", StepType.values());
            model.addAttribute("goalTypes", GoalType.values());
            model.addAttribute("dogId", id);
            return "dog/add-preferences";
        }
        dogService.addPreferences(id, form);
        return "redirect:/dog/all-dogs";
    }

    @GetMapping("/{id}/edit")
    public String showEditDogForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("avatars", dogService.getAvatarUrls());
        model.addAttribute("dog", dogService.getDogById(id));
        return "dog/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateDog(@PathVariable("id") Long id, Model model, @Valid @ModelAttribute DogForm form, BindingResult result) {
        if (result.hasErrors())
            return "dog/edit";
        dogService.updateDog(id, form);
        return "redirect:/dog/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteDog(@PathVariable("id") Long id) {
        dogService.removeDog(id);
        return "redirect:/dog/all-dogs";
    }

}
