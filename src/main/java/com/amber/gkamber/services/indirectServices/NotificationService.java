package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.UserModel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface NotificationService {

    void notifyUserByFcmToken(String fcmToken, String title, String message, Map<String, String> extraDataToSend);

    void notifyUsersByFcmTokens(List<String> fcmTokens, String title, String message, Map<String, String> extraDataToSend);

    void notifyAllUsersByRole(RoleEnum role, String title, String message, Map<String, String> extraDataToSend);

    void notifyUserByUserModel(UserModel userModel, String title, String message, Map<String, String> extraDataToSend);

    void notifyUserByUserId(Long userId, String title, String message, Map<String, String> extraDataToSend) throws DataException;
}
