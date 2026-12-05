CREATE TABLE animal ( 
codigo BIGSERIAL PRIMARY KEY, 
nome VARCHAR(100) NOT NULL, 
nome_tutor VARCHAR(120) NOT NULL, 
cpf_tutor VARCHAR(14) NOT NULL, 
contato_tutor VARCHAR(30) NOT NULL, 
especie_porte VARCHAR(30) NOT NULL, -- FELINO, CANINO_PEQUENO, CANINO_GRANDE, SILVESTRE 
situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO' 
);

CREATE TABLE baia ( 
codigo BIGSERIAL PRIMARY KEY, 
identificacao VARCHAR(30) NOT NULL UNIQUE, 
tipo VARCHAR(30) NOT NULL, -- COMUM, ISOLAMENTO, UTI 
ocupada BOOLEAN NOT NULL DEFAULT FALSE, 
situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO' 
);

CREATE TABLE internacao ( 
codigo BIGSERIAL PRIMARY KEY, 
cod_animal BIGINT NOT NULL REFERENCES animal(codigo), 
cod_baia BIGINT NOT NULL REFERENCES baia(codigo), 
veterinario_responsavel VARCHAR(120) NOT NULL, 
data_entrada DATE NOT NULL, 
hora_entrada TIME NOT NULL, 
data_saida DATE, 
hora_saida TIME, 
status VARCHAR(20) NOT NULL DEFAULT 'ATIVA', -- ATIVA, ALTA_MEDICA, OBITO 
valor_total_faturado NUMERIC(10, 2) DEFAULT 0.00 
);

CREATE TABLE procedimento_realizado ( 
codigo BIGSERIAL PRIMARY KEY, 
cod_internacao BIGINT NOT NULL REFERENCES internacao(codigo), 
tipo VARCHAR(30) NOT NULL, -- MEDICACAO, EXAME_IMAGEM, CIRURGIA 
descricao VARCHAR(200) NOT NULL, 
data_hora TIMESTAMP NOT NULL, 
valor_base NUMERIC(10, 2) NOT NULL 
);

INSERT INTO animal
    (nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao)
VALUES
    ('Luna',   'Marina Alves',   '000.000.000-01', '(11) 90000-0001', 'FELINO',          'ATIVO'),
    ('Thor',   'Rafael Costa',   '000.000.000-02', '(11) 90000-0002', 'CANINO_GRANDE',   'ATIVO'),
    ('Pipoca', 'Clara Mendes',   '000.000.000-03', '(21) 90000-0003', 'CANINO_PEQUENO',  'ATIVO'),
    ('Nino',   'João Ribeiro',   '000.000.000-04', '(31) 90000-0004', 'FELINO',          'ATIVO'),
    ('Jade',   'Bianca Souza',   '000.000.000-05', '(41) 90000-0005', 'SILVESTRE',       'ATIVO');

INSERT INTO baia (identificacao, tipo, ocupada, situacao)
VALUES
    ('A-01', 'COMUM',       TRUE,  'ATIVO'),
    ('A-02', 'COMUM',       FALSE,  'ATIVO'),
    ('I-01', 'ISOLAMENTO',  TRUE,  'ATIVO'),
    ('U-01', 'UTI',         TRUE, 'ATIVO'),
    ('A-03', 'COMUM',       FALSE, 'ATIVO');

INSERT INTO internacao
    (cod_animal, cod_baia, veterinario_responsavel,
     data_entrada, hora_entrada, data_saida, hora_saida,
     status, valor_total_faturado)
VALUES
    (1, 1, 'Dra. Ana Martins',  '2026-03-10', '09:30', NULL,         NULL,    'ATIVA',      0.00),
    (2, 2, 'Dr. Paulo Nunes',   '2026-03-12', '14:15', '2026-03-15', '10:00', 'ALTA_MEDICA', 1795.00),
    (3, 3, 'Dra. Luiza Freitas','2026-03-14', '08:00', NULL,         NULL,    'ATIVA',      0.00),
    (4, 5, 'Dr. Paulo Nunes',   '2026-03-01', '11:20', '2026-03-03', '16:45', 'ALTA_MEDICA', 510.00),
    (5, 4, 'Dra. Ana Martins',  '2026-03-16', '18:10', NULL,         NULL,    'ATIVA',      0.00);

INSERT INTO procedimento_realizado
    (cod_internacao, tipo, descricao, data_hora, valor_base)
VALUES
    (1, 'EXAME_IMAGEM', 'Radiografia de tórax',          '2026-03-10 10:15', 180.00),
    (1, 'MEDICACAO',    'Medicação prescrita',            '2026-03-10 11:00',  45.50),
    (2, 'EXAME_IMAGEM', 'Ultrassonografia abdominal',     '2026-03-12 15:00', 220.00),
    (2, 'MEDICACAO',    'Medicação pós-operatória',       '2026-03-13 09:30',  80.00),
    (2, 'CIRURGIA',     'Procedimento cirúrgico',         '2026-03-13 11:00', 500.00),
    (3, 'MEDICACAO',    'Tratamento inicial',             '2026-03-14 08:45',  65.00),
    (4, 'EXAME_IMAGEM', 'Radiografia de controle',        '2026-03-01 12:00', 160.00),
    (4, 'MEDICACAO',    'Medicação durante internação',  '2026-03-02 09:00',  75.00),
    (5, 'EXAME_IMAGEM', 'Avaliação de imagem',             '2026-03-16 19:00', 240.00);
