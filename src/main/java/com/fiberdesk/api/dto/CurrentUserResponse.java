package com.fiberdesk.api.dto;

import java.util.List;

public record CurrentUserResponse(
        UserDetailResource user,
        List<String> permissions
) {
}
