-- Usuários iniciais (IDs gerados: 1 a 5)
INSERT INTO public.usuario (id, nome_usuario, senha, papel) VALUES
(1, 'ana.silva', '123456', 'CLIENTE'),
(2, 'carlos.santos', '123456', 'CLIENTE'),
(3, 'mariana.oliveira', '123456', 'CLIENTE'),
(4, 'admin', '123456', 'ADMIN'),
(5, 'funcionario', '123456', 'FUNCIONARIO');

-- Clientes associados aos respectivos usuários pelos IDs 1, 2 e 3
INSERT INTO public.cliente (id, nome, cnh, data_nascimento, telefone, status) VALUES
(1, 'Ana Carolina Silva', '12345678901', '1995-04-12', '(34) 99123-4567', 'ATIVO'),
(2, 'Carlos Eduardo Santos', '98765432100', '1988-10-25', '(34) 98877-6655', 'ATIVO'),
(3, 'Mariana Gomes Oliveira', '55443322119', '2001-07-08', '(34) 99765-4321', 'ATIVO');

ALTER SEQUENCE usuario_id_seq RESTART WITH 6;

-- Aluguel 1: Em andamento (A PAGAR) com o Carro 8 (Renault Duster)
INSERT INTO public.aluguel (id, cliente_id, carro_id, valor_diaria, data_aluguel, data_retorno, valor_total, pago, status) VALUES
(1, 1, 8, 190.00, CURRENT_DATE - 3, NULL, NULL, false, 'ATIVO');

-- Aluguel 2: Concluído e devolvido (PAGO) com o Carro 1 (Fiat Mobi)
INSERT INTO public.aluguel (id, cliente_id, carro_id, valor_diaria, data_aluguel, data_retorno, valor_total, pago, status) VALUES
(2, 2, 1, 95.00, CURRENT_DATE - 10, CURRENT_DATE - 6, 380.00, true, 'ATIVO');

ALTER SEQUENCE aluguel_id_seq RESTART WITH 3;
