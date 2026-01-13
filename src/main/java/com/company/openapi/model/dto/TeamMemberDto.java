package com.company.openapi.model.dto;

import com.company.openapi.model.entity.TeamMember;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamMemberDto {

    private UUID id;

    @NotBlank(message = "Имя пользователя обязательно")
    private String username;

    @NotNull(message = "Роль обязательна")
    private TeamMember.Role role;
}
