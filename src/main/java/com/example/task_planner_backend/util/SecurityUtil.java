package com.example.task_planner_backend.util;

import com.example.task_planner_backend.constants.AuthMessages;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtil {

    private SecurityUtil() {}

    public static Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Long userId)) {
            throw new IllegalStateException(AuthMessages.NOT_AUTHENTICATED);
        }
        return userId;
    }
}
