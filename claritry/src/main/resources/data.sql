
INSERT IGNORE INTO carta (codigo, nombre, tipo, valor, imagen) VALUES
('F01', 'Tijeras Mágicas',        'TIJERA', 8, '/img/criaturas/piedrapapeltijera/tijeraHarryPotter.jpg'),
('F02', 'Tijeras de Podar',       'TIJERA', 8, '/img/criaturas/piedrapapeltijera/tijeraPodar.webp'),
('F03', 'Tijeras Otakus',    'TIJERA', 6, '/img/criaturas/piedrapapeltijera/tijerasOtakus.webp'),
('F04', 'Scizor',      'TIJERA', 4, '/img/criaturas/piedrapapeltijera/tijerasPokemon.png'),
('F05', 'El bicho ese del Silksong',         'TIJERA', 5, '/img/criaturas/piedrapapeltijera/tijerasSilksong.png'),
('F06', 'Tijeras Escolares',      'TIJERA', 3, '/img/criaturas/piedrapapeltijera/tijerasEscolares.png'),
('A01', 'La roca',       'PIEDRA',  9, '/img/criaturas/piedrapapeltijera/rocaLaroca.png'),
('A02', 'La piedra filosofal',     'PIEDRA',  6, '/img/criaturas/piedrapapeltijera/piedraFilosofal.jpg'),
('A03', 'Ehhh!! Lapislazuli!!!',      'PIEDRA',  3, '/img/criaturas/piedrapapeltijera/piedraLapislazuli.webp'),
('A04', 'La cosa', 'PIEDRA',  8, '/img/criaturas/piedrapapeltijera/rocaLacosa.webp'),
('A05', 'El pedrolo ese de Matalascañas',     'PIEDRA',  6, '/img/criaturas/piedrapapeltijera/piedraMatalascanias.jpg'),
('A06', 'La piedra Rosetta',        'PIEDRA',  4, '/img/criaturas/piedrapapeltijera/piedraRoseta.jpg'),
('P01', 'El libro Troll',       'PAPEL', 4, '/img/criaturas/piedrapapeltijera/papelBiblia.jpg'),
('P02', 'Papel de Víctima',       'PAPEL', 7, '/img/criaturas/piedrapapeltijera/papelVictima.jpg'),
('P03', 'JUMPSCARE!',      'PAPEL', 6, '/img/criaturas/piedrapapeltijera/papelJumpscare.jpg'),
('P04', 'Papel Higiénico',  'PAPEL', 5, '/img/criaturas/piedrapapeltijera/papelHigienico.jpg'),
('P05', 'N Pass',     'PAPEL', 6, '/img/criaturas/piedrapapeltijera/papelNpass.jpg'),
('P06', 'Papel de Fumar',      'PAPEL', 3, '/img/criaturas/piedrapapeltijera/papelFumar.jpg');


INSERT IGNORE INTO mazo (codigo, nombre, predefinido) VALUES
('FURIA',      'Furia Elemental',       TRUE),
('GUARDIANES', 'Guardianes del Nexus',  TRUE),
('EQUILIBRIO', 'Equilibrio Primordial', TRUE);

INSERT IGNORE INTO mazo_carta (mazo_id, carta_id)
SELECT m.id, c.id
FROM mazo m
JOIN carta c ON (m.codigo, c.codigo) IN (
    ('FURIA','F01'), ('FURIA','F03'), ('FURIA','F05'), ('FURIA','A02'),
    ('FURIA','A05'), ('FURIA','P02'), ('FURIA','P03'), ('FURIA','P05'),
    ('GUARDIANES','F04'), ('GUARDIANES','F05'), ('GUARDIANES','A03'), ('GUARDIANES','A04'),
    ('GUARDIANES','A05'), ('GUARDIANES','P01'), ('GUARDIANES','P04'), ('GUARDIANES','P05'),
    ('EQUILIBRIO','F02'), ('EQUILIBRIO','F04'), ('EQUILIBRIO','F05'), ('EQUILIBRIO','A02'),
    ('EQUILIBRIO','A03'), ('EQUILIBRIO','P03'), ('EQUILIBRIO','P04'), ('EQUILIBRIO','P05')
);
