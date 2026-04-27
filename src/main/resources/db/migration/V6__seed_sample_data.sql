-- Banking-realistic seed data so the API has meaningful content from first startup.

-- DataSources (medallion layers)
INSERT INTO datasources (id, name, schema_name, source_system, owner, classification, description) VALUES
    ('a1000000-0000-0000-0000-000000000001', 'transactions_raw',       'bronze', 'core_banking',      'data-platform',  'CONFIDENTIAL', 'Raw transaction feed from core banking system. Daily batch at 02:00 UTC.'),
    ('a1000000-0000-0000-0000-000000000002', 'transactions_cleansed',  'silver', 'data_platform',     'data-platform',  'CONFIDENTIAL', 'Cleansed transactions: deduplicated, type-cast, null-filled.'),
    ('a1000000-0000-0000-0000-000000000003', 'transaction_daily_agg',  'gold',   'data_platform',     'analytics-team', 'INTERNAL',     'Daily transaction aggregates by account, currency, and type.'),
    ('a1000000-0000-0000-0000-000000000004', 'customer_dim',           'gold',   'data_platform',     'analytics-team', 'CONFIDENTIAL', 'Customer dimension: SCD2 with effective dating.'),
    ('a1000000-0000-0000-0000-000000000005', 'aml_watchlist',          'bronze', 'compliance_vendor', 'compliance',     'RESTRICTED',   'UN/EU/OFAC consolidated sanctions watchlist. Updated weekly.'),
    ('a1000000-0000-0000-0000-000000000006', 'sanctions_matches',      'gold',   'data_platform',     'compliance',     'RESTRICTED',   'Fuzzy-matched entities between watchlist and customer base.'),
    ('a1000000-0000-0000-0000-000000000007', 'fx_rates_daily',         'bronze', 'market_data_api',   'data-platform',  'PUBLIC',       'Daily FX rates from ECB reference feed.');

-- Pipelines
INSERT INTO pipelines (id, name, description, schedule, owner, source_id, target_id) VALUES
    ('b1000000-0000-0000-0000-000000000001', 'ingest_transactions_daily',  'Batch ingest from core banking SFTP. Validates schema, loads to bronze.', '0 2 * * *',  'data-platform',  'a1000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000002'),
    ('b1000000-0000-0000-0000-000000000002', 'cleanse_transactions',       'Dedup, type-cast, null-fill. Applies business rules for status mapping.', '0 3 * * *',  'data-platform',  'a1000000-0000-0000-0000-000000000002', 'a1000000-0000-0000-0000-000000000003'),
    ('b1000000-0000-0000-0000-000000000003', 'build_customer_dim',         'SCD2 dimension build from cleansed transactions and CRM extract.',        '0 4 * * *',  'analytics-team', 'a1000000-0000-0000-0000-000000000002', 'a1000000-0000-0000-0000-000000000004'),
    ('b1000000-0000-0000-0000-000000000004', 'aml_screening_daily',        'Fuzzy match customers against sanctions watchlist using Levenshtein.',     '0 5 * * *',  'compliance',     'a1000000-0000-0000-0000-000000000005', 'a1000000-0000-0000-0000-000000000006'),
    ('b1000000-0000-0000-0000-000000000005', 'fx_rate_ingestion',          'Pull daily ECB reference rates via REST API. Append-only bronze table.',  '0 8 * * 1-5','data-platform',  'a1000000-0000-0000-0000-000000000007', 'a1000000-0000-0000-0000-000000000007');

