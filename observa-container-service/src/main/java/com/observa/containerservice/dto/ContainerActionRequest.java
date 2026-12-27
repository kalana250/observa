package com.observa.containerservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContainerActionRequest {

    @NotBlank(message = "Container ID is required")
    private String containerId;

    @NotBlank(message = "Action is required")
    private String action; // start, stop, restart, pause, unpause
}