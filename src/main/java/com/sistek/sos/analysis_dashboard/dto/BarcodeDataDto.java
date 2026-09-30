package com.sistek.sos.analysis_dashboard.dto;

import com.sistek.sos.analysis_dashboard.projections.BarcodeDetailProjection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BarcodeDataDto {

    private String barcode;
    private String lineId;
    private String status;
    private LocalDateTime creDate;
    private LocalDateTime lastStatusDate;
    private String apiResult;

    // Veritabani projection'indaki barkod alanlarini REST response DTO'suna kopyalar.
    public static BarcodeDataDto fromProjection(
            BarcodeDetailProjection projection
    ) {
        return new BarcodeDataDto(
                projection.getBarcode(),
                projection.getLineId(),
                projection.getStatus(),
                projection.getCreDate(),
                projection.getLastStatusDate(),
                projection.getApiResult()
        );
    }
}
