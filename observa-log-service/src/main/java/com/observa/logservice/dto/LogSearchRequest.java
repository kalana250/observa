package com.observa.logservice.dto;

import com.observa.logservice.model.LogLevel;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogSearchRequest {
    private String searchText;
    private List<String> serviceNames;
    private List<LogLevel> levels;
    private String organizationId;
    private Instant startTime;
    private Instant endTime;
    private Integer page;
    private Integer size;
}