package com.operation.hub.schedule.model;

import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.operation.hub.constants.Constant;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RealTimeEvent {

    private Long resourceId;
    private String eventType;
    private String title;
    private String start;
    private String end;

    @JsonFormat(pattern = Constant.DATE_TIME_FORMAT)
    private LocalDateTime updatedAt;

    public record ListResponse(String now, String date, List<RealTimeUser> resources, List<RealTimeEvent> events) {}
}
