package com.dto;

import lombok.Data;

@Data
public class RegistRequest {

    private String username;
    private String email;
    private String password;

    private User userData;
}
