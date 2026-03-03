package de.hda.stdalacro.openlibrary.userservice.mapper;

import de.hda.stdalacro.openlibrary.generated.model.CreateUserDTO;
import de.hda.stdalacro.openlibrary.generated.model.UserDTO;
import de.hda.stdalacro.openlibrary.userservice.entity.UserBE;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-02-23T18:07:37+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserBE mapToBE(CreateUserDTO createUserDTO) {
        if ( createUserDTO == null ) {
            return null;
        }

        UserBE.UserBEBuilder userBE = UserBE.builder();

        userBE.name( createUserDTO.getName() );
        userBE.email( createUserDTO.getEmail() );
        userBE.password( createUserDTO.getPassword() );

        return userBE.build();
    }

    @Override
    public UserDTO mapToDTO(UserBE userBE) {
        if ( userBE == null ) {
            return null;
        }

        UserDTO userDTO = new UserDTO();

        userDTO.setName( userBE.getName() );
        userDTO.setEmail( userBE.getEmail() );
        userDTO.setPassword( userBE.getPassword() );
        userDTO.setId( userBE.getId() );

        return userDTO;
    }
}
