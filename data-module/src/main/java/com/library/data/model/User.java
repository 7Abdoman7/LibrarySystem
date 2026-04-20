package com.library.data.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String name;
    private String email;
    private String phone;
    private UserRole role;
    private LocalDate registeredAt;

    public enum UserRole {
        MEMBER, LIBRARIAN
    }
}
