package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.CustomPageResponse;
import com.amber.gkamber.dto.EditUserRequest;
import com.amber.gkamber.dto.ExceptionAndLogMessage;
import com.amber.gkamber.dto.UserDetails;
import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.AuthTokenModel;
import com.amber.gkamber.models.UserModel;
import com.amber.gkamber.repository.UserRepository;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;


    @Override
    @Transactional(readOnly = true)
    public UserModel getUserModelByUserId(Long userId) throws DataException {
        return userRepository.findByIdAndDeleteFlagFalse(userId)
                .orElseThrow(()->new DataException(GeneralConstants.ERROR, "User not Found", HttpStatus.BAD_REQUEST));
    }



    @Override
    public CustomPageResponse<UserDetails> getUsersByRoleAsCustomPageResponse(RoleEnum role, int pageNumber, int pageSize, boolean includeUserId) {

        Page<UserModel> pageOfUserModels = getUserModelsByRolePaged(role, pageNumber, pageSize);

        return CustomPageResponse.fromPage(pageOfUserModels, userModel -> mapUserModelToUserDetails(userModel, includeUserId));
    }

    @Override
    public Page<UserModel> getUserModelsByRoleAsPage(RoleEnum role, int pageNumber, int pageSize) {
        return getUserModelsByRolePaged(role, pageNumber, pageSize);
    }

    @Override
    public List<String> getFcmTokensOfUser(Long userId, int maxDevicesLimit) throws DataException {
        UserModel user = getUserModelByUserId(userId);
        return user.getAuthTokenModels().stream().sorted(Comparator.comparing(AuthTokenModel::getIssuedAt).reversed())
                .limit(maxDevicesLimit).map(AuthTokenModel::getDeviceFcmToken).toList();
    }

    @Override
    public List<String> getFcmTokensOfUser(UserModel userModel, int maxDevicesLimit) {
        return userModel.getAuthTokenModels().stream().sorted(Comparator.comparing(AuthTokenModel::getIssuedAt).reversed())
                .limit(maxDevicesLimit).map(AuthTokenModel::getDeviceFcmToken).toList();
    }

    @Override
    public UserDetails editUser(UserModel userModel, EditUserRequest editUserRequest) throws DataException {

        editUserRequest.validate(ExceptionAndLogMessage.builder()
                .exceptionMessage("Invalid input")
                .logMessage("invalid input in editUserRequest, please check all fields")
                .build());

        if(!NullEmptyUtils.isNullOrEmpty(editUserRequest.getUserName()))
            userModel.setUserName(editUserRequest.getUserName());
        if(!NullEmptyUtils.isNullOrEmpty(editUserRequest.getAddress()))
            userModel.setUserName(editUserRequest.getAddress());
        if(!NullEmptyUtils.isNullOrEmpty(editUserRequest.getPhone()))
            userModel.setUserName(editUserRequest.getPhone());

        userModel = save(userModel);

        return mapUserModelToUserDetails(userModel, false);

    }

    private UserDetails mapUserModelToUserDetails(UserModel userModel, boolean includeUserId) {

        return UserDetails.builder()
                .userId(includeUserId ? userModel.getId() : null)
                .name(userModel.getUserName())
                .email(userModel.getEmail())
                .phone(userModel.getPhone())
                .address(userModel.getAddress())
                .role(userModel.getRoleModel().getRoleName())
                .build();
    }

    private UserModel save(UserModel userModel){
        return userRepository.save(userModel);
    }

    @Transactional(readOnly = true)
    private Page<UserModel> getUserModelsByRolePaged(RoleEnum role, int pageNumber, int pageSize) {

        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by("createdAt").descending());

        return userRepository.findByRoleModel_RoleName(role, pageRequest);
    }

}
