package be.kdg.integration3.pawth.security;

import be.kdg.integration3.pawth.service.dog.DogService;
import be.kdg.integration3.pawth.service.users.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("dogSecurity")
@RequiredArgsConstructor
public class DogSecurity {

    private final DogService dogService;
    private final UserService userService;

    public boolean canAccessDog(Long id) {
        Long currentUserId = userService.getCurrentUser().getId();
        Long ownerId = dogService.getOwnerIdByDogId(id);
        return ownerId != null && ownerId.equals(currentUserId);
    }
}