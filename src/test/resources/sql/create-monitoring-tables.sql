-- noinspection SqlResolve
CREATE TABLE IF NOT EXISTS plc_log (
                                       plc_id varchar(255) NOT NULL,
                                       seq_no bigint NOT NULL,
                                       proc_date timestamp(6) NOT NULL,
                                       status varchar(255) NOT NULL,
                                       CONSTRAINT plc_log_pkey PRIMARY KEY (plc_id, seq_no),
                                       CONSTRAINT plc_log_status_check
                                           CHECK (status IN ('ACTIVE', 'PASSIVE', 'NOCOMM'))
);

CREATE TABLE IF NOT EXISTS line_log (
                                        line_id varchar(255) NOT NULL,
                                        seq_no bigint NOT NULL,
                                        proc_date timestamp(6) NOT NULL,
                                        status varchar(255) NOT NULL,
                                        CONSTRAINT line_log_pkey PRIMARY KEY (line_id, seq_no),
                                        CONSTRAINT line_log_status_check
                                            CHECK (status IN ('RUN', 'PASSIVE', 'STOP'))
);

CREATE TABLE IF NOT EXISTS barcode_data (
                                            barcode varchar(255) NOT NULL,
                                            line_id varchar(255) NOT NULL,
                                            api_result text NULL,
                                            cre_date timestamp(6) NOT NULL,
                                            last_status_date timestamp(6) NULL,
                                            status varchar(255) NOT NULL,
                                            CONSTRAINT barcode_data_pkey PRIMARY KEY (barcode, line_id),
                                            CONSTRAINT barcode_data_status_check
                                                CHECK (status IN ('NEW', 'SENT', 'ERROR'))
);