package com.smarthomerentalplatform.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RejectPropertyRequest {
    @NotBlank
    @Size(max = 500)
    private String reason;
}
