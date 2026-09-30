package com.sistek.sos.analysis_dashboard.dto;

import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.projections.PlcStatusProjection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlcInfoDto {

    private String plcId;
    private String plcIp;
    private String status;
    private LocalDateTime lastStatusDate;

    // Yeni olusturulan veya guncellenen JPA entity'sini disariya acilacak PLC DTO'suna cevirir.
    public static PlcInfoDto fromEntity(PlcInfo plcInfo) {
        return new PlcInfoDto(
                plcInfo.getPlcId(),
                plcInfo.getPlcIp(),
                plcInfo.getStatus(),
                plcInfo.getLastStatusDate()
        );
    }

    // Native sorgunun son durum projection'ini API PLC DTO'suna cevirir.
    public static PlcInfoDto fromProjection(
            PlcStatusProjection projection
    ) {
        return new PlcInfoDto(
                projection.getPlcId(),
                projection.getPlcIp(),
                projection.getStatus(),
                projection.getStatusDate()
        );
    }
}
