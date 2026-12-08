PRAGMA foreign_keys = ON;
BEGIN;
INSERT INTO pacientes(nome,idade,historico_lesoes,plano_tratamento,progresso) VALUES
('Ana Demo',28,'Desconforto no ombro','Mobilidade e fortalecimento','Maior amplitude relatada'),
('Bruno Demo',32,'Entorse antiga','Equilíbrio e estabilidade','Em acompanhamento'),
('Carla Demo',25,'Sobrecarga lombar','Controle motor','Sem alteração registrada'),
('Diego Demo',37,'Desconforto no joelho','Fortalecimento gradual','Melhora relatada'),
('Eva Demo',30,'Sem lesão relatada','Recovery esportivo','Avaliação inicial');
INSERT INTO fisioterapeutas(nome,registro_profissional,especialidade) VALUES
('Marina Demo','DEMO-001','Fisioterapia esportiva'),('Rafael Demo','DEMO-002','Ortopedia'),('Lia Demo','DEMO-003','Recovery');
INSERT INTO sessoes(paciente_id,fisioterapeuta_id,data,hora,anotacoes,status) SELECT p.id,f.id,date('now','localtime','-5 day'),'09:00','Avaliação inicial fictícia','Realizada' FROM pacientes p CROSS JOIN fisioterapeutas f WHERE p.nome='Ana Demo' AND f.registro_profissional='DEMO-001';
INSERT INTO sessoes(paciente_id,fisioterapeuta_id,data,hora,anotacoes,status) SELECT p.id,f.id,date('now','localtime','-2 day'),'10:00','Mobilidade acompanhada','Realizada' FROM pacientes p CROSS JOIN fisioterapeutas f WHERE p.nome='Ana Demo' AND f.registro_profissional='DEMO-001';
INSERT INTO sessoes(paciente_id,fisioterapeuta_id,data,hora,anotacoes,status) SELECT p.id,f.id,date('now','localtime','-3 day'),'09:00','Treino de equilíbrio','Realizada' FROM pacientes p CROSS JOIN fisioterapeutas f WHERE p.nome='Bruno Demo' AND f.registro_profissional='DEMO-002';
INSERT INTO sessoes(paciente_id,fisioterapeuta_id,data,hora,anotacoes,status) SELECT p.id,f.id,date('now','localtime','-1 day'),'14:00','Reagendamento solicitado','Cancelada' FROM pacientes p CROSS JOIN fisioterapeutas f WHERE p.nome='Carla Demo' AND f.registro_profissional='DEMO-003';
INSERT INTO sessoes(paciente_id,fisioterapeuta_id,data,hora,anotacoes,status) SELECT p.id,f.id,date('now','localtime','+1 day'),'09:00','Avaliação','Agendada' FROM pacientes p CROSS JOIN fisioterapeutas f WHERE p.nome='Diego Demo' AND f.registro_profissional='DEMO-002';
INSERT INTO sessoes(paciente_id,fisioterapeuta_id,data,hora,anotacoes,status) SELECT p.id,f.id,date('now','localtime','+2 day'),'15:00','Recovery','Agendada' FROM pacientes p CROSS JOIN fisioterapeutas f WHERE p.nome='Eva Demo' AND f.registro_profissional='DEMO-003';
INSERT INTO sessoes(paciente_id,fisioterapeuta_id,data,hora,anotacoes,status) SELECT p.id,f.id,date('now','localtime','+3 day'),'10:00','Retorno','Agendada' FROM pacientes p CROSS JOIN fisioterapeutas f WHERE p.nome='Ana Demo' AND f.registro_profissional='DEMO-001';
INSERT INTO sessoes(paciente_id,fisioterapeuta_id,data,hora,anotacoes,status) SELECT p.id,f.id,date('now','localtime','+4 day'),'11:00','Retorno','Agendada' FROM pacientes p CROSS JOIN fisioterapeutas f WHERE p.nome='Carla Demo' AND f.registro_profissional='DEMO-003';
INSERT INTO exercicios(nome,descricao,grupo_muscular,dificuldade) VALUES
('Mobilidade de ombro','Movimento controlado','Ombros','Iniciante'),('Ponte de quadril','Elevação controlada','Glúteos','Iniciante'),('Equilíbrio unilateral','Apoio em uma perna','Membros inferiores','Intermediário'),('Mobilidade torácica','Rotação controlada','Tronco','Iniciante'),('Agachamento assistido','Movimento com apoio','Quadríceps','Intermediário'),('Estabilidade dinâmica','Controle de movimento','Core','Avançado');
INSERT INTO equipamentos(nome,quantidade,disponibilidade) VALUES ('Rolo de liberação',4,'Disponível'),('Faixa elástica',8,'Disponível'),('Maca',2,'Disponível'),('Bola de exercício',3,'Disponível'),('Bicicleta ergométrica',1,'Manutenção');
COMMIT;
