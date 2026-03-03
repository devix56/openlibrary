package de.hda.stdalacro.openlibrary.userservice.mapper;

import de.hda.stdalacro.openlibrary.generated.model.CreateUserDTO;
import de.hda.stdalacro.openlibrary.generated.model.UserDTO;
import de.hda.stdalacro.openlibrary.userservice.entity.UserBE;
import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserBE mapToBE(@Nonnull final CreateUserDTO createUserDTO);

    UserDTO mapToDTO(@Nonnull final UserBE userBE);
}
