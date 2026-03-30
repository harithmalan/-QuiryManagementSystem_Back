package com.geoedge.ims.service.mapper;

import com.geoedge.ims.domain.Client;
import com.geoedge.ims.domain.UserProfile;
import com.geoedge.ims.service.dto.ClientDTO;
import com.geoedge.ims.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link UserProfile} and its DTO {@link UserProfileDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserProfileMapper extends EntityMapper<UserProfileDTO, UserProfile> {
    @Mapping(target = "client", source = "client", qualifiedByName = "clientCompanyName")
    UserProfileDTO toDto(UserProfile s);

    @Named("clientCompanyName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "companyName", source = "companyName")
    ClientDTO toDtoClientCompanyName(Client client);
}
