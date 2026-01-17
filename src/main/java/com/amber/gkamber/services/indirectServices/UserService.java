package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.dto.CustomPageResponse;
import com.amber.gkamber.dto.EditUserRequest;
import com.amber.gkamber.dto.UserDetails;
import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.UserModel;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserService {

    UserModel getUserModelByUserId(Long userId) throws DataException;

    CustomPageResponse<UserDetails> getUsersByRoleAsCustomPageResponse(RoleEnum role, int pageNumber, int pageSize, boolean includeUserId);

    Page<UserModel> getUserModelsByRoleAsPage(RoleEnum role, int pageNumber, int pageSize);


    List<String> getFcmTokensOfUser(Long userId, int maxDevicesLimit) throws DataException;

    List<String> getFcmTokensOfUser(UserModel userModel, int maxDevicesLimit);

    UserDetails editUser(UserModel userModel, EditUserRequest editUserRequest) throws DataException;
}
