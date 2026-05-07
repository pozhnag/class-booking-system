package com.classroom.booking.dto;

import lombok.Data;

@Data
public class ApprovalRequest {
    private String remark;

    /** 前端发送 comment → 映射到 remark */
    public void setComment(String comment) {
        this.remark = comment;
    }
}
