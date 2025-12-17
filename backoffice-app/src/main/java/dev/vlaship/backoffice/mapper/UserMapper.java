package dev.vlaship.backoffice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import dev.vlaship.backoffice.dto.LoginRequest;
import dev.vlaship.backoffice.dto.LoginResponse;
import dev.vlaship.backoffice.dto.SignupRequest;
import dev.vlaship.backoffice.model.User;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {

    @Mapping(source = "username", target = "name")
    @Mapping(source = "password", target = "password")
    User convert(LoginRequest req);

    @Mapping(source = "username", target = "name")
    @Mapping(source = "password", target = "password")
    User convert(SignupRequest req);

    @Mapping(source = "token", target = "token")
    LoginResponse convert(String token);
}
