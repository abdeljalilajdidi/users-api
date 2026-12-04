package com.med.usersapi.infrastructure.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_username", columnNames = "username"),
        @UniqueConstraint(name = "uk_users_email", columnNames = "email")
})
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String city;
    private String country;
    @Column(length = 512)
    private String avatar;
    private String company;
    private String jobPosition;
    private String mobile;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String email;

    /** Mot de passe encodé (BCrypt), jamais en clair. */
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private RoleColumn role;

    public enum RoleColumn { USER, ADMIN }

    protected UserEntity() {
    }

    public UserEntity(Long id, String firstName, String lastName, LocalDate birthDate, String city,
                      String country, String avatar, String company, String jobPosition, String mobile,
                      String username, String email, String password, RoleColumn role) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.city = city;
        this.country = country;
        this.avatar = avatar;
        this.company = company;
        this.jobPosition = jobPosition;
        this.mobile = mobile;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getCity() { return city; }
    public String getCountry() { return country; }
    public String getAvatar() { return avatar; }
    public String getCompany() { return company; }
    public String getJobPosition() { return jobPosition; }
    public String getMobile() { return mobile; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public RoleColumn getRole() { return role; }
}
