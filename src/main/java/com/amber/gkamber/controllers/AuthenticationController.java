package com.amber.gkamber.controllers;


import com.amber.gkamber.dto.LoginRequest;
import com.amber.gkamber.dto.RefreshRequest;
import com.amber.gkamber.dto.RegisterUserRequest;
import com.amber.gkamber.dto.UpdateFcmTokenRequest;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.services.indirectServices.UserAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication services", description = "registration service, sign-in and logout operations")
public class AuthenticationController extends AbstractController{

    private final UserAuthService userAuthService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterUserRequest registerUserRequest) throws DataException{
        return ResponseEntity
                .status(HttpStatus.SC_CREATED)
                .body(userAuthService.registerUser(registerUserRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) throws DataException {
        return ResponseEntity.ok(userAuthService.authenticateUser(loginRequest.getDeviceInfo(), loginRequest.getEmail(), loginRequest.getPassword()));
    }

    @PostMapping("/logout")
    @Operation(
            summary = "logout",
            description = "log out of the device",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) throws DataException{

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return ResponseEntity.ok(userAuthService.revokeToken(token));
        }else{
            return ResponseEntity.status(400).body("Invalid Token");
        }
    }

    @PostMapping("/logoutAll")
    public ResponseEntity<?> logoutAllSessions(@RequestBody LoginRequest loginRequest) throws DataException{
        return ResponseEntity.ok(userAuthService.revokeAllTokens(loginRequest.getEmail(), loginRequest.getPassword()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest refreshRequest) throws DataException{
        return ResponseEntity.ok(userAuthService.refreshToken(refreshRequest.getRefreshToken()));

    }

    @PostMapping("/update-fcm-token")
    @Operation(
            summary = "update the fcm token",
            description = "this API is to update the fcm-token if fcm-token is refreshed",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> updateFcmToken(@RequestBody UpdateFcmTokenRequest updateFcmTokenRequest) throws DataException{
        return ResponseEntity.ok(userAuthService.updateFcmToken(updateFcmTokenRequest, getLoggedInUser()));

    }

}