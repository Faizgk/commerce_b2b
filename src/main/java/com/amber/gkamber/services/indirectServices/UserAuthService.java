package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.dto.RegisterUserRequest;
import com.amber.gkamber.dto.UpdateFcmTokenRequest;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.UserModel;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public interface UserAuthService {
    Optional<UserModel> getUser(Long userId);

    String registerUser(RegisterUserRequest request) throws DataException;

    Map<String, String> authenticateUser(String deviceInfo, String email, String rawPassword) throws DataException;

    String revokeToken(String authHeader) throws DataException;

    String revokeAllTokens(String email, String password) throws DataException;

    Map<String, String> refreshToken(String refreshToken) throws DataException;

    String updateFcmToken(UpdateFcmTokenRequest updateFcmTokenRequest, UserModel loggedInUser) throws DataException;
}
