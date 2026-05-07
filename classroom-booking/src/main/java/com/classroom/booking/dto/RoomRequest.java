package com.classroom.booking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoomRequest {
    @NotBlank
    private String name;
    private String building;
    private Integer floor;
    @Min(0)
    private Integer capacity;
    private String equipment;
    private String status;
}
