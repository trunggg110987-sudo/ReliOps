package com.smarthomerentalplatform.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileUpdateRequest {
    @NotBlank
    @Size(max = 100)
    private String fullName;

    @Pattern(regexp = "^[0-9]{10,11}$")
    private String phone;
}
