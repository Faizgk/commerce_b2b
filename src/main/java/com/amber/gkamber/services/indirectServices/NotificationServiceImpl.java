package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.AuthTokenModel;
import com.amber.gkamber.models.UserModel;
import com.amber.gkamber.utils.NullEmptyUtils;
import com.google.firebase.messaging.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService{

    private final Integer maxDeviceTokens;
    private final UserService userService;

    @Autowired
    public NotificationServiceImpl(
            @Value("${user.max-device-tokens:3}") Integer maxDeviceTokens,
            UserService userService
    ) {
        this.maxDeviceTokens = maxDeviceTokens;
        this.userService = userService;
    }


    @Override
    public void notifyUserByFcmToken(String fcmToken, String title, String message, Map<String, String> extraDataToSend) {

        if (fcmToken == null || fcmToken.isBlank()) {
            log.warn("Cannot send notification — invalid FCM token");
            return;
        }
        try {
            Message.Builder firebaseMessageBuilder = Message.builder()
                    .setToken(fcmToken)
                    .setNotification(
                            Notification.builder()
                                    .setTitle(title)
                                    .setBody(message)
                                    .build()
                    );

            if(!NullEmptyUtils.isAnyNullOrEmpty(extraDataToSend)){
                firebaseMessageBuilder.putAllData(extraDataToSend);
            }

            Message firebaseMessage = firebaseMessageBuilder.build();

            String response = FirebaseMessaging.getInstance().send(firebaseMessage);
            log.info("Notification sent to token [{}] — response: {}", fcmToken, response);

        } catch (FirebaseMessagingException e) {
            log.error(e.getMessage(), e);
            e.printStackTrace();
        }
    }

    @Override
    public void notifyUsersByFcmTokens(List<String> fcmTokens, String title, String message, Map<String, String> extraDataToSend) {

        //filter null/empty tokens + deduplicate
        List<String> validTokens = fcmTokens.stream()
                .filter(Objects::nonNull)
                .filter(token -> !token.isBlank())
                .distinct()
                .toList();

        if (validTokens.isEmpty()) {
            log.warn("No valid tokens to send notification.");
            return;
        }

        // Break into batches of 500 (FCM limit)
        int batchSize = 500;
        for (int i = 0; i < validTokens.size(); i += batchSize) {
            List<String> batch = validTokens.subList(i, Math.min(i + batchSize, validTokens.size()));

            MulticastMessage.Builder multicastMessageBuilder = MulticastMessage.builder()
                    .addAllTokens(batch)
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(message)
                            .build());

            if(!NullEmptyUtils.isAnyNullOrEmpty(extraDataToSend)){
                log.debug("Extra data present");
                multicastMessageBuilder.putAllData(extraDataToSend);
            }

            MulticastMessage multicastMessage = multicastMessageBuilder
                    .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .setAps(Aps.builder()
                                    .setContentAvailable(true)
                                    .build())
                            .build())
                    .build();

            try {
                BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(multicastMessage);
                log.info("Sent push notifications to {} devices: {} success, {} failures",
                        batch.size(),
                        response.getSuccessCount(),
                        response.getFailureCount()
                );

                //handle failures (like expired tokens)
                response.getResponses().stream()
                        .filter(r -> !r.isSuccessful())
                        .forEach(r -> log.error("Failed: " + r.getException().getMessage()));

            } catch (FirebaseMessagingException e) {
                log.error(e.getMessage(), e);
                e.printStackTrace();
            }
        }
    }

    @Override
    public void notifyAllUsersByRole(RoleEnum role, String title, String message, Map<String, String> extraDataToSend) {

        int pageNumber = 0;
        Page<UserModel> pageResult;
        do {
            pageResult = userService.getUserModelsByRoleAsPage(role, pageNumber, 100);
            List<String> fcmTokens = pageResult.stream()
                    .flatMap(u -> u.getAuthTokenModels().stream())
                    .map(AuthTokenModel::getDeviceFcmToken)
                    .filter(Objects::nonNull)
                    .toList();

            notifyUsersByFcmTokens(fcmTokens, title, message, extraDataToSend);

            pageNumber++;
        } while (pageResult.hasNext());
    }

    @Override
    public void notifyUserByUserModel(UserModel userModel, String title, String message, Map<String, String> extraDataToSend) {
        List<String> fcmTokens  = userService.getFcmTokensOfUser(userModel, maxDeviceTokens);
        notifyUsersByFcmTokens(fcmTokens, title, message, extraDataToSend);
    }

    @Override
    public void notifyUserByUserId(Long userId, String title, String message, Map<String, String> extraDataToSend) throws DataException {
        List<String> fcmTokens  = userService.getFcmTokensOfUser(userId, maxDeviceTokens);
        notifyUsersByFcmTokens(fcmTokens, title, message, extraDataToSend);
    }
}
