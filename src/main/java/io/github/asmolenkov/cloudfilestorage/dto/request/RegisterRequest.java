package io.github.asmolenkov.cloudfilestorage.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Username cannot be empty")
    @Size(min = 7, max = 20, message = "Username must be between 5 and 20 characters long")
    private String username;

    @NotBlank(message = "The password cannot be empty")
    @Size(min = 7, max = 20, message = "Password length from 5 to 20 characters")
    private String password;
}
