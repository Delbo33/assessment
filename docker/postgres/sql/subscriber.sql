INSERT INTO subscriber (msisdn,
                        voice_rate_plan_id,
                        sms_rate_plan_id,
                        data_rate_plan_id,
                        credit,
                        version)
SELECT '39123456' || LPAD(g::text, 3, '0') AS msisdn,
       ((g - 1) % 10 + 1) AS voice_rate_plan_id, ((g - 1) % 10 + 1) AS sms_rate_plan_id, ((g - 1) % 10 + 1) AS data_rate_plan_id, (floor(random() * 20000))::bigint AS credit, 0 AS version
FROM generate_series(1, 100) g;