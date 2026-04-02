INSERT INTO rate_plan (plan_type, cost)
VALUES
    ('FIXED', 100),
    ('FIXED', 150),
    ('FIXED', 200),
    ('FIXED', 75),
    ('FIXED', 125),
    ('FIXED', 50),
    ('FIXED', 180),
    ('FIXED', 220),
    ('FIXED', 90),
    ('FIXED', 300);

INSERT INTO rate_plan (plan_type, brackets)
VALUES
    ('BRACKET', jsonb '[
        {"startUnits":0,"endUnits":100,"costPerUnit":100},
        {"startUnits":101,"endUnits":500,"costPerUnit":85},
        {"startUnits":501,"endUnits":null,"costPerUnit":70}
    ]'),
    ('BRACKET', jsonb '[
        {"startUnits":0,"endUnits":50,"costPerUnit":200},
        {"startUnits":51,"endUnits":200,"costPerUnit":150},
        {"startUnits":201,"endUnits":null,"costPerUnit":120}
    ]'),
    ('BRACKET', jsonb '[
        {"startUnits":0,"endUnits":100,"costPerUnit":120},
        {"startUnits":101,"endUnits":300,"costPerUnit":100},
        {"startUnits":301,"endUnits":null,"costPerUnit":90}
    ]'),
    ('BRACKET', jsonb '[
        {"startUnits":0,"endUnits":150,"costPerUnit":90},
        {"startUnits":151,"endUnits":400,"costPerUnit":70},
        {"startUnits":401,"endUnits":null,"costPerUnit":50}
    ]'),
    ('BRACKET', jsonb '[
        {"startUnits":0,"endUnits":200,"costPerUnit":100},
        {"startUnits":201,"endUnits":600,"costPerUnit":85},
        {"startUnits":601,"endUnits":null,"costPerUnit":75}
    ]'),
    ('BRACKET', jsonb '[
        {"startUnits":0,"endUnits":1000,"costPerUnit":50},
        {"startUnits":1001,"endUnits":null,"costPerUnit":40}
    ]'),
    ('BRACKET', jsonb '[
        {"startUnits":0,"endUnits":500,"costPerUnit":150},
        {"startUnits":501,"endUnits":2000,"costPerUnit":110},
        {"startUnits":2001,"endUnits":null,"costPerUnit":80}
    ]'),
    ('BRACKET', jsonb '[
        {"startUnits":0,"endUnits":300,"costPerUnit":110},
        {"startUnits":301,"endUnits":800,"costPerUnit":95},
        {"startUnits":801,"endUnits":null,"costPerUnit":85}
    ]'),
    ('BRACKET', jsonb '[
        {"startUnits":0,"endUnits":20,"costPerUnit":500},
        {"startUnits":21,"endUnits":100,"costPerUnit":400},
        {"startUnits":101,"endUnits":null,"costPerUnit":300}
    ]'),
    ('BRACKET', jsonb '[
        {"startUnits":0,"endUnits":10000,"costPerUnit":10},
        {"startUnits":10001,"endUnits":50000,"costPerUnit":8},
        {"startUnits":50001,"endUnits":null,"costPerUnit":5}
    ]');