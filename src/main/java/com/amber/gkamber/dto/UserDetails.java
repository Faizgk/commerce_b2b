package com.amber.gkamber.dto;

import com.amber.gkamber.enums.RoleEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserDetails {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Long userId;
    String name;
    String email;
    String phone;
    String address;
    RoleEnum role;
}
