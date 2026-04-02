INSERT INTO rate_plan (plan_type, cost)
VALUES ('FIXED', 100),
       ('FIXED', 150),
       ('FIXED', 200),
       ('FIXED', 75),
       ('FIXED', 125);

INSERT INTO rate_plan (plan_type, brackets)
VALUES ('BRACKET', jsonb '[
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
]');