package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.dto.UpdateFcmTokenRequest;
import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.enums.TokenType;
import com.amber.gkamber.models.AuthTokenModel;
import com.amber.gkamber.models.RoleModel;
import com.amber.gkamber.repository.AuthTokenRepository;
import com.amber.gkamber.repository.RoleRepository;
import com.amber.gkamber.repository.UserRepository;
import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.RegisterUserRequest;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.UserModel;
import com.amber.gkamber.utils.JWTUtil;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserAuthServiceImpl implements UserAuthService{

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuthTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTUtil jwtUtil;

    @Value("${jwt.refresh.expiration}")
    long refreshTokenExpireMs;

    @Value("${jwt.expiration}")
    long accessTokenExpireMs;

    private static void validateUserAccess(UserModel loggedInUser, String logMessageIfInvalid) throws DataException {

        NullEmptyUtils.throwExceptionIfAnyNullOrEmpty("null user not allowed", loggedInUser);

        if (!Arrays.asList(RoleEnum.VENDOR, RoleEnum.AFFILIATE, RoleEnum.ADMIN).contains(loggedInUser.getRoleModel().getRoleName())){
            log.warn(logMessageIfInvalid);
            throw new DataException(GeneralConstants.ERROR, GeneralConstants.ACCESS_DENIED, HttpStatus.BAD_REQUEST);
        }
    }


    @Override
    public Optional<UserModel> getUser(Long userId){

        return userRepository.findById(userId);

    }

    @Override
    public String registerUser(RegisterUserRequest request) throws DataException {

        request.validateInputs();

        if (userRepository.existsByPhoneAndDeleteFlagFalse(request.getPhone()) || userRepository.existsByEmailAndDeleteFlagFalse(request.getEmail())) {
            throw new DataException(GeneralConstants.ERROR, "phone/email already registered", HttpStatus.BAD_REQUEST);
        }
        if(request.getRole().equals(RoleEnum.ADMIN) && userRepository.countByRoleModel_RoleNameAndDeleteFlagFalse(RoleEnum.ADMIN)>=2){
            log.error("Admin registration attempted but an admin already exists");
            throw new DataException(GeneralConstants.ERROR, "Invalid user role", HttpStatus.BAD_REQUEST);
        }
        if(request.getRole().equals(RoleEnum.VENDOR) && NullEmptyUtils.isNullOrEmpty(request.getAddress())){
            throw new DataException(GeneralConstants.EXCEPTION, "Vendors must specify address", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        UserModel user = new UserModel();
        user.setUserName(request.getUserName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setDeleteFlag(false);

        Optional<RoleModel> roleModelOpt = roleRepository.findByRoleName(request.getRole());
        RoleModel roleModel = roleModelOpt.orElseThrow(()-> new DataException(GeneralConstants.ERROR, "role not found", HttpStatus.INTERNAL_SERVER_ERROR));
        user.setRoleModel(roleModel);

        userRepository.save(user);

        return roleModel.getRoleName().toString().toLowerCase() + " registered successfully";

    }
    @Override
    public Map<String, String> authenticateUser(String deviceInfo, String email, String rawPassword) throws DataException {

            Optional<UserModel> userOpt = userRepository.findByEmailAndDeleteFlagFalse(email);

            if (userOpt.isEmpty()) {
                throw new DataException(GeneralConstants.EXCEPTION, "Invalid credentials", HttpStatus.UNAUTHORIZED);
            }

            UserModel user = userOpt.get();

            if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
                throw new DataException(GeneralConstants.EXCEPTION, "Invalid credentials", HttpStatus.UNAUTHORIZED);
            }

            //revoke all the other tokens for the same device
            //do note : JWTs are stateless and hence will still be usable until it expires with time. this revoke is not valid unless a middleware mechanism to check blacklisted tokens is implemented
            List<AuthTokenModel> authTokenModelList = tokenRepository.findByUser_IdAndDeviceFcmTokenAndRevokedFalse(user.getId(), deviceInfo);

            authTokenModelList.parallelStream().forEach(authTokenModel -> authTokenModel.setRevoked(true));

            tokenRepository.saveAll(authTokenModelList);


            //generate new access token
            String accessToken = jwtUtil.generateToken(user);

            AuthTokenModel accessTokenModel= new AuthTokenModel();
            accessTokenModel.setToken(accessToken);
            accessTokenModel.setUser(user);
            accessTokenModel.setDeviceFcmToken(deviceInfo);
            accessTokenModel.setIssuedAt(System.currentTimeMillis());
            accessTokenModel.setRevoked(false);
            accessTokenModel.setExpiresAt(Instant.now().plusMillis(accessTokenExpireMs).toEpochMilli());
            accessTokenModel.setTokenType(TokenType.ACCESS);

            //generate refresh token
            String refreshToken = UUID.randomUUID().toString();

            AuthTokenModel refreshTokenModel= new AuthTokenModel();
            refreshTokenModel.setToken(refreshToken);
            refreshTokenModel.setUser(user);
            refreshTokenModel.setDeviceFcmToken(deviceInfo);
            refreshTokenModel.setIssuedAt(System.currentTimeMillis());
            refreshTokenModel.setRevoked(false);
            refreshTokenModel.setExpiresAt(Instant.now().plusMillis(refreshTokenExpireMs).toEpochMilli());
            refreshTokenModel.setTokenType(TokenType.REFRESH);

            tokenRepository.saveAll(List.of(accessTokenModel, refreshTokenModel));

            return Map.of("accessToken", accessToken, "refreshToken", refreshToken, "role", user.getRoleModel().getRoleName().toString());
    }

    @Override
    public String revokeToken(String authHeader) throws DataException {

        if(authHeader == null || !authHeader.startsWith("Bearer "))
            throw new DataException(GeneralConstants.EXCEPTION, "Authorization header must be provided and valid", HttpStatus.BAD_REQUEST);

        String token = authHeader.substring(7);
        Optional<AuthTokenModel> tokenOpt = tokenRepository.findByToken(token);
        if (tokenOpt.isPresent()) {
            tokenOpt.get().setRevoked(true);
            tokenRepository.save(tokenOpt.get());
        }
        return "Logout Successful";

    }

    @Override
    public String revokeAllTokens(String email, String password) throws DataException {

            Optional<UserModel> userOpt = userRepository.findByEmailAndDeleteFlagFalse(email);

            if (userOpt.isEmpty()) {
                throw new DataException(GeneralConstants.EXCEPTION, "Invalid credentials", HttpStatus.UNAUTHORIZED);
            }

            UserModel user = userOpt.get();

            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new DataException(GeneralConstants.EXCEPTION, "Invalid credentials", HttpStatus.UNAUTHORIZED);
            }

            tokenRepository.updateRevokedByUser_IdAndRevokedFalse(true, user.getId());

            return "Successfully logged out of all sessions";
    }

    @Override
    public Map<String, String> refreshToken(String refreshToken) throws DataException {

            Optional<AuthTokenModel> refreshTokenOpt = tokenRepository.findByTokenAndTokenTypeAndRevokedFalse(refreshToken, TokenType.REFRESH);

            if (refreshTokenOpt.isEmpty() || refreshTokenOpt.get().getExpiresAt() < Instant.now().toEpochMilli()) {
                throw new DataException(GeneralConstants.EXCEPTION, "Invalid or expired refresh token", HttpStatus.UNAUTHORIZED);
            }


            AuthTokenModel existingRefreshTokenModel = refreshTokenOpt.get();
            existingRefreshTokenModel.setRevoked(true);

            List<AuthTokenModel> accessTokensExisting = tokenRepository.findByUser_IdAndDeviceFcmTokenAndRevokedFalse(existingRefreshTokenModel.getUser().getId(), existingRefreshTokenModel.getDeviceFcmToken());

            //revoke all the existing tokens of the user that share the same user and device
            //do note : the JWT will still be valid after revoking as the JWTs are stateless. must use middleware to make the revoke actually valid
            accessTokensExisting.parallelStream().forEach(accessToken-> accessToken.setRevoked(true));

            tokenRepository.saveAll(accessTokensExisting);

            //generate new access and refresh token pair
            String newAccessToken = jwtUtil.generateToken(existingRefreshTokenModel.getUser());
            AuthTokenModel accessTokenModel = new AuthTokenModel();
            accessTokenModel.setToken(newAccessToken);
            accessTokenModel.setUser(existingRefreshTokenModel.getUser());
            accessTokenModel.setDeviceFcmToken(existingRefreshTokenModel.getDeviceFcmToken());
            accessTokenModel.setIssuedAt(System.currentTimeMillis());
            accessTokenModel.setRevoked(false);
            accessTokenModel.setExpiresAt(Instant.now().plusMillis(accessTokenExpireMs).toEpochMilli());
            accessTokenModel.setTokenType(TokenType.ACCESS);


            String newRefreshToken = UUID.randomUUID().toString();
            AuthTokenModel refreshTokenModel = new AuthTokenModel();
            refreshTokenModel.setToken(newRefreshToken);
            refreshTokenModel.setUser(existingRefreshTokenModel.getUser());
            refreshTokenModel.setDeviceFcmToken(existingRefreshTokenModel.getDeviceFcmToken());
            refreshTokenModel.setIssuedAt(System.currentTimeMillis());
            refreshTokenModel.setRevoked(false);
            refreshTokenModel.setExpiresAt(Instant.now().plusMillis(refreshTokenExpireMs).toEpochMilli());
            refreshTokenModel.setTokenType(TokenType.REFRESH);

            tokenRepository.saveAll(List.of(existingRefreshTokenModel, accessTokenModel, refreshTokenModel));

            return Map.of("accessToken", newAccessToken, "refreshToken", newRefreshToken);
    }

    @Override
    public String updateFcmToken(UpdateFcmTokenRequest updateFcmTokenRequest, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "update fcm token request has been attempted by a user with an invalid role");

        updateFcmTokenRequest.validate(GeneralConstants.INVALID_INPUT, "update fcm token request input invalid. check both old token and new token field");

        List<AuthTokenModel> authTokenModels = tokenRepository.findByUser_IdAndDeviceFcmTokenAndRevokedFalse(loggedInUser.getId(), updateFcmTokenRequest.getOldToken());

        authTokenModels.parallelStream().forEach(authTokenModel -> authTokenModel.setDeviceFcmToken(updateFcmTokenRequest.getNewToken()));

        tokenRepository.saveAll(authTokenModels);

        return "Token Updated";
    }
}
