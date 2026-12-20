package com.operation.hub.schedule.model;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.util.StringUtils;

import lombok.Data;

@Data
public class RealTimeUser {

    private Long idx;
    private String korName;
    private String team;
    private String region;
    private String pmts;

    public String getTitle() {
        Stream<String> stream = Stream.of(team, region, pmts, korName);
        return stream.filter(Objects::nonNull).filter(StringUtils::hasText).collect(Collectors.joining(" / "));
    }
}
