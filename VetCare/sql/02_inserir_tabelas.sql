INSERT INTO animal
    (codigo, nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao)
VALUES
    (1, 'Luna',   'Marina Alves',   '000.000.000-01', '(11) 90000-0001', 'FELINO',          'ATIVO'),
    (2, 'Thor',   'Rafael Costa',   '000.000.000-02', '(11) 90000-0002', 'CANINO_GRANDE',   'ATIVO'),
    (3, 'Pipoca', 'Clara Mendes',   '000.000.000-03', '(21) 90000-0003', 'CANINO_PEQUENO',  'ATIVO'),
    (4, 'Nino',   'João Ribeiro',   '000.000.000-04', '(31) 90000-0004', 'FELINO',          'ATIVO'),
    (5, 'Jade',   'Bianca Souza',   '000.000.000-05', '(41) 90000-0005', 'SILVESTRE',       'ATIVO');

INSERT INTO baia (codigo, identificacao, tipo, ocupada, situacao)
VALUES
    (1, 'A-01', 'COMUM',       TRUE,  'ATIVO'),
    (2, 'A-02', 'COMUM',       TRUE,  'ATIVO'),
    (3, 'I-01', 'ISOLAMENTO',  TRUE,  'ATIVO'),
    (4, 'U-01', 'UTI',         FALSE, 'ATIVO'),
    (5, 'A-03', 'COMUM',       FALSE, 'ATIVO');

INSERT INTO internacao
    (codigo, cod_animal, cod_baia, veterinario_responsavel,
     data_entrada, hora_entrada, data_saida, hora_saida,
     status, valor_total_faturado)
VALUES
    (1, 1, 1, 'Dra. Ana Martins',  '2026-03-10', '09:30', NULL,         NULL,    'ATIVA',      0.00),
    (2, 2, 2, 'Dr. Paulo Nunes',   '2026-03-12', '14:15', '2026-03-15', '10:00', 'ALTA_MEDICA', 850.00),
    (3, 3, 3, 'Dra. Luiza Freitas','2026-03-14', '08:00', NULL,         NULL,    'ATIVA',      0.00),
    (4, 4, 5, 'Dr. Paulo Nunes',   '2026-03-01', '11:20', '2026-03-03', '16:45', 'ALTA_MEDICA', 420.00),
    (5, 5, 4, 'Dra. Ana Martins',  '2026-03-16', '18:10', NULL,         NULL,    'ATIVA',      0.00);

INSERT INTO procedimento_realizado
    (codigo, cod_internacao, tipo, descricao, data_hora, valor_base)
VALUES
    (1, 1, 'EXAME_IMAGEM', 'Radiografia de tórax',          '2026-03-10 10:15', 180.00),
    (2, 1, 'MEDICACAO',    'Medicação prescrita',            '2026-03-10 11:00',  45.50),
    (3, 2, 'EXAME_IMAGEM', 'Ultrassonografia abdominal',     '2026-03-12 15:00', 220.00),
    (4, 2, 'MEDICACAO',    'Medicação pós-operatória',       '2026-03-13 09:30',  80.00),
    (5, 2, 'CIRURGIA',     'Procedimento cirúrgico',         '2026-03-13 11:00', 500.00),
    (6, 3, 'MEDICACAO',    'Tratamento inicial',             '2026-03-14 08:45',  65.00),
    (7, 4, 'EXAME_IMAGEM', 'Radiografia de controle',        '2026-03-01 12:00', 160.00),
    (8, 4, 'MEDICACAO',    'Medicação durante internação',  '2026-03-02 09:00',  75.00),
    (9, 5, 'EXAME_IMAGEM', 'Avaliação de imagem',             '2026-03-16 19:00', 240.00);
