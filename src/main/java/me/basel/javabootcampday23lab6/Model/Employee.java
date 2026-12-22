package me.basel.javabootcampday23lab6.Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class Employee {

    @NotNull
    @Size(min = 3, message = "ID length must be above 2")
    private String id;

    @NotNull
    @Size(min = 5, message = "Name length must be above 4")
    @Pattern(regexp = "[a-zA-Z]+")
    private String name;

    @Email
    private String email;

    @Size(min = 10, max = 10, message = "Phone number must be 10 digits")
    @Pattern(regexp = "^05[0-9]*$")
    private String phoneNumber;

    @NotNull
    @Positive
    @Min(value = 26, message = "Age must be above 25")
    private int age;

    @NotNull
    @Pattern(regexp = "^(supervisor|coordinator)$")
    private String position;

    @AssertFalse(message = "On leave must be false initially")
    private boolean onLeave;

    @NotNull
    @PastOrPresent
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;

    @NotNull
    @Positive(message = "Annual leave must be greater than 0")
    private int annualLeave;
}