-- Pipeline Runs (recent history)
INSERT INTO pipeline_runs (id, pipeline_id, status, started_at, finished_at, records_read, records_written, error_message) VALUES
    ('c1000000-0000-0000-0000-000000000001', 'b1000000-0000-0000-0000-000000000001', 'SUCCESS',   '2026-04-22 02:00:00', '2026-04-22 02:14:32', 145230, 145230, NULL),
    ('c1000000-0000-0000-0000-000000000002', 'b1000000-0000-0000-0000-000000000002', 'SUCCESS',   '2026-04-22 03:00:00', '2026-04-22 03:08:17', 145230, 144891, NULL),
    ('c1000000-0000-0000-0000-000000000003', 'b1000000-0000-0000-0000-000000000003', 'SUCCESS',   '2026-04-22 04:00:00', '2026-04-22 04:22:45', 144891, 98712,  NULL),
    ('c1000000-0000-0000-0000-000000000004', 'b1000000-0000-0000-0000-000000000004', 'FAILED',    '2026-04-22 05:00:00', '2026-04-22 05:03:11', 12847,  0,      'Connection timeout to compliance vendor API after 180s'),
    ('c1000000-0000-0000-0000-000000000005', 'b1000000-0000-0000-0000-000000000005', 'SUCCESS',   '2026-04-22 08:00:00', '2026-04-22 08:01:03', 32,     32,     NULL),
    ('c1000000-0000-0000-0000-000000000006', 'b1000000-0000-0000-0000-000000000001', 'SUCCESS',   '2026-04-21 02:00:00', '2026-04-21 02:13:58', 142100, 142100, NULL),
    ('c1000000-0000-0000-0000-000000000007', 'b1000000-0000-0000-0000-000000000004', 'SUCCESS',   '2026-04-21 05:00:00', '2026-04-21 05:45:22', 12847,  347,    NULL);

-- Column Lineage (transactions_raw -> transactions_cleansed)
INSERT INTO column_lineage (pipeline_id, source_datasource_id, source_column, target_datasource_id, target_column, transformation) VALUES
    ('b1000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'txn_id',        'a1000000-0000-0000-0000-000000000002', 'transaction_id',   'direct'),
    ('b1000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'cust_ref',      'a1000000-0000-0000-0000-000000000002', 'customer_id',      'UPPER(TRIM(cust_ref))'),
    ('b1000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'txn_amt',       'a1000000-0000-0000-0000-000000000002', 'amount',           'CAST(txn_amt AS DECIMAL(18,2))'),
    ('b1000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'txn_ccy',       'a1000000-0000-0000-0000-000000000002', 'currency_code',    'UPPER(txn_ccy)'),
    ('b1000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'txn_timestamp', 'a1000000-0000-0000-0000-000000000002', 'transaction_date', 'CAST(txn_timestamp AS DATE)');

-- Column Lineage (transactions_cleansed -> customer_dim)
INSERT INTO column_lineage (pipeline_id, source_datasource_id, source_column, target_datasource_id, target_column, transformation) VALUES
    ('b1000000-0000-0000-0000-000000000003', 'a1000000-0000-0000-0000-000000000002', 'customer_id',      'a1000000-0000-0000-0000-000000000004', 'customer_id',      'direct'),
    ('b1000000-0000-0000-0000-000000000003', 'a1000000-0000-0000-0000-000000000002', 'transaction_date', 'a1000000-0000-0000-0000-000000000004', 'last_active_date', 'MAX(transaction_date)');

-- Quality Checks
INSERT INTO quality_checks (pipeline_run_id, datasource_id, check_name, check_type, passed, records_checked, records_failed, executed_at) VALUES
    ('c1000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'not_null_txn_id',            'NOT_NULL', TRUE,  145230, 0,   '2026-04-22 02:14:00'),
    ('c1000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'unique_txn_reference',       'UNIQUE',   TRUE,  145230, 0,   '2026-04-22 02:14:05'),
    ('c1000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'range_check_amount',         'RANGE',    FALSE, 145230, 23,  '2026-04-22 02:14:10'),
    ('c1000000-0000-0000-0000-000000000002', 'a1000000-0000-0000-0000-000000000002', 'not_null_customer_id',       'NOT_NULL', TRUE,  144891, 0,   '2026-04-22 03:08:00'),
    ('c1000000-0000-0000-0000-000000000002', 'a1000000-0000-0000-0000-000000000002', 'referential_integrity_cust', 'CUSTOM',   FALSE, 144891, 412, '2026-04-22 03:08:05'),
    ('c1000000-0000-0000-0000-000000000007', 'a1000000-0000-0000-0000-000000000006', 'not_null_match_score',       'NOT_NULL', TRUE,  347,    0,   '2026-04-21 05:45:00'),
    ('c1000000-0000-0000-0000-000000000007', 'a1000000-0000-0000-0000-000000000006', 'match_score_range_0_100',    'RANGE',    TRUE,  347,    0,   '2026-04-21 05:45:05');
