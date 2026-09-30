package com.sistek.sos.analysis_dashboard.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "line_info")
public class LineInfo {

    @Id
    @Column(name = "line_id")
    private String lineId;

    @Column(name = "last_status_date")
    private LocalDateTime lastStatusDate;

    @Column(name = "line_name")
    private String lineName;

    @Column(name = "status")
    private String status;
}