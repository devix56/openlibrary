package de.hda.stdalacro.openlibrary.userservice.boundary.rest;

import de.hda.stdalacro.openlibrary.generated.model.CreateUserDTO;
import de.hda.stdalacro.openlibrary.generated.model.UserDTO;
import de.hda.stdalacro.openlibrary.userservice.entity.UserBE;
import de.hda.stdalacro.openlibrary.userservice.entity.UserRepo;
import de.hda.stdalacro.openlibrary.userservice.mapper.UserMapper;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserServiceResource {

    private final UserRepo userRepo;
    private final UserMapper userMapper;

    @PostMapping
    public UserDTO createUser(@RequestBody @Nonnull final CreateUserDTO createUserDTO) {
        log.info("Received request to create user");
        final UserBE createdUser = userRepo.save(userMapper.mapToBE(createUserDTO));
        return userMapper.mapToDTO(createdUser);
    }
}
