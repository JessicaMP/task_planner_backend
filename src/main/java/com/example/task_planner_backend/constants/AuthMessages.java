package com.example.task_planner_backend.constants;

public final class AuthMessages {

    private AuthMessages() {}

    public static final String NAME_REQUIRED        = "Name is required";
    public static final String NAME_MAX             = "Name must be at most 100 characters";
    public static final String EMAIL_REQUIRED       = "Email is required";
    public static final String EMAIL_INVALID        = "Email is not valid";
    public static final String PASSWORD_REQUIRED    = "Password is required";
    public static final String PASSWORD_MIN         = "Password must be at least 6 characters";
    public static final String EMAIL_ALREADY_EXISTS = "Email is already registered";
    public static final String INVALID_CREDENTIALS  = "Invalid email or password";
    public static final String NOT_AUTHENTICATED    = "User is not authenticated";
}
