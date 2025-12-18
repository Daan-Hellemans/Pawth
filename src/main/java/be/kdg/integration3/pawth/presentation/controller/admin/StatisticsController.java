package be.kdg.integration3.pawth.presentation.controller.admin;

import be.kdg.integration3.pawth.service.UserbaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class StatisticsController {

    private final UserbaseService userbaseService;

    @GetMapping("/statistics")
    public String listPending(Model model){
        model.addAttribute("usersRecords", userbaseService.getLatestUsersRecords());
        model.addAttribute("activityRecords", userbaseService.getLatestActivityRecords());
        return "admin/statistics";
    }

}