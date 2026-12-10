package com.team1.commercebackoffice.admin.dto;

import lombok.Getter;

@Getter
public class ProfileResponse {
    private final String name;
    private final String email;
    private final String phoneNumber;

    public ProfileResponse(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }
}
