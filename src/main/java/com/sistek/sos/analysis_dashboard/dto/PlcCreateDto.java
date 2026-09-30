package com.sistek.sos.analysis_dashboard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlcCreateDto {

    @NotBlank(
            message = "PLC ID boş bırakılamaz"
    )
    @Size(
            max = 100,
            message = "PLC ID en fazla 100 karakter olabilir"
    )
    private String plcId;

    @NotBlank(
            message = "PLC IP adresi boş bırakılamaz"
    )
    @Size(
            max = 45,
            message = "PLC IP adresi en fazla 45 karakter olabilir"
    )
    private String plcIp;

    @NotBlank(
            message = "PLC durumu boş bırakılamaz"
    )
    @Pattern(
            regexp = "ACTIVE|PASSIVE|NOCOMM",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "PLC durumu ACTIVE, PASSIVE veya NOCOMM olmalıdır"
    )
    private String status;
}