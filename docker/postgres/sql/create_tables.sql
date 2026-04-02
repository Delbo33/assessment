CREATE TABLE IF NOT EXISTS rate_plan (
    id
    BIGSERIAL
    PRIMARY
    KEY,
    plan_type
    VARCHAR (
    50
) NOT NULL,
    cost NUMERIC (
    19,
    2
),
    brackets JSONB
    );

CREATE TABLE IF NOT EXISTS subscriber (
    msisdn
    VARCHAR (
    20
) PRIMARY KEY,
    voice_rate_plan_id BIGINT NOT NULL,
    sms_rate_plan_id BIGINT NOT NULL,
    data_rate_plan_id BIGINT NOT NULL,
    credit BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
    );


-- Validate brackets:
-- 1) each record has to contain a bracket with non null startUnits,endUnits and costPerUnit.
-- 2) each record has to contain a bracket that starts from 0 and a bracket that has the highest startUnits and no endUnits specified
-- 3) Brackets in the same record needs to be contiguos, i.e. : [{startUnits: 0, endUnits: 100}, {startUnits: 200, endUnits: 300}] is not valid,
-- Validate fixed:
-- 1) each record has to contain a cost >0 and not null
CREATE
OR REPLACE FUNCTION validate_rate_plan() RETURNS trigger AS $$
DECLARE
b jsonb;
    prev_end
int := -1;
    curr_start
int;
    curr_end
int;
    has_start_zero
boolean := false;
    null_end_count
int := 0;
BEGIN
    RAISE
NOTICE 'Starting validation for rate plan type: %', NEW.plan_type;

    IF
NEW.plan_type = 'FIXED' THEN
        IF NEW.cost IS NULL OR NEW.cost <= 0 THEN
            RAISE EXCEPTION 'FIXED: "cost" should be > 0 (found: %)', NEW.cost;
END IF;
RETURN NEW;
END IF;

    IF
NEW.plan_type = 'BRACKET' THEN
        IF NEW.brackets IS NULL OR jsonb_array_length(NEW.brackets) = 0 THEN
            RAISE EXCEPTION 'BRACKET: "brackets" must not be empty';
END IF;

FOR b IN
SELECT *
FROM jsonb_array_elements(NEW.brackets) LOOP curr_start := (b->>'startUnits')::int;

IF
curr_start IS NULL OR (b->'costPerUnit') IS NULL THEN
                RAISE EXCEPTION 'BRACKET: tartUnits and costPerUnit must not be null. actual: %', b;
END IF;

            IF
curr_start = 0 THEN has_start_zero := true;
END IF;

            IF
prev_end >= 0 AND curr_start != prev_end + 1 THEN
                RAISE EXCEPTION 'BRACKET: Contiguity problem previous startUnits %, current %', prev_end + 1, curr_start;
END IF;

            IF
b->'endUnits' IS NULL OR (b->>'endUnits') IS NULL THEN
                null_end_count := null_end_count + 1;
ELSE
                curr_end := (b->>'endUnits')::int;
                IF
curr_start > curr_end THEN
                    RAISE EXCEPTION 'BRACKET: startUnits (%) > endUnits (%)', curr_start, curr_end;
END IF;
                prev_end
:= curr_end;
END IF;
END LOOP;

        IF
null_end_count != 1 THEN
            RAISE EXCEPTION 'BRACKET: there can be one and only one bracket with null endUnits. Found: %', null_end_count;
END IF;

        IF
NOT has_start_zero THEN
            RAISE EXCEPTION 'BRACKET: initial bracket missing';
END IF;
END IF;

RETURN NEW;
END;
$$
LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_validate_rate_plan ON rate_plan;
CREATE TRIGGER trigger_validate_rate_plan
    BEFORE INSERT OR
UPDATE ON rate_plan
    FOR EACH ROW
    EXECUTE FUNCTION validate_rate_plan();