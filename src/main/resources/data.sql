-- =====================================================================
-- Novas colunas da tabela PRODUTO (sintaxe aceita pelo H2 e pelo PostgreSQL).
-- O Hibernate (ddl-auto=update) já cria as colunas a partir da entidade;
-- os ALTER abaixo garantem o mesmo esquema em bancos que já existiam e
-- não fazem nada quando a coluna já está lá (IF NOT EXISTS).
-- =====================================================================
ALTER TABLE produto ADD COLUMN IF NOT EXISTS status BOOLEAN DEFAULT TRUE NOT NULL;
ALTER TABLE produto ADD COLUMN IF NOT EXISTS cor VARCHAR(50);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS colecao VARCHAR(40);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS imagem_frente VARCHAR(255);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS imagem_costas VARCHAR(255);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS imagem_modelo VARCHAR(255);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS imagem_guia_tamanhos VARCHAR(255);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS categoria VARCHAR(20);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS genero VARCHAR(20);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS outlet BOOLEAN DEFAULT FALSE NOT NULL;
ALTER TABLE produto ADD COLUMN IF NOT EXISTS desconto_outlet INTEGER;

-- Cartões salvos: o token do Asaas era único na tabela inteira, mas no sandbox o mesmo cartão gera o mesmo token em
-- contas diferentes (e a 2ª conta não conseguia salvar). Agora é único por conta (uk_cartao_salvo_usuario_token, na entidade).
ALTER TABLE cartao_salvo DROP CONSTRAINT IF EXISTS ukf2hbpqiprlysaghfqvyv1f401;
ALTER TABLE cartao_salvo DROP CONSTRAINT IF EXISTS cartao_salvo_asaas_token_key;

-- =====================================================================
-- Carga inicial do catálogo Caveira 3D: 8 estátuas, bustos e miniaturas de personagens originais (exemplos), cada um
-- em 3 cores (Cinza e Branco em PLA; Dourado em PLA Silk, R$ 5,00 a mais), 6 impressoras e 13 carretéis de filamento (FusionX, Elegoo e Bambu Lab).
-- Preços de exemplo: a loja confere e ajusta no painel.
-- INSERT ... WHERE NOT EXISTS: só cria o produto que ainda não existe (o nome é único). Produto que já está
-- no banco NÃO é alterado: preço, status, cor etc. editados pelo admin sobrevivem a reinícios. H2 e PostgreSQL.
-- Coleções: IMPRESSORAS, FILAMENTOS e PECAS (Produto.COLECAO_*). outlet = TRUE aparece só na página Outlet.
-- Foto: uma por cor (imagem_frente); sem verso, a galeria e o card mostram só a frente.
-- =====================================================================
INSERT INTO produto (nome, tamanho, preco, tipo, imagem_frente, status, cor, categoria, genero, colecao, outlet, desconto_outlet, descricao)
SELECT v.* FROM (VALUES
    ('Estátua Cavaleiro Rúnico Cinza', 'P,M,G', 129.90, 'PLA', 'cavaleiro-runico-cinza.jpg', TRUE, 'Cinza', 'ESTATUA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Cavaleiro de armadura com runas gravadas no escudo e espada apoiada no chão. Base redonda texturizada. Em PLA cinza, ótimo para pintar.'),
    ('Estátua Cavaleiro Rúnico Branco', 'P,M,G', 129.90, 'PLA', 'cavaleiro-runico-branco.jpg', TRUE, 'Branco', 'ESTATUA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Cavaleiro de armadura com runas gravadas no escudo e espada apoiada no chão. Base redonda texturizada.'),
    ('Estátua Cavaleiro Rúnico Dourado', 'P,M,G', 134.90, 'PLA Silk', 'cavaleiro-runico-dourado.jpg', TRUE, 'Dourado', 'ESTATUA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Cavaleiro de armadura com runas gravadas no escudo e espada apoiada no chão. Base redonda texturizada. Em PLA Silk dourado, com brilho acetinado.'),
    ('Estátua Dragão Ancestral Cinza', 'P,M,G', 149.90, 'PLA', 'dragao-ancestral-cinza.jpg', TRUE, 'Cinza', 'ESTATUA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Dragão de asas abertas sobre uma rocha, com escamas detalhadas e cauda enrolada na base. Em PLA cinza, ótimo para pintar.'),
    ('Estátua Dragão Ancestral Branco', 'P,M,G', 149.90, 'PLA', 'dragao-ancestral-branco.jpg', TRUE, 'Branco', 'ESTATUA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Dragão de asas abertas sobre uma rocha, com escamas detalhadas e cauda enrolada na base.'),
    ('Estátua Dragão Ancestral Dourado', 'P,M,G', 154.90, 'PLA Silk', 'dragao-ancestral-dourado.jpg', TRUE, 'Dourado', 'ESTATUA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Dragão de asas abertas sobre uma rocha, com escamas detalhadas e cauda enrolada na base. Em PLA Silk dourado, com brilho acetinado.'),
    ('Estátua Samurai Raposa Cinza', 'P,M,G', 129.90, 'PLA', 'samurai-raposa-cinza.jpg', TRUE, 'Cinza', 'ESTATUA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Raposa samurai em posição de guarda, com quimono, armadura leve e katana. Em PLA cinza, ótimo para pintar.'),
    ('Estátua Samurai Raposa Branco', 'P,M,G', 129.90, 'PLA', 'samurai-raposa-branco.jpg', TRUE, 'Branco', 'ESTATUA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Raposa samurai em posição de guarda, com quimono, armadura leve e katana.'),
    ('Estátua Samurai Raposa Dourado', 'P,M,G', 134.90, 'PLA Silk', 'samurai-raposa-dourado.jpg', TRUE, 'Dourado', 'ESTATUA', 'UNISSEX', 'PECAS', TRUE, 10, 'Raposa samurai em posição de guarda, com quimono, armadura leve e katana. Em PLA Silk dourado, com brilho acetinado.'),
    ('Busto Pirata Caveira Cinza', 'Único', 89.90, 'PLA', 'pirata-caveira-cinza.jpg', TRUE, 'Cinza', 'BUSTO', 'UNISSEX', 'PECAS', FALSE, NULL, 'Caveira pirata de chapéu tricórnio e tapa-olho, com dentes de ouro esculpidos. Em PLA cinza, ótimo para pintar.'),
    ('Busto Pirata Caveira Branco', 'Único', 89.90, 'PLA', 'pirata-caveira-branco.jpg', TRUE, 'Branco', 'BUSTO', 'UNISSEX', 'PECAS', FALSE, NULL, 'Caveira pirata de chapéu tricórnio e tapa-olho, com dentes de ouro esculpidos.'),
    ('Busto Pirata Caveira Dourado', 'Único', 94.90, 'PLA Silk', 'pirata-caveira-dourado.jpg', TRUE, 'Dourado', 'BUSTO', 'UNISSEX', 'PECAS', FALSE, NULL, 'Caveira pirata de chapéu tricórnio e tapa-olho, com dentes de ouro esculpidos. Em PLA Silk dourado, com brilho acetinado.'),
    ('Busto Astronauta Explorador Cinza', 'Único', 89.90, 'PLA', 'astronauta-explorador-cinza.jpg', TRUE, 'Cinza', 'BUSTO', 'UNISSEX', 'PECAS', FALSE, NULL, 'Astronauta de capacete com viseira espelhada e emblema de missão no peito. Em PLA cinza, ótimo para pintar.'),
    ('Busto Astronauta Explorador Branco', 'Único', 89.90, 'PLA', 'astronauta-explorador-branco.jpg', TRUE, 'Branco', 'BUSTO', 'UNISSEX', 'PECAS', FALSE, NULL, 'Astronauta de capacete com viseira espelhada e emblema de missão no peito.'),
    ('Busto Astronauta Explorador Dourado', 'Único', 94.90, 'PLA Silk', 'astronauta-explorador-dourado.jpg', TRUE, 'Dourado', 'BUSTO', 'UNISSEX', 'PECAS', FALSE, NULL, 'Astronauta de capacete com viseira espelhada e emblema de missão no peito. Em PLA Silk dourado, com brilho acetinado.'),
    ('Busto Bruxa da Floresta Cinza', 'Único', 89.90, 'PLA', 'bruxa-da-floresta-cinza.jpg', TRUE, 'Cinza', 'BUSTO', 'UNISSEX', 'PECAS', FALSE, NULL, 'Bruxa de chapéu pontudo com folhas e cogumelos crescendo na aba. Em PLA cinza, ótimo para pintar.'),
    ('Busto Bruxa da Floresta Branco', 'Único', 89.90, 'PLA', 'bruxa-da-floresta-branco.jpg', TRUE, 'Branco', 'BUSTO', 'UNISSEX', 'PECAS', TRUE, 10, 'Bruxa de chapéu pontudo com folhas e cogumelos crescendo na aba.'),
    ('Busto Bruxa da Floresta Dourado', 'Único', 94.90, 'PLA Silk', 'bruxa-da-floresta-dourado.jpg', TRUE, 'Dourado', 'BUSTO', 'UNISSEX', 'PECAS', FALSE, NULL, 'Bruxa de chapéu pontudo com folhas e cogumelos crescendo na aba. Em PLA Silk dourado, com brilho acetinado.'),
    ('Miniatura Golem de Pedra Cinza', 'Único', 39.90, 'PLA', 'golem-de-pedra-cinza.jpg', TRUE, 'Cinza', 'MINIATURA', 'UNISSEX', 'PECAS', TRUE, 15, 'Golem de pedra para RPG de mesa, escala 32 mm, com musgo e cristais nos ombros. Em PLA cinza, ótimo para pintar.'),
    ('Miniatura Golem de Pedra Branco', 'Único', 39.90, 'PLA', 'golem-de-pedra-branco.jpg', TRUE, 'Branco', 'MINIATURA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Golem de pedra para RPG de mesa, escala 32 mm, com musgo e cristais nos ombros.'),
    ('Miniatura Golem de Pedra Dourado', 'Único', 44.90, 'PLA Silk', 'golem-de-pedra-dourado.jpg', TRUE, 'Dourado', 'MINIATURA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Golem de pedra para RPG de mesa, escala 32 mm, com musgo e cristais nos ombros. Em PLA Silk dourado, com brilho acetinado.'),
    ('Miniatura Robô Sucata Cinza', 'Único', 39.90, 'PLA', 'robo-sucata-cinza.jpg', TRUE, 'Cinza', 'MINIATURA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Robô montado com sucata para RPG de mesa, escala 32 mm, com antena e braço de garra. Em PLA cinza, ótimo para pintar.'),
    ('Miniatura Robô Sucata Branco', 'Único', 39.90, 'PLA', 'robo-sucata-branco.jpg', TRUE, 'Branco', 'MINIATURA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Robô montado com sucata para RPG de mesa, escala 32 mm, com antena e braço de garra.'),
    ('Miniatura Robô Sucata Dourado', 'Único', 44.90, 'PLA Silk', 'robo-sucata-dourado.jpg', TRUE, 'Dourado', 'MINIATURA', 'UNISSEX', 'PECAS', FALSE, NULL, 'Robô montado com sucata para RPG de mesa, escala 32 mm, com antena e braço de garra. Em PLA Silk dourado, com brilho acetinado.'),
    ('Impressora 3D Creality Ender 3 V3 SE', 'Único', 1499.90, 'Nova', 'impressora-ender-3-v3-se.jpg', TRUE, NULL, 'IMPRESSORA', 'UNISSEX', 'IMPRESSORAS', FALSE, NULL, 'Impressora FDM de entrada com nivelamento automático e extrusora direta. Área de impressão 220 x 220 x 250 mm. Nova, com garantia.'),
    ('Impressora 3D Creality K1C', 'Único', 3999.90, 'Nova', 'impressora-creality-k1c.jpg', TRUE, NULL, 'IMPRESSORA', 'UNISSEX', 'IMPRESSORAS', FALSE, NULL, 'Impressora fechada de alta velocidade, pronta para PLA, PETG e filamentos com fibra. Área de impressão 220 x 220 x 250 mm. Nova, com garantia.'),
    ('Impressora 3D Bambu Lab A1', 'Único', 3799.90, 'Nova', 'impressora-bambu-a1.jpg', TRUE, NULL, 'IMPRESSORA', 'UNISSEX', 'IMPRESSORAS', FALSE, NULL, 'Impressora de mesa rápida e silenciosa, com calibração automática. Área de impressão 256 x 256 x 256 mm. Nova, com garantia.'),
    ('Impressora 3D Bambu Lab A1 Mini', 'Único', 2499.90, 'Nova', 'impressora-bambu-a1-mini.jpg', TRUE, NULL, 'IMPRESSORA', 'UNISSEX', 'IMPRESSORAS', FALSE, NULL, 'Versão compacta da A1, ideal para quem está começando. Área de impressão 180 x 180 x 180 mm. Nova, com garantia.'),
    ('Impressora 3D Creality Ender 3 V2 (Seminova)', 'Único', 899.90, 'Seminova', 'impressora-ender-3-v2-seminova.jpg', TRUE, NULL, 'IMPRESSORA', 'UNISSEX', 'IMPRESSORAS', TRUE, 10, 'Seminova revisada na oficina da Caveira 3D: bico, correias e mesa conferidos. Área de impressão 220 x 220 x 250 mm.'),
    ('Impressora 3D Creality K1 (Seminova)', 'Único', 2299.90, 'Seminova', 'impressora-creality-k1-seminova.jpg', TRUE, NULL, 'IMPRESSORA', 'UNISSEX', 'IMPRESSORAS', FALSE, NULL, 'Seminova revisada na oficina da Caveira 3D, com teste de impressão antes da entrega. Área de impressão 220 x 220 x 250 mm.'),
    ('Filamento PLA FusionX 1,75 mm 1 kg Preto', 'Único', 99.90, 'PLA', 'filamento-pla-preto.jpg', TRUE, 'Preto', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PLA 1,75 mm FusionX. Fácil de imprimir, ideal para peças decorativas e protótipos.'),
    ('Filamento PLA FusionX 1,75 mm 1 kg Branco', 'Único', 99.90, 'PLA', 'filamento-pla-branco.jpg', TRUE, 'Branco', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PLA 1,75 mm FusionX. Fácil de imprimir, ideal para peças decorativas e protótipos.'),
    ('Filamento PLA FusionX 1,75 mm 1 kg Vermelho', 'Único', 99.90, 'PLA', 'filamento-pla-vermelho.jpg', TRUE, 'Vermelho', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PLA 1,75 mm FusionX. Fácil de imprimir, ideal para peças decorativas e protótipos.'),
    ('Filamento PLA FusionX 1,75 mm 1 kg Azul', 'Único', 99.90, 'PLA', 'filamento-pla-azul.jpg', TRUE, 'Azul', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PLA 1,75 mm FusionX. Fácil de imprimir, ideal para peças decorativas e protótipos.'),
    ('Filamento PLA Elegoo Matte 1,75 mm 1 kg Preto', 'Único', 109.90, 'PLA', 'filamento-pla-matte-preto.jpg', TRUE, 'Preto', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PLA Matte 1,75 mm Elegoo, com acabamento fosco que disfarça as camadas.'),
    ('Filamento PLA Elegoo Matte 1,75 mm 1 kg Branco', 'Único', 109.90, 'PLA', 'filamento-pla-matte-branco.jpg', TRUE, 'Branco', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PLA Matte 1,75 mm Elegoo, com acabamento fosco que disfarça as camadas.'),
    ('Filamento PLA Elegoo Matte 1,75 mm 1 kg Cinza', 'Único', 109.90, 'PLA', 'filamento-pla-matte-cinza.jpg', TRUE, 'Cinza', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PLA Matte 1,75 mm Elegoo, com acabamento fosco que disfarça as camadas.'),
    ('Filamento PLA Bambu Lab Basic 1,75 mm 1 kg Preto', 'Único', 149.90, 'PLA', 'filamento-pla-bambu-preto.jpg', TRUE, 'Preto', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PLA Basic 1,75 mm Bambu Lab, com carretel reutilizável compatível com AMS.'),
    ('Filamento PLA Bambu Lab Basic 1,75 mm 1 kg Branco', 'Único', 149.90, 'PLA', 'filamento-pla-bambu-branco.jpg', TRUE, 'Branco', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PLA Basic 1,75 mm Bambu Lab, com carretel reutilizável compatível com AMS.'),
    ('Filamento PETG FusionX 1,75 mm 1 kg Preto', 'Único', 109.90, 'PETG', 'filamento-petg-preto.jpg', TRUE, 'Preto', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PETG 1,75 mm FusionX. Mais resistente a impacto e calor que o PLA.'),
    ('Filamento PETG FusionX 1,75 mm 1 kg Branco', 'Único', 109.90, 'PETG', 'filamento-petg-branco.jpg', TRUE, 'Branco', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PETG 1,75 mm FusionX. Mais resistente a impacto e calor que o PLA.'),
    ('Filamento PETG FusionX 1,75 mm 1 kg Azul', 'Único', 109.90, 'PETG', 'filamento-petg-azul.jpg', TRUE, 'Azul', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PETG 1,75 mm FusionX. Mais resistente a impacto e calor que o PLA.'),
    ('Filamento PLA Silk FusionX 1,75 mm 1 kg Dourado', 'Único', 129.90, 'PLA Silk', 'filamento-silk-dourado.jpg', TRUE, 'Dourado', 'FILAMENTO', 'UNISSEX', 'FILAMENTOS', FALSE, NULL, 'Carretel de 1 kg de PLA Silk 1,75 mm FusionX, com acabamento acetinado brilhante.')
) AS v(nome, tamanho, preco, tipo, imagem_frente, status, cor, categoria, genero, colecao, outlet, desconto_outlet, descricao)
WHERE NOT EXISTS (SELECT 1 FROM produto p WHERE p.nome = v.nome);

-- Fotos reais (PRs #34, #37 e #38): as ilustrações .png abaixo foram removidas e substituídas por .jpg de mesmo nome.
-- O INSERT acima só cria produto novo; quem já estava no banco (Render) continuaria apontando para o .png
-- apagado e a foto quebraria. Este UPDATE troca só onde o valor atual é exatamente um dos .png removidos:
-- rodar de novo não faz nada (já virou .jpg) e foto trocada manualmente no painel para outro arquivo fica.
-- Vale para as 4 posições da galeria e para a imagem copiada nos itens de pedidos já feitos.
UPDATE produto
   SET imagem_frente = CASE WHEN imagem_frente IN (
        'astronauta-explorador-branco.png', 'astronauta-explorador-cinza.png', 'astronauta-explorador-dourado.png',
        'bruxa-da-floresta-branco.png', 'bruxa-da-floresta-cinza.png', 'bruxa-da-floresta-dourado.png',
        'cavaleiro-runico-branco.png', 'cavaleiro-runico-cinza.png', 'cavaleiro-runico-dourado.png',
        'dragao-ancestral-branco.png', 'dragao-ancestral-cinza.png', 'dragao-ancestral-dourado.png',
        'filamento-petg-azul.png', 'filamento-petg-branco.png', 'filamento-petg-preto.png',
        'filamento-pla-azul.png', 'filamento-pla-bambu-branco.png', 'filamento-pla-bambu-preto.png',
        'filamento-pla-branco.png', 'filamento-pla-matte-branco.png', 'filamento-pla-matte-cinza.png',
        'filamento-pla-matte-preto.png', 'filamento-pla-preto.png', 'filamento-pla-vermelho.png',
        'filamento-silk-dourado.png', 'golem-de-pedra-branco.png', 'golem-de-pedra-cinza.png',
        'golem-de-pedra-dourado.png', 'impressora-bambu-a1-mini.png', 'impressora-bambu-a1.png',
        'impressora-creality-k1-seminova.png', 'impressora-creality-k1c.png', 'impressora-ender-3-v2-seminova.png',
        'impressora-ender-3-v3-se.png', 'pirata-caveira-branco.png', 'pirata-caveira-cinza.png',
        'pirata-caveira-dourado.png', 'robo-sucata-branco.png', 'robo-sucata-cinza.png',
        'robo-sucata-dourado.png', 'samurai-raposa-branco.png', 'samurai-raposa-cinza.png',
        'samurai-raposa-dourado.png'
       ) THEN REPLACE(imagem_frente, '.png', '.jpg') ELSE imagem_frente END,
       imagem_costas = CASE WHEN imagem_costas IN (
        'astronauta-explorador-branco.png', 'astronauta-explorador-cinza.png', 'astronauta-explorador-dourado.png',
        'bruxa-da-floresta-branco.png', 'bruxa-da-floresta-cinza.png', 'bruxa-da-floresta-dourado.png',
        'cavaleiro-runico-branco.png', 'cavaleiro-runico-cinza.png', 'cavaleiro-runico-dourado.png',
        'dragao-ancestral-branco.png', 'dragao-ancestral-cinza.png', 'dragao-ancestral-dourado.png',
        'filamento-petg-azul.png', 'filamento-petg-branco.png', 'filamento-petg-preto.png',
        'filamento-pla-azul.png', 'filamento-pla-bambu-branco.png', 'filamento-pla-bambu-preto.png',
        'filamento-pla-branco.png', 'filamento-pla-matte-branco.png', 'filamento-pla-matte-cinza.png',
        'filamento-pla-matte-preto.png', 'filamento-pla-preto.png', 'filamento-pla-vermelho.png',
        'filamento-silk-dourado.png', 'golem-de-pedra-branco.png', 'golem-de-pedra-cinza.png',
        'golem-de-pedra-dourado.png', 'impressora-bambu-a1-mini.png', 'impressora-bambu-a1.png',
        'impressora-creality-k1-seminova.png', 'impressora-creality-k1c.png', 'impressora-ender-3-v2-seminova.png',
        'impressora-ender-3-v3-se.png', 'pirata-caveira-branco.png', 'pirata-caveira-cinza.png',
        'pirata-caveira-dourado.png', 'robo-sucata-branco.png', 'robo-sucata-cinza.png',
        'robo-sucata-dourado.png', 'samurai-raposa-branco.png', 'samurai-raposa-cinza.png',
        'samurai-raposa-dourado.png'
       ) THEN REPLACE(imagem_costas, '.png', '.jpg') ELSE imagem_costas END,
       imagem_modelo = CASE WHEN imagem_modelo IN (
        'astronauta-explorador-branco.png', 'astronauta-explorador-cinza.png', 'astronauta-explorador-dourado.png',
        'bruxa-da-floresta-branco.png', 'bruxa-da-floresta-cinza.png', 'bruxa-da-floresta-dourado.png',
        'cavaleiro-runico-branco.png', 'cavaleiro-runico-cinza.png', 'cavaleiro-runico-dourado.png',
        'dragao-ancestral-branco.png', 'dragao-ancestral-cinza.png', 'dragao-ancestral-dourado.png',
        'filamento-petg-azul.png', 'filamento-petg-branco.png', 'filamento-petg-preto.png',
        'filamento-pla-azul.png', 'filamento-pla-bambu-branco.png', 'filamento-pla-bambu-preto.png',
        'filamento-pla-branco.png', 'filamento-pla-matte-branco.png', 'filamento-pla-matte-cinza.png',
        'filamento-pla-matte-preto.png', 'filamento-pla-preto.png', 'filamento-pla-vermelho.png',
        'filamento-silk-dourado.png', 'golem-de-pedra-branco.png', 'golem-de-pedra-cinza.png',
        'golem-de-pedra-dourado.png', 'impressora-bambu-a1-mini.png', 'impressora-bambu-a1.png',
        'impressora-creality-k1-seminova.png', 'impressora-creality-k1c.png', 'impressora-ender-3-v2-seminova.png',
        'impressora-ender-3-v3-se.png', 'pirata-caveira-branco.png', 'pirata-caveira-cinza.png',
        'pirata-caveira-dourado.png', 'robo-sucata-branco.png', 'robo-sucata-cinza.png',
        'robo-sucata-dourado.png', 'samurai-raposa-branco.png', 'samurai-raposa-cinza.png',
        'samurai-raposa-dourado.png'
       ) THEN REPLACE(imagem_modelo, '.png', '.jpg') ELSE imagem_modelo END,
       imagem_guia_tamanhos = CASE WHEN imagem_guia_tamanhos IN (
        'astronauta-explorador-branco.png', 'astronauta-explorador-cinza.png', 'astronauta-explorador-dourado.png',
        'bruxa-da-floresta-branco.png', 'bruxa-da-floresta-cinza.png', 'bruxa-da-floresta-dourado.png',
        'cavaleiro-runico-branco.png', 'cavaleiro-runico-cinza.png', 'cavaleiro-runico-dourado.png',
        'dragao-ancestral-branco.png', 'dragao-ancestral-cinza.png', 'dragao-ancestral-dourado.png',
        'filamento-petg-azul.png', 'filamento-petg-branco.png', 'filamento-petg-preto.png',
        'filamento-pla-azul.png', 'filamento-pla-bambu-branco.png', 'filamento-pla-bambu-preto.png',
        'filamento-pla-branco.png', 'filamento-pla-matte-branco.png', 'filamento-pla-matte-cinza.png',
        'filamento-pla-matte-preto.png', 'filamento-pla-preto.png', 'filamento-pla-vermelho.png',
        'filamento-silk-dourado.png', 'golem-de-pedra-branco.png', 'golem-de-pedra-cinza.png',
        'golem-de-pedra-dourado.png', 'impressora-bambu-a1-mini.png', 'impressora-bambu-a1.png',
        'impressora-creality-k1-seminova.png', 'impressora-creality-k1c.png', 'impressora-ender-3-v2-seminova.png',
        'impressora-ender-3-v3-se.png', 'pirata-caveira-branco.png', 'pirata-caveira-cinza.png',
        'pirata-caveira-dourado.png', 'robo-sucata-branco.png', 'robo-sucata-cinza.png',
        'robo-sucata-dourado.png', 'samurai-raposa-branco.png', 'samurai-raposa-cinza.png',
        'samurai-raposa-dourado.png'
       ) THEN REPLACE(imagem_guia_tamanhos, '.png', '.jpg') ELSE imagem_guia_tamanhos END
 WHERE imagem_frente IN (
        'astronauta-explorador-branco.png', 'astronauta-explorador-cinza.png', 'astronauta-explorador-dourado.png',
        'bruxa-da-floresta-branco.png', 'bruxa-da-floresta-cinza.png', 'bruxa-da-floresta-dourado.png',
        'cavaleiro-runico-branco.png', 'cavaleiro-runico-cinza.png', 'cavaleiro-runico-dourado.png',
        'dragao-ancestral-branco.png', 'dragao-ancestral-cinza.png', 'dragao-ancestral-dourado.png',
        'filamento-petg-azul.png', 'filamento-petg-branco.png', 'filamento-petg-preto.png',
        'filamento-pla-azul.png', 'filamento-pla-bambu-branco.png', 'filamento-pla-bambu-preto.png',
        'filamento-pla-branco.png', 'filamento-pla-matte-branco.png', 'filamento-pla-matte-cinza.png',
        'filamento-pla-matte-preto.png', 'filamento-pla-preto.png', 'filamento-pla-vermelho.png',
        'filamento-silk-dourado.png', 'golem-de-pedra-branco.png', 'golem-de-pedra-cinza.png',
        'golem-de-pedra-dourado.png', 'impressora-bambu-a1-mini.png', 'impressora-bambu-a1.png',
        'impressora-creality-k1-seminova.png', 'impressora-creality-k1c.png', 'impressora-ender-3-v2-seminova.png',
        'impressora-ender-3-v3-se.png', 'pirata-caveira-branco.png', 'pirata-caveira-cinza.png',
        'pirata-caveira-dourado.png', 'robo-sucata-branco.png', 'robo-sucata-cinza.png',
        'robo-sucata-dourado.png', 'samurai-raposa-branco.png', 'samurai-raposa-cinza.png',
        'samurai-raposa-dourado.png'
       )
    OR imagem_costas IN (
        'astronauta-explorador-branco.png', 'astronauta-explorador-cinza.png', 'astronauta-explorador-dourado.png',
        'bruxa-da-floresta-branco.png', 'bruxa-da-floresta-cinza.png', 'bruxa-da-floresta-dourado.png',
        'cavaleiro-runico-branco.png', 'cavaleiro-runico-cinza.png', 'cavaleiro-runico-dourado.png',
        'dragao-ancestral-branco.png', 'dragao-ancestral-cinza.png', 'dragao-ancestral-dourado.png',
        'filamento-petg-azul.png', 'filamento-petg-branco.png', 'filamento-petg-preto.png',
        'filamento-pla-azul.png', 'filamento-pla-bambu-branco.png', 'filamento-pla-bambu-preto.png',
        'filamento-pla-branco.png', 'filamento-pla-matte-branco.png', 'filamento-pla-matte-cinza.png',
        'filamento-pla-matte-preto.png', 'filamento-pla-preto.png', 'filamento-pla-vermelho.png',
        'filamento-silk-dourado.png', 'golem-de-pedra-branco.png', 'golem-de-pedra-cinza.png',
        'golem-de-pedra-dourado.png', 'impressora-bambu-a1-mini.png', 'impressora-bambu-a1.png',
        'impressora-creality-k1-seminova.png', 'impressora-creality-k1c.png', 'impressora-ender-3-v2-seminova.png',
        'impressora-ender-3-v3-se.png', 'pirata-caveira-branco.png', 'pirata-caveira-cinza.png',
        'pirata-caveira-dourado.png', 'robo-sucata-branco.png', 'robo-sucata-cinza.png',
        'robo-sucata-dourado.png', 'samurai-raposa-branco.png', 'samurai-raposa-cinza.png',
        'samurai-raposa-dourado.png'
       )
    OR imagem_modelo IN (
        'astronauta-explorador-branco.png', 'astronauta-explorador-cinza.png', 'astronauta-explorador-dourado.png',
        'bruxa-da-floresta-branco.png', 'bruxa-da-floresta-cinza.png', 'bruxa-da-floresta-dourado.png',
        'cavaleiro-runico-branco.png', 'cavaleiro-runico-cinza.png', 'cavaleiro-runico-dourado.png',
        'dragao-ancestral-branco.png', 'dragao-ancestral-cinza.png', 'dragao-ancestral-dourado.png',
        'filamento-petg-azul.png', 'filamento-petg-branco.png', 'filamento-petg-preto.png',
        'filamento-pla-azul.png', 'filamento-pla-bambu-branco.png', 'filamento-pla-bambu-preto.png',
        'filamento-pla-branco.png', 'filamento-pla-matte-branco.png', 'filamento-pla-matte-cinza.png',
        'filamento-pla-matte-preto.png', 'filamento-pla-preto.png', 'filamento-pla-vermelho.png',
        'filamento-silk-dourado.png', 'golem-de-pedra-branco.png', 'golem-de-pedra-cinza.png',
        'golem-de-pedra-dourado.png', 'impressora-bambu-a1-mini.png', 'impressora-bambu-a1.png',
        'impressora-creality-k1-seminova.png', 'impressora-creality-k1c.png', 'impressora-ender-3-v2-seminova.png',
        'impressora-ender-3-v3-se.png', 'pirata-caveira-branco.png', 'pirata-caveira-cinza.png',
        'pirata-caveira-dourado.png', 'robo-sucata-branco.png', 'robo-sucata-cinza.png',
        'robo-sucata-dourado.png', 'samurai-raposa-branco.png', 'samurai-raposa-cinza.png',
        'samurai-raposa-dourado.png'
       )
    OR imagem_guia_tamanhos IN (
        'astronauta-explorador-branco.png', 'astronauta-explorador-cinza.png', 'astronauta-explorador-dourado.png',
        'bruxa-da-floresta-branco.png', 'bruxa-da-floresta-cinza.png', 'bruxa-da-floresta-dourado.png',
        'cavaleiro-runico-branco.png', 'cavaleiro-runico-cinza.png', 'cavaleiro-runico-dourado.png',
        'dragao-ancestral-branco.png', 'dragao-ancestral-cinza.png', 'dragao-ancestral-dourado.png',
        'filamento-petg-azul.png', 'filamento-petg-branco.png', 'filamento-petg-preto.png',
        'filamento-pla-azul.png', 'filamento-pla-bambu-branco.png', 'filamento-pla-bambu-preto.png',
        'filamento-pla-branco.png', 'filamento-pla-matte-branco.png', 'filamento-pla-matte-cinza.png',
        'filamento-pla-matte-preto.png', 'filamento-pla-preto.png', 'filamento-pla-vermelho.png',
        'filamento-silk-dourado.png', 'golem-de-pedra-branco.png', 'golem-de-pedra-cinza.png',
        'golem-de-pedra-dourado.png', 'impressora-bambu-a1-mini.png', 'impressora-bambu-a1.png',
        'impressora-creality-k1-seminova.png', 'impressora-creality-k1c.png', 'impressora-ender-3-v2-seminova.png',
        'impressora-ender-3-v3-se.png', 'pirata-caveira-branco.png', 'pirata-caveira-cinza.png',
        'pirata-caveira-dourado.png', 'robo-sucata-branco.png', 'robo-sucata-cinza.png',
        'robo-sucata-dourado.png', 'samurai-raposa-branco.png', 'samurai-raposa-cinza.png',
        'samurai-raposa-dourado.png'
       );

UPDATE item_pedido
   SET imagem = REPLACE(imagem, '.png', '.jpg')
 WHERE imagem IN (
        'astronauta-explorador-branco.png', 'astronauta-explorador-cinza.png', 'astronauta-explorador-dourado.png',
        'bruxa-da-floresta-branco.png', 'bruxa-da-floresta-cinza.png', 'bruxa-da-floresta-dourado.png',
        'cavaleiro-runico-branco.png', 'cavaleiro-runico-cinza.png', 'cavaleiro-runico-dourado.png',
        'dragao-ancestral-branco.png', 'dragao-ancestral-cinza.png', 'dragao-ancestral-dourado.png',
        'filamento-petg-azul.png', 'filamento-petg-branco.png', 'filamento-petg-preto.png',
        'filamento-pla-azul.png', 'filamento-pla-bambu-branco.png', 'filamento-pla-bambu-preto.png',
        'filamento-pla-branco.png', 'filamento-pla-matte-branco.png', 'filamento-pla-matte-cinza.png',
        'filamento-pla-matte-preto.png', 'filamento-pla-preto.png', 'filamento-pla-vermelho.png',
        'filamento-silk-dourado.png', 'golem-de-pedra-branco.png', 'golem-de-pedra-cinza.png',
        'golem-de-pedra-dourado.png', 'impressora-bambu-a1-mini.png', 'impressora-bambu-a1.png',
        'impressora-creality-k1-seminova.png', 'impressora-creality-k1c.png', 'impressora-ender-3-v2-seminova.png',
        'impressora-ender-3-v3-se.png', 'pirata-caveira-branco.png', 'pirata-caveira-cinza.png',
        'pirata-caveira-dourado.png', 'robo-sucata-branco.png', 'robo-sucata-cinza.png',
        'robo-sucata-dourado.png', 'samurai-raposa-branco.png', 'samurai-raposa-cinza.png',
        'samurai-raposa-dourado.png'
       );

-- Data de cadastro para o selo "Novo" e o carrossel de Novidades (só preenche se estiver vazia).
UPDATE produto SET criado_em = CURRENT_TIMESTAMP WHERE criado_em IS NULL;

-- Contas: NÃO são criadas aqui. O primeiro administrador vem de ADMIN_INICIAL_EMAIL / ADMIN_INICIAL_SENHA
-- (AdministradorInicial.java); no perfil dev, UsuariosDevInitializer cria admin, separador e user.
-- Bancos que já existiam: desativa qualquer conta que ainda use o hash da senha de teste antiga.
UPDATE USUARIO SET ativo = FALSE
 WHERE senha = '$2a$10$oz8mJWjsca2yd5hdU5pvzO123repm3JNyZ9fxbFzMs5wVaaccsiZG';

-- =====================================================================
-- ESTOQUE POR TAMANHO: fica NO FIM das cargas de produtos. Uma linha em PRODUTO_ESTOQUE para cada tamanho
-- que o produto oferece (coluna tamanho, separada por vírgula). Quantidade calculada a partir do id e da
-- posição do tamanho (2 a 25 unidades; Outlet: 1 a 5), com no máximo um tamanho esgotado por produto
-- ('Único' nunca zera). Aplicado UMA vez por banco (marcador em SEED_CONTROLE); depois disso só insere
-- tamanhos ausentes e nunca sobrescreve quantidades (baixas de vendas e ajustes do admin ficam).
-- =====================================================================
CREATE TABLE IF NOT EXISTS seed_controle (chave VARCHAR(80) PRIMARY KEY);

DELETE FROM produto_estoque
 WHERE NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'estoque-dog-v1');

INSERT INTO produto_estoque (produto_id, tamanho, quantidade)
SELECT p.id, t.tamanho,
       CASE WHEN t.tamanho <> 'Único' AND MOD(p.id * 5 + t.ordem * 3, 7) = 0 THEN 0
            WHEN p.outlet = TRUE THEN MOD(p.id * 3 + LENGTH(t.tamanho) * 2 + ASCII(t.tamanho), 5) + 1
            ELSE MOD(p.id * 7 + t.ordem * 5, 24) + 2 END
  FROM produto p
 CROSS JOIN (SELECT 'Único' AS tamanho, 1 AS ordem
             UNION ALL SELECT 'P', 2
             UNION ALL SELECT 'M', 3
             UNION ALL SELECT 'G', 4) t
 WHERE ',' || REPLACE(p.tamanho, ' ', '') || ',' LIKE '%,' || t.tamanho || ',%'
   AND NOT EXISTS (SELECT 1 FROM produto_estoque e WHERE e.produto_id = p.id AND e.tamanho = t.tamanho);

INSERT INTO seed_controle (chave)
SELECT 'estoque-dog-v1' WHERE NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'estoque-dog-v1');

-- =====================================================================
-- IMPRESSÃO 3D (uma vez, marcador 'impressao3d-v1'): materiais de cada peça, ficha técnica e os carretéis
-- iniciais do estoque de filamento. Depois disso, o que o admin mudar no painel fica como está.
-- Dourado já é PLA Silk (o preço cadastrado inclui o Silk); as demais cores aceitam PLA e PETG.
-- =====================================================================
-- Bancos criados antes das etapas Imprimindo/Acabamento: a checagem antiga da coluna recusaria os novos valores
ALTER TABLE pedido DROP CONSTRAINT IF EXISTS pedido_status_check;
ALTER TABLE historico_pedido DROP CONSTRAINT IF EXISTS historico_pedido_status_check;
ALTER TABLE historico_pedido DROP CONSTRAINT IF EXISTS historico_pedido_status_anterior_check;

UPDATE produto SET materiais = CASE WHEN cor = 'Dourado' THEN 'SILK' ELSE 'PLA,PETG' END
 WHERE materiais IS NULL AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');

UPDATE produto SET peso_gramas = 320, tempo_impressao_min = 1080, altura_camada_mm = 0.12, preenchimento_pct = 15, dimensoes = '12 x 10 x 18 cm (escala Média)'
 WHERE nome LIKE 'Estátua %' AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');
UPDATE produto SET peso_gramas = 180, tempo_impressao_min = 600, altura_camada_mm = 0.12, preenchimento_pct = 15, dimensoes = '10 x 8 x 14 cm'
 WHERE nome LIKE 'Busto %' AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');
UPDATE produto SET peso_gramas = 15, tempo_impressao_min = 150, altura_camada_mm = 0.08, preenchimento_pct = 20, dimensoes = '3,2 x 3,2 x 5 cm'
 WHERE nome LIKE 'Miniatura %' AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');

-- Marca dos produtos de revenda (uma vez, marcador 'marcas-v1'): organiza o menu "Filamentos" por material e marca
UPDATE produto SET marca = CASE
        WHEN nome LIKE '% FusionX %' THEN 'FusionX'
        WHEN nome LIKE '% Elegoo %' THEN 'Elegoo'
        WHEN nome LIKE '% Bambu Lab %' THEN 'Bambu Lab'
        WHEN nome LIKE '% Creality %' THEN 'Creality'
        WHEN nome LIKE 'Estátua %' OR nome LIKE 'Busto %' OR nome LIKE 'Miniatura %' THEN 'Caveira 3D'
    END
 WHERE marca IS NULL AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'marcas-v1');
INSERT INTO seed_controle (chave)
SELECT 'marcas-v1' WHERE NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'marcas-v1');

INSERT INTO filamento (material, cor, marca, peso_carretel_gramas, restante_gramas, minimo_gramas, atualizado_em)
SELECT v.* FROM (VALUES
    ('PLA', 'Preto', CAST(NULL AS VARCHAR(60)), 1000, 820, 200, CURRENT_TIMESTAMP),
    ('PLA', 'Branco', NULL, 1000, 640, 200, CURRENT_TIMESTAMP),
    ('PLA', 'Cinza', NULL, 1000, 900, 200, CURRENT_TIMESTAMP),
    ('PLA', 'Vermelho', NULL, 1000, 150, 200, CURRENT_TIMESTAMP),
    ('PLA', 'Azul', NULL, 1000, 900, 200, CURRENT_TIMESTAMP),
    ('PETG', 'Preto', NULL, 1000, 1000, 200, CURRENT_TIMESTAMP),
    ('PETG', 'Branco', NULL, 1000, 1000, 200, CURRENT_TIMESTAMP),
    ('PETG', 'Vermelho', NULL, 1000, 1000, 200, CURRENT_TIMESTAMP),
    ('PETG', 'Azul', NULL, 1000, 1000, 200, CURRENT_TIMESTAMP),
    ('SILK', 'Dourado', NULL, 1000, 450, 200, CURRENT_TIMESTAMP)
) AS v(material, cor, marca, peso_carretel_gramas, restante_gramas, minimo_gramas, atualizado_em)
WHERE NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1')
  AND NOT EXISTS (SELECT 1 FROM filamento);

INSERT INTO seed_controle (chave)
SELECT 'impressao3d-v1' WHERE NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');

-- =====================================================================
-- ENDEREÇOS SALVOS (vários por cliente). Contas que já tinham endereço no perfil ganham esse endereço
-- como o primeiro da lista, já marcado como padrão. Só para quem ainda não tem nenhum endereço salvo,
-- então pode rodar várias vezes. (Ao excluir o último endereço, os campos do perfil também são limpos,
-- então ele não volta sozinho.)
-- =====================================================================
INSERT INTO endereco_usuario (usuario_id, tag, cep, endereco, numero, complemento, bairro, cidade, uf, padrao, criado_em)
SELECT u.id, NULL, u.cep, u.endereco, u.numero, u.complemento, u.bairro, u.cidade, u.uf, TRUE, CURRENT_TIMESTAMP
  FROM usuario u
 WHERE (u.cep IS NOT NULL OR u.endereco IS NOT NULL)
   AND NOT EXISTS (SELECT 1 FROM endereco_usuario e WHERE e.usuario_id = u.id);
