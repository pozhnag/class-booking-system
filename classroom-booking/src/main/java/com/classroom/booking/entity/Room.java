package com.classroom.booking.entity;

import com.classroom.booking.enums.RoomStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_room")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    private String building;
    private Integer floor;

    @Column(nullable = false)
    private Integer capacity = 0;

    private String equipment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomStatus status = RoomStatus.AVAILABLE;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /** 前端使用 available 布尔值 */
    public boolean getAvailable() {
        return this.status == RoomStatus.AVAILABLE;
    }

    public void setAvailable(boolean available) {
        this.status = available ? RoomStatus.AVAILABLE : RoomStatus.DISABLED;
    }
}
