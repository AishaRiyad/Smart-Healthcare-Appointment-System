package com.smarthealth.smart_healthcare_appointment.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(
        name = "doctors",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_doctors_email",
                        columnNames = "email"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Doctor name is required")
    @Size(max = 100, message = "Doctor name must be at most 100 characters")
    @Column(nullable = false, length = 100)
    private String fullName;

    @NotBlank(message = "Specialty is required")
    @Size(max = 100, message = "Specialty must be at most 100 characters")
    @Column(nullable = false, length = 100)
    private String specialty;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must be at most 100 characters")
    @Column(nullable = false, length = 100)
    private String email;

    @Size(max = 20, message = "Phone must be at most 20 characters")
    @Column(length = 20)
    private String phone;


    @Size(max = 255, message = "Bio must be at most 255 characters")
    @Column(length = 255)
    private String bio;

    @Column(nullable = false)
    private boolean active;
}
