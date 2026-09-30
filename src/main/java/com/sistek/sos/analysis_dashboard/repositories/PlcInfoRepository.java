package com.sistek.sos.analysis_dashboard.repositories;

import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.projections.PlcStatusProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlcInfoRepository
        extends JpaRepository<PlcInfo, String> {

    // Her PLC icin en yeni plc_log satirini, log yoksa plc_info durumunu kullanan projection sorgusudur.
    @Query(
            value = """
                    SELECT
                        pi.plc_id AS "plcId",
                        pi.plc_ip AS "plcIp",

                        COALESCE(
                            latest_log.status,
                            pi.status
                        ) AS "status",

                        COALESCE(
                            latest_log.proc_date,
                            pi.last_status_date
                        ) AS "statusDate"

                    FROM plc_info pi

                    LEFT JOIN LATERAL (
                        SELECT
                            pl.status,
                            pl.proc_date
                        FROM plc_log pl
                        WHERE pl.plc_id = pi.plc_id
                        ORDER BY
                            pl.proc_date DESC,
                            pl.seq_no DESC
                        LIMIT 1
                    ) latest_log ON TRUE

                    ORDER BY pi.plc_id
                    """,
            nativeQuery = true
    )
    List<PlcStatusProjection> findAllWithLatestStatus();
}
