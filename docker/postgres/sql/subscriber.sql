INSERT INTO subscriber (msisdn,
                        voice_rate_plan_id,
                        sms_rate_plan_id,
                        data_rate_plan_id,
                        credit,
                        version)
SELECT
    '3912345' || LPAD(g::text, 4, '0') AS msisdn,

    ((g - 1) % 20 + 1) AS voice_rate_plan_id,
    ((g % 20) + 1) AS sms_rate_plan_id,
    (((g + 5) % 20) + 1) AS data_rate_plan_id,

    (500 + floor(random() * 19500))::bigint AS credit,
    0 AS version
FROM generate_series(1, 1000) g;