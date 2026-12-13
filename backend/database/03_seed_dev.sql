-- RAILCORE COA - development seed data (minimal, non-sensitive)
USE railcore_coa;

INSERT INTO simulation_config (name, module_type, description, config_json)
VALUES
('Default Cache Demo', 'CACHE', 'Sample cache configuration preset for development',
 JSON_OBJECT('mappingType','SET_ASSOCIATIVE','replacementPolicy','LRU','writePolicy','WRITE_BACK','l1SizeBytes',1024,'l2SizeBytes',4096,'blockSizeBytes',16,'setAssociativity',2)),
('Default VM Demo', 'VM', 'Sample virtual memory preset for development',
 JSON_OBJECT('pageSizeBytes',256,'tlbEntries',8,'frameCount',8,'pageReplacementPolicy','LRU')),
('Default I/O-DMA Demo', 'IO_DMA', 'Sample I/O and DMA preset for development',
 JSON_OBJECT('ioMode','DMA','dmaMode','CYCLE_STEALING','dataSizeBytes',4096))
ON DUPLICATE KEY UPDATE description = VALUES(description), config_json = VALUES(config_json), updated_at = CURRENT_TIMESTAMP;
