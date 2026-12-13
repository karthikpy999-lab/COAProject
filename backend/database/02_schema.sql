-- RAILCORE COA - schema (MySQL 8)
-- Academic simulation project: stores simulation configs/runs/metrics only.
-- No real railway schedules, PNR inventory, ticketing, or payment data.

USE railcore_coa;

CREATE TABLE IF NOT EXISTS simulation_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    module_type VARCHAR(40) NOT NULL,
    description VARCHAR(500) NULL,
    config_json JSON NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_simulation_config_name_module UNIQUE (name, module_type),
    CONSTRAINT chk_simulation_config_module_type CHECK (module_type IN ('CACHE','VM','IEEE754','IO_DMA','CONCURRENCY','FULL'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS simulation_run (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    module_type VARCHAR(40) NOT NULL,
    config_id BIGINT NULL,
    status VARCHAR(30) NOT NULL,
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    seed BIGINT NULL,
    requested_by VARCHAR(100) NULL,
    input_json JSON NULL,
    summary_json JSON NULL,
    error_message VARCHAR(1000) NULL,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    duration_ms BIGINT NULL,
    CONSTRAINT fk_simulation_run_config FOREIGN KEY (config_id) REFERENCES simulation_config(id) ON DELETE SET NULL,
    CONSTRAINT chk_simulation_run_module_type CHECK (module_type IN ('CACHE','VM','IEEE754','IO_DMA','CONCURRENCY','FULL')),
    CONSTRAINT chk_simulation_run_status CHECK (status IN ('SUCCESS','FAILED','VALIDATION_ERROR'))
) ENGINE=InnoDB;

CREATE INDEX idx_simulation_run_module_type ON simulation_run(module_type);
CREATE INDEX idx_simulation_run_status ON simulation_run(status);
CREATE INDEX idx_simulation_run_started_at ON simulation_run(started_at);
CREATE INDEX idx_simulation_run_config_id ON simulation_run(config_id);

CREATE TABLE IF NOT EXISTS cache_simulation_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    run_id BIGINT NOT NULL,
    mapping_type VARCHAR(30) NOT NULL,
    replacement_policy VARCHAR(20) NOT NULL,
    write_policy VARCHAR(20) NOT NULL,
    l1_size_bytes INT NOT NULL,
    l2_size_bytes INT NOT NULL,
    block_size_bytes INT NOT NULL,
    total_accesses INT NOT NULL,
    l1_hits INT NOT NULL,
    l1_misses INT NOT NULL,
    l2_hits INT NOT NULL,
    l2_misses INT NOT NULL,
    l1_hit_ratio DECIMAL(8,6) NOT NULL,
    l2_hit_ratio DECIMAL(8,6) NOT NULL,
    global_hit_ratio DECIMAL(8,6) NOT NULL,
    amat_cycles DECIMAL(12,4) NOT NULL,
    memory_writes INT NOT NULL DEFAULT 0,
    notes_json JSON NULL,
    CONSTRAINT fk_cache_result_run FOREIGN KEY (run_id) REFERENCES simulation_run(id) ON DELETE CASCADE,
    CONSTRAINT uq_cache_result_run UNIQUE (run_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS vm_simulation_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    run_id BIGINT NOT NULL,
    page_size_bytes INT NOT NULL,
    tlb_entries INT NOT NULL,
    frame_count INT NOT NULL,
    page_replacement_policy VARCHAR(20) NOT NULL,
    total_references INT NOT NULL,
    tlb_hits INT NOT NULL,
    tlb_misses INT NOT NULL,
    page_faults INT NOT NULL,
    tlb_hit_ratio DECIMAL(8,6) NOT NULL,
    page_fault_rate DECIMAL(8,6) NOT NULL,
    eat_ns DECIMAL(12,4) NOT NULL,
    notes_json JSON NULL,
    CONSTRAINT fk_vm_result_run FOREIGN KEY (run_id) REFERENCES simulation_run(id) ON DELETE CASCADE,
    CONSTRAINT uq_vm_result_run UNIQUE (run_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ieee754_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    run_id BIGINT NOT NULL,
    operation_type VARCHAR(30) NOT NULL,
    input_a DOUBLE NOT NULL,
    input_b DOUBLE NULL,
    result_decimal DOUBLE NOT NULL,
    result_hex VARCHAR(16) NOT NULL,
    sign_bit TINYINT NOT NULL,
    exponent_bits VARCHAR(8) NOT NULL,
    mantissa_bits VARCHAR(23) NOT NULL,
    rounding_note VARCHAR(255) NULL,
    delta_value DOUBLE NULL,
    CONSTRAINT fk_ieee_result_run FOREIGN KEY (run_id) REFERENCES simulation_run(id) ON DELETE CASCADE,
    CONSTRAINT uq_ieee_result_run UNIQUE (run_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS io_simulation_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    run_id BIGINT NOT NULL,
    io_mode VARCHAR(30) NOT NULL,
    dma_mode VARCHAR(30) NULL,
    data_size_bytes INT NOT NULL,
    cpu_busy_cycles BIGINT NOT NULL,
    cpu_idle_cycles BIGINT NOT NULL,
    bus_cycles BIGINT NOT NULL,
    interrupt_count INT NOT NULL DEFAULT 0,
    throughput_value DECIMAL(14,4) NOT NULL,
    latency_cycles BIGINT NOT NULL,
    notes_json JSON NULL,
    CONSTRAINT fk_io_result_run FOREIGN KEY (run_id) REFERENCES simulation_run(id) ON DELETE CASCADE,
    CONSTRAINT uq_io_result_run UNIQUE (run_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS concurrency_simulation_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    run_id BIGINT NOT NULL,
    worker_count INT NOT NULL,
    request_count INT NOT NULL,
    workload_profile VARCHAR(30) NOT NULL,
    avg_latency_ms_model DECIMAL(14,4) NOT NULL,
    p95_latency_ms_model DECIMAL(14,4) NULL,
    throughput_rps_model DECIMAL(14,4) NOT NULL,
    queue_max INT NOT NULL,
    contention_events INT NOT NULL DEFAULT 0,
    notes_json JSON NULL,
    CONSTRAINT fk_concurrency_result_run FOREIGN KEY (run_id) REFERENCES simulation_run(id) ON DELETE CASCADE,
    CONSTRAINT uq_concurrency_result_run UNIQUE (run_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS api_request_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    endpoint VARCHAR(200) NOT NULL,
    http_method VARCHAR(10) NOT NULL,
    simulated_operation VARCHAR(60) NULL,
    client_id VARCHAR(80) NULL,
    status_code INT NOT NULL,
    duration_ms BIGINT NOT NULL,
    summary_json JSON NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE INDEX idx_api_request_log_created_at ON api_request_log(created_at);
CREATE INDEX idx_api_request_log_client_id ON api_request_log(client_id);
CREATE INDEX idx_api_request_log_operation ON api_request_log(simulated_operation);
