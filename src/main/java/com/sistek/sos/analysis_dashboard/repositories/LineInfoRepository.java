package com.sistek.sos.analysis_dashboard.repositories;

import com.sistek.sos.analysis_dashboard.entities.LineInfo;
import com.sistek.sos.analysis_dashboard.projections.BarcodeDetailProjection;
import com.sistek.sos.analysis_dashboard.projections.LineBarcodeCountProjection;
import com.sistek.sos.analysis_dashboard.projections.LineStatusProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LineInfoRepository
        extends JpaRepository<LineInfo, String> {

    // Her line icin barcode_data tablosundaki toplam kayit sayisini hesaplar.
    @Query(
            value = """
                    SELECT
                        li.line_id AS "lineId",
                        li.line_name AS "lineName",
                        COUNT(b.barcode) AS "barcodeCount"

                    FROM line_info li

                    LEFT JOIN barcode_data b
                        ON b.line_id = li.line_id

                    GROUP BY
                        li.line_id,
                        li.line_name

                    ORDER BY
                        li.line_id
                    """,
            nativeQuery = true
    )
    List<LineBarcodeCountProjection> findLineBarcodeCounts();

    // Line'lari en yeni log durumlari ve toplam barkod sayilariyla tek projection sorgusunda birlestirir.
    @Query(
            value = """
                    SELECT
                        li.line_id AS "lineId",
                        li.line_name AS "lineName",

                        COALESCE(
                            latest_log.status,
                            li.status
                        ) AS "status",

                        COALESCE(
                            latest_log.proc_date,
                            li.last_status_date
                        ) AS "statusDate",

                        COALESCE(
                            barcode_counts.barcode_count,
                            0
                        ) AS "barcodeCount"

                    FROM line_info li

                    LEFT JOIN LATERAL (
                        SELECT
                            ll.status,
                            ll.proc_date
                        FROM line_log ll
                        WHERE ll.line_id = li.line_id
                        ORDER BY
                            ll.proc_date DESC,
                            ll.seq_no DESC
                        LIMIT 1
                    ) latest_log ON TRUE

                    LEFT JOIN (
                        SELECT
                            bd.line_id,
                            COUNT(*) AS barcode_count
                        FROM barcode_data bd
                        GROUP BY bd.line_id
                    ) barcode_counts
                        ON barcode_counts.line_id = li.line_id

                    ORDER BY
                        li.line_id
                    """,
            nativeQuery = true
    )
    List<LineStatusProjection>
    findAllWithLatestStatusAndBarcodeCount();


    // Verilen line'a ait barkodlari tarihe gore sirali ve veritabani seviyesinde sayfali getirir.
    @Query(
            value = """
                    SELECT
                        bd.barcode AS "barcode",
                        bd.line_id AS "lineId",
                        bd.api_result AS "apiResult",
                        bd.cre_date AS "creDate",
                        bd.last_status_date AS "lastStatusDate",
                        bd.status AS "status"

                    FROM barcode_data bd

                    WHERE bd.line_id = :lineId

                    ORDER BY
                        bd.cre_date DESC,
                        bd.barcode DESC
                    """,

            countQuery = """
                    SELECT COUNT(*)
                    FROM barcode_data bd
                    WHERE bd.line_id = :lineId
                    """,

            nativeQuery = true
    )
    Page<BarcodeDetailProjection> findBarcodesByLineId(
            @Param("lineId") String lineId,
            Pageable pageable
    );
}
