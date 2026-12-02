SELECT id_organisation, name
FROM organisation
WHERE name = 'Zagreb Retail Group d.o.o.';

SELECT o.id_merchant,
       m.name,
       COUNT(*) AS transactions,
       (COUNT(*) - 1) / 100 * 100 AS last_page_offset
FROM transaction t
         JOIN terminal te ON te.id_terminal = t.id_terminal
         JOIN outlet o ON o.id_outlet = te.id_outlet
         JOIN merchant m ON m.id_merchant = o.id_merchant
WHERE m.id_organisation = :org_id
  AND t.transaction_at >= TIMESTAMPTZ '2025-11-01 00:00 Europe/Zagreb'
  AND t.transaction_at < TIMESTAMPTZ '2026-12-01 00:00 Europe/Zagreb'
  AND (t.currency = 'EUR')
GROUP BY o.id_merchant, m.name
ORDER BY transactions DESC;

EXPLAIN (ANALYZE, BUFFERS)
SELECT date_trunc(CAST('month' AS text), t.transaction_at AT TIME ZONE CAST('Europe/Zagreb' AS text)) AS period_start,
       o.id_outlet AS outlet_id,
       o.name AS outlet_name,
       COUNT(*) FILTER (WHERE (t.status = 'APPROVED' AND t.raw_data ->> 'type' IN ('SALE', 'SALE_WITH_INSTALLMENTS') AND t.currency = 'EUR')) AS transaction_count,
       COALESCE(SUM(t.amount) FILTER (WHERE (t.status = 'APPROVED' AND t.raw_data ->> 'type' IN ('SALE', 'SALE_WITH_INSTALLMENTS') AND t.currency = 'EUR')), 0) AS gross,
       COUNT(*) FILTER (WHERE ((t.status = 'REFUNDED' AND t.raw_data ->> 'type' = 'REFUND') AND t.currency = 'EUR')) AS refund_count,
       COALESCE(SUM(ABS(t.amount)) FILTER (WHERE ((t.status = 'REFUNDED' AND t.raw_data ->> 'type' = 'REFUND') AND t.currency = 'EUR')), 0) AS refunds
FROM transaction t
         JOIN terminal te ON te.id_terminal = t.id_terminal
         JOIN outlet o ON o.id_outlet = te.id_outlet
         JOIN merchant m ON m.id_merchant = o.id_merchant
WHERE m.id_organisation = :org_id
  AND o.id_merchant = :merchant_id
  AND t.transaction_at >= TIMESTAMPTZ '2025-11-01 00:00 Europe/Zagreb'
  AND t.transaction_at < TIMESTAMPTZ '2026-12-01 00:00 Europe/Zagreb'
  AND (t.currency = 'EUR')
GROUP BY period_start, o.id_outlet, o.name
HAVING COUNT(*) FILTER (WHERE (t.status = 'APPROVED' AND t.raw_data ->> 'type' IN ('SALE', 'SALE_WITH_INSTALLMENTS') AND t.currency = 'EUR') OR ((t.status = 'REFUNDED' AND t.raw_data ->> 'type' = 'REFUND') AND t.currency = 'EUR')) > 0
ORDER BY period_start, o.name, o.id_outlet;

EXPLAIN (ANALYZE, BUFFERS)
SELECT COUNT(*)
FROM transaction t
         JOIN terminal te ON te.id_terminal = t.id_terminal
         JOIN outlet o ON o.id_outlet = te.id_outlet
         JOIN merchant m ON m.id_merchant = o.id_merchant
WHERE m.id_organisation = :org_id
  AND o.id_merchant = :merchant_id
  AND t.transaction_at >= TIMESTAMPTZ '2025-11-01 00:00 Europe/Zagreb'
  AND t.transaction_at < TIMESTAMPTZ '2026-12-01 00:00 Europe/Zagreb'
  AND (t.currency = 'EUR');

EXPLAIN (ANALYZE, BUFFERS)
SELECT t.id_transaction AS id,
       t.transaction_at AS transaction_at,
       t.amount AS amount,
       t.currency AS currency,
       t.status AS status,
       t.raw_data ->> 'type' AS type,
       t.raw_data ->> 'card_brand' AS card_brand,
       t.raw_data ->> 'masked_pan' AS masked_pan,
       t.raw_data ->> 'sales_channel' AS sales_channel,
       o.name AS outlet_name,
       te.terminal_id AS terminal_id,
       t.raw_data ->> 'auth_code' AS auth_code,
       t.raw_data ->> 'rrn' AS rrn
FROM transaction t
         JOIN terminal te ON te.id_terminal = t.id_terminal
         JOIN outlet o ON o.id_outlet = te.id_outlet
         JOIN merchant m ON m.id_merchant = o.id_merchant
WHERE m.id_organisation = :org_id
  AND o.id_merchant = :merchant_id
  AND t.transaction_at >= TIMESTAMPTZ '2025-11-01 00:00 Europe/Zagreb'
  AND t.transaction_at < TIMESTAMPTZ '2026-12-01 00:00 Europe/Zagreb'
  AND (t.currency = 'EUR')
ORDER BY t.transaction_at ASC, t.id_transaction ASC
LIMIT 100 OFFSET 0;

EXPLAIN (ANALYZE, BUFFERS)
SELECT t.id_transaction AS id,
       t.transaction_at AS transaction_at,
       t.amount AS amount,
       t.currency AS currency,
       t.status AS status,
       t.raw_data ->> 'type' AS type,
       t.raw_data ->> 'card_brand' AS card_brand,
       t.raw_data ->> 'masked_pan' AS masked_pan,
       t.raw_data ->> 'sales_channel' AS sales_channel,
       o.name AS outlet_name,
       te.terminal_id AS terminal_id,
       t.raw_data ->> 'auth_code' AS auth_code,
       t.raw_data ->> 'rrn' AS rrn
FROM transaction t
         JOIN terminal te ON te.id_terminal = t.id_terminal
         JOIN outlet o ON o.id_outlet = te.id_outlet
         JOIN merchant m ON m.id_merchant = o.id_merchant
WHERE m.id_organisation = :org_id
  AND o.id_merchant = :merchant_id
  AND t.transaction_at >= TIMESTAMPTZ '2025-11-01 00:00 Europe/Zagreb'
  AND t.transaction_at < TIMESTAMPTZ '2026-12-01 00:00 Europe/Zagreb'
  AND (t.currency = 'EUR')
ORDER BY t.transaction_at ASC, t.id_transaction ASC
LIMIT 100 OFFSET :last_offset;
