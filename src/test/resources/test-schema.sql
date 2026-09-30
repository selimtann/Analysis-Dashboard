CREATE TABLE IF NOT EXISTS app_user (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL,
    must_change_password BOOLEAN NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT app_user_role_check
        CHECK (role IN ('ADMIN', 'USER', 'API_USER'))
);

CREATE TABLE IF NOT EXISTS security_log (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(50) NOT NULL,
    actor_username VARCHAR(50),
    target_username VARCHAR(50),
    description VARCHAR(500) NOT NULL,
    ip_address VARCHAR(45),
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT security_log_event_type_check
        CHECK (event_type IN (
            'LOGIN_SUCCESS',
            'LOGIN_FAILURE',
            'LOGOUT',
            'PASSWORD_CHANGED',
            'PASSWORD_RESET_BY_ADMIN',
            'USER_CREATED',
            'USER_UPDATED',
            'USER_STATUS_CHANGED'
        ))
);

CREATE TABLE IF NOT EXISTS line_info (
    line_id VARCHAR(255) NOT NULL,
    last_status_date TIMESTAMP(6) NOT NULL,
    line_name VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    CONSTRAINT line_info_pkey PRIMARY KEY (line_id),
    CONSTRAINT line_info_status_check
        CHECK (status IN ('RUN', 'PASSIVE', 'STOP'))
);

CREATE TABLE IF NOT EXISTS line_log (
    line_id VARCHAR(255) NOT NULL,
    seq_no BIGINT NOT NULL,
    proc_date TIMESTAMP(6) NOT NULL,
    status VARCHAR(255) NOT NULL,
    CONSTRAINT line_log_pkey PRIMARY KEY (line_id, seq_no),
    CONSTRAINT line_log_status_check
        CHECK (status IN ('RUN', 'PASSIVE', 'STOP'))
);

CREATE TABLE IF NOT EXISTS plc_info (
    plc_id VARCHAR(255) NOT NULL,
    last_status_date TIMESTAMP(6) NOT NULL,
    plc_ip VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    CONSTRAINT plc_info_pkey PRIMARY KEY (plc_id),
    CONSTRAINT plc_info_status_check
        CHECK (status IN ('ACTIVE', 'PASSIVE', 'NOCOMM'))
);

CREATE TABLE IF NOT EXISTS plc_log (
    plc_id VARCHAR(255) NOT NULL,
    seq_no BIGINT NOT NULL,
    proc_date TIMESTAMP(6) NOT NULL,
    status VARCHAR(255) NOT NULL,
    CONSTRAINT plc_log_pkey PRIMARY KEY (plc_id, seq_no),
    CONSTRAINT plc_log_status_check
        CHECK (status IN ('ACTIVE', 'PASSIVE', 'NOCOMM'))
);

CREATE TABLE IF NOT EXISTS barcode_data (
    barcode VARCHAR(255) NOT NULL,
    line_id VARCHAR(255) NOT NULL,
    api_result TEXT,
    cre_date TIMESTAMP(6) NOT NULL,
    last_status_date TIMESTAMP(6),
    status VARCHAR(255) NOT NULL,
    CONSTRAINT barcode_data_pkey PRIMARY KEY (barcode, line_id),
    CONSTRAINT barcode_data_status_check
        CHECK (status IN ('NEW', 'SENT', 'ERROR'))
);
