package com.BankingApplication.mapper;

import com.BankingApplication.dto.UserResponse;
import com.BankingApplication.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
}
