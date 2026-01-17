package com.amber.gkamber.dto;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.util.regex.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterUserRequest {

    String userName;
    String password;
    String phone;
    String address;
    String email;
    RoleEnum role;

    public void validateInputs() throws DataException {
        if(NullEmptyUtils.isAnyNullOrEmpty(userName, password, phone, email, role)){
            throw new DataException(GeneralConstants.ERROR, "Invalid Input!. userName, password, phone, email and role must be specified", HttpStatus.BAD_REQUEST);
        }
        if (userName.length() > 15) {
            throw new DataException(GeneralConstants.ERROR, "Username cannot exceed 15 characters.", HttpStatus.BAD_REQUEST);
        }
        if (password.length() > 30) {
            throw new DataException(GeneralConstants.ERROR, "Password cannot exceed 30 characters.", HttpStatus.BAD_REQUEST);
        }
        if (address != null && address.length() > 90) {
            throw new DataException(GeneralConstants.ERROR, "Address cannot exceed 90 characters.", HttpStatus.BAD_REQUEST);
        }

        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        Pattern pattern = Pattern.compile(emailRegex);
        if (!pattern.matcher(email).matches()) {
            throw new DataException(GeneralConstants.ERROR, "Invalid email format.", HttpStatus.BAD_REQUEST);
        }
    }
}
