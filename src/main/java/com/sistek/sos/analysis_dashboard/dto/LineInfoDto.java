package com.sistek.sos.analysis_dashboard.dto;

import com.sistek.sos.analysis_dashboard.entities.LineInfo;
import com.sistek.sos.analysis_dashboard.projections.LineStatusProjection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LineInfoDto {

    private String lineId;
    private String lineName;
    private String status;
    private LocalDateTime lastStatusDate;

    // Line entity'sini REST cevabinda kullanilan guvenli DTO'ya cevirir.
    public static LineInfoDto fromEntity(LineInfo lineInfo) {
        return new LineInfoDto(
                lineInfo.getLineId(),
                lineInfo.getLineName(),
                lineInfo.getStatus(),
                lineInfo.getLastStatusDate()
        );
    }

    // Son durum sorgusundan gelen projection'i LineInfoDto'ya cevirir.
    public static LineInfoDto fromProjection(
            LineStatusProjection projection
    ) {
        return new LineInfoDto(
                projection.getLineId(),
                projection.getLineName(),
                projection.getStatus(),
                projection.getStatusDate()
        );
    }
}
