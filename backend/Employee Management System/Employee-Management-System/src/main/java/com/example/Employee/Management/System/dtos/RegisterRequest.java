package com.example.Employee.Management.System.dtos;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class RegisterRequest
{
    @NotBlank @Size(min = 4, max = 120)
    private String fullName;
    @NotBlank @Email
    private String email;
    @NotBlank @Size(min = 6, max = 80)
    private String username;
    @NotBlank @Size(min = 8, max = 100)
    private String password;
    private String role;
}
