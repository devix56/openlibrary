package de.hda.stdalacro.openlibrary.core.boundary.rest;

import de.hda.stdalacro.openlibrary.core.control.UserBA;
import de.hda.stdalacro.openlibrary.generated.api.UsersApi;
import de.hda.stdalacro.openlibrary.generated.model.CreateUserDTO;
import de.hda.stdalacro.openlibrary.generated.model.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UsersResource implements UsersApi {

    private final UserBA userBA;

    @Override
    public ResponseEntity<UserDTO> createUser(CreateUserDTO dto) {
        final UserDTO createdUser = userBA.createUserWithRest(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }
}
