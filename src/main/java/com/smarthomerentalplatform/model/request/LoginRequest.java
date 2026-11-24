package com.smarthomerentalplatform.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {

    @NotBlank(message = AppConstant.EMAIL_REQUIRED)
    @Email(message = AppConstant.EMAIL_INVALID)
    private String email;

    @NotBlank(message = AppConstant.PASSWORD_REQUIRED)
    @Size(min = 8, max = 100)
    private String password;
}
