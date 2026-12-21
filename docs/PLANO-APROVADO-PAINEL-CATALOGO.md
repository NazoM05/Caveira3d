# Plano aprovado — Caveira3D: painel, compatibilidade e confiança no catálogo

## Objetivo

Evoluir o Caveira3D sem ampliar desnecessariamente o escopo. O foco é uma loja especializada em impressão 3D com administração simples, catálogo técnico útil e comunicação clara sobre marcas e materiais.

## Escopo autorizado

1. Simplificar o painel administrativo: menos indicadores, menos links redundantes e prioridade para tarefas que exigem ação.
2. Implementar compatibilidade de peças/acessórios com marcas e modelos específicos de impressoras.
3. Melhorar a descrição dos filamentos na página do produto, com recomendação breve de aplicação.
4. Comunicar no site que a loja trabalha com marcas reconhecidas de impressoras e filamentos, usando apenas marcas realmente presentes no catálogo/estoque.
5. Dividir desenvolvimento entre ChatGPT, Claude e Grok, com alterações de código reais dos três.

## Fora do escopo por enquanto

Não iniciar assistência técnica, ordens de serviço, calculadora avançada de impressão, planos de manutenção, comunidade maker, configurador de impressoras, programa de fidelidade novo ou qualquer outra expansão não listada acima. Não reconstruir o projeto nem alterar integrações comerciais sem necessidade.

---

## Diagnóstico inicial confirmado no repositório

- Stack documentada: Java/Spring Boot, Thymeleaf, PostgreSQL/H2 e CSS centralizado em `src/main/resources/static/css/site.css`.
- O painel administrativo tem template próprio em `src/main/resources/templates/admin/dashboard.html`.
- A navegação atual do dashboard mistura administração com links de experiência do cliente, como Minha carteira, Meus pedidos e Meu perfil.
- O dashboard apresenta indicadores e blocos de cupons, estoque baixo, estornos e pedidos recentes; manter apenas informação que ajude o administrador a decidir ou executar uma ação.
- O estoque de filamentos já tem tela própria em `templates/admin/filamentos.html`, com material, cor, marca, peso e limite mínimo.
- `Material.java` atualmente contém PLA, PETG e PLA Silk, com descrições curtas.
- `templates/detalhes.html` já apresenta seleção de material e usa `Material.getDescricao()` como texto de ajuda. A melhoria pode aproveitar esse mecanismo, sem criar outro sistema de recomendação.
- O produto já tem campo de marca e os formulários compartilham campos por `fragments/campos-produto.html`.
- A categoria/modelo de compatibilidade precisa ser projetada após conferir entidades, migrations, rotas e catálogo atual; não presumir que exista um cadastro de impressoras completo.

## Diretrizes para o painel administrativo

### Princípios
- Priorizar clareza, hierarquia e ações frequentes.
- Evitar gráficos decorativos, números sem decisão associada, métricas duplicadas e textos longos.
- Não remover funcionalidades administrativas existentes: simplificar a navegação e a página inicial, preservando acesso às operações necessárias.
- Não misturar links da conta de consumidor com a navegação de administração.
- Responsivo e utilizável em desktop e celular, com contraste adequado e acessibilidade por teclado.

### Navegação sugerida
- Visão geral
- Pedidos
- Produtos
- Estoque de filamentos
- Clientes
- Comercial (somente funções administrativas relevantes)
- Configurações
- Auditoria (se necessária para o papel administrativo)
- Visualizar loja
- Sair

Links como Minha carteira, Meus pedidos e Meu perfil não devem ocupar a navegação administrativa principal. Antes de retirar qualquer atalho, confirmar se ele é necessário para uma tarefa administrativa; não apagar rotas ou funcionalidades.

### Conteúdo da visão geral
Mostrar no máximo:
- Pedidos que exigem ação, com link direto para tratá-los.
- Faturamento confirmado em período claramente identificado, se o dado já existir.
- Alertas de estoque realmente acionáveis (filamentos/produtos), somente quando houver.
- Pedidos recentes com status e ação contextual.

Blocos de cupons, estornos ou outros controles devem aparecer apenas quando houver pendência relevante e devem levar diretamente à resolução. Não mostrar totais históricos ou cartões redundantes apenas para preencher espaço. Não inventar novos indicadores nem alterar cálculos financeiros nesta etapa.

---

## Compatibilidade de peças e impressoras

### Experiência esperada
Na página de detalhes de uma peça/acessório, exibir uma seção objetiva:
- **Compatível com:** fabricante e modelo(s) cadastrados.
- **Observações:** variação, versão, medida ou ressalva necessária.
- Quando a compatibilidade não estiver confirmada, mostrar “Compatibilidade não confirmada — consulte a loja”, nunca afirmar compatibilidade por semelhança.

No catálogo, permitir filtrar/buscar por fabricante e modelo quando a implementação e os dados existentes suportarem isso.

### Administração
Permitir que o administrador associe um produto a um ou mais modelos de impressora, de forma simples. Reutilizar marca/fabricante e categoria existentes sempre que adequado. Evitar texto livre como única fonte de compatibilidade, pois isso impede filtros e validações.

### Regras técnicas
- Inspecionar entidades, banco e migrations antes de propor o esquema.
- Preferir relação normalizada/reutilizável entre produto e modelo compatível, com restrições para evitar duplicatas.
- Preservar produtos existentes sem compatibilidade cadastrada.
- Criar migration compatível com o padrão atual do projeto.
- Não presumir compatibilidade entre gerações ou variantes de um mesmo modelo.
- Testar cadastro, edição, remoção, consulta, filtro e acesso não autorizado.
- Não adicionar catálogo genérico de impressoras nem configurador de compra.

---

## Descrições e recomendações de filamentos

Aproveitar o enum `Material` e a descrição já apresentada na página de detalhes. A descrição deve responder em uma frase: “Recomendado para que tipo de impressão?”.

Textos iniciais sugeridos (validar contra a formulação específica de cada fabricante antes de publicar):
- PLA: “Recomendado para peças decorativas, protótipos visuais, miniaturas e projetos de uso interno. Fácil de imprimir; não é indicado para calor elevado.”
- PETG: “Recomendado para peças funcionais, suportes, organizadores e componentes que precisam de maior resistência a impacto e umidade que o PLA.”
- PLA Silk: “Recomendado para peças decorativas e modelos de apresentação que valorizam brilho e acabamento acetinado; não é a primeira escolha para peças submetidas a esforço ou calor.”

Regras:
- Não prometer resistência, uso alimentar, segurança, tolerância térmica ou compatibilidade sem ficha técnica do fabricante.
- Recomendações devem ser breves, legíveis e próximas da seleção do material.
- Atualizar o texto de ajuda quando o cliente trocar o material selecionado, se o mecanismo atual permitir, sem duplicar descrições em JavaScript.
- Não recomendar material que não esteja disponível no produto selecionado.

---

## Comunicação de marcas

Objetivo de posicionamento: transmitir curadoria e confiança, não fazer alegações publicitárias impossíveis de comprovar.

Mensagem-base sugerida:
**“Trabalhamos com marcas reconhecidas de impressoras 3D e filamentos, selecionadas pela qualidade, confiabilidade e desempenho.”**

Regras:
- Exibir marcas reais que estejam cadastradas em produtos ativos ou efetivamente comercializados.
- Preferir logos oficiais autorizados ou nomes tipográficos; não copiar logotipos de terceiros sem verificar direitos de uso.
- Não dizer “revendedor autorizado”, “oficial” ou “garantia do fabricante” sem comprovação.
- Não afirmar “as melhores marcas” como ranking objetivo; pode-se usar a formulação comercial “marcas de referência” ou “marcas reconhecidas”.
- Evitar marcas fixas hardcoded: a apresentação deve acompanhar o catálogo, quando tecnicamente possível.
- Não exibir uma marca como parceira se a loja apenas vendeu um item isolado ou não mantém relação comercial que justifique essa impressão.

---

## Divisão de trabalho entre agentes

Os arquivos devem ter responsáveis exclusivos durante cada etapa para evitar conflitos de merge. Cada agente trabalha em branch própria e entrega PR; ninguém escreve diretamente em `main`.

### Claude — backend e persistência da compatibilidade
Responsável por:
- Auditar entidades, migrations, repositórios, serviços, controllers e validações relevantes.
- Projetar e implementar persistência normalizada para fabricante/modelo compatível e relação com produtos.
- Implementar operações administrativas para associar/remover modelos compatíveis.
- Expor dados de compatibilidade de forma segura às páginas públicas e filtros.
- Criar migrations e testes unitários/integração, incluindo dados legados sem compatibilidade.
- Não alterar dashboard, CSS global, textos de filamento ou páginas públicas de apresentação de marcas.

Entrega:
- PR isolado com migration, backend, testes e documentação do contrato de dados.
- Relatório de decisões, arquivos alterados, comandos executados e resultados dos testes.

### Grok — código frontend do painel administrativo
Responsável por:
- Implementar a simplificação visual e funcional de `templates/admin/dashboard.html`.
- Ajustar a navegação administrativa para remover links de consumidor redundantes, sem apagar rotas.
- Reorganizar a visão geral em torno de pedidos pendentes, alertas de estoque e pedidos recentes, reaproveitando somente atributos/modelos já fornecidos pelo controller.
- Fazer alterações necessárias em CSS dentro da seção de estilos administrativos de `site.css`, respeitando as convenções do projeto.
- Garantir responsividade, acessibilidade, contraste, estados vazios e ausência de dados.
- Não alterar controllers, entidades, migrations ou cálculos do backend.
- Não inventar nomes de atributos Thymeleaf: confirmar cada variável no controller e manter compatibilidade com o modelo existente.

Entrega:
- PR isolado com template/CSS e testes de renderização ou evidências de validação.
- Antes de remover um bloco, explicar se a informação continua acessível em sua página administrativa própria.

### ChatGPT — experiência do catálogo, recomendações e integração
Responsável por:
- Atualizar as descrições de PLA, PETG e PLA Silk em `Material.java` com recomendações curtas e cautelas adequadas.
- Ajustar `templates/detalhes.html` para apresentar a recomendação do material selecionado com clareza e atualizar a ajuda ao trocar o material, preservando preço/carrinho.
- Implementar a apresentação de marcas reconhecidas no site usando apenas dados reais do catálogo, após confirmar a fonte de dados existente.
- Integrar a visualização pública de compatibilidade ao contrato entregue pelo Claude, sem duplicar regras no frontend.
- Revisar os PRs de Claude e Grok, verificar conflitos, executar/solicitar testes e checar regressões em produto, carrinho, preço e responsividade.
- Não alterar o escopo aprovado nem fazer merge de alterações com testes falhos.

Entrega:
- PR(s) isolado(s), testes e revisão de integração documentada.

---

## Ordem de execução e integração

1. Claude audita e publica primeiro o contrato de dados da compatibilidade; implementação backend em PR isolado.
2. Grok trabalha em paralelo no dashboard, sem tocar nos arquivos de backend.
3. ChatGPT trabalha nos textos de materiais e apresentação de marcas, sem alterar o dashboard enquanto Grok estiver trabalhando nele.
4. Após o contrato de Claude, ChatGPT integra a visualização pública da compatibilidade.
5. Revisar os três PRs em conjunto, resolver conflitos e executar a suíte completa.
6. Fazer merge na branch principal somente quando todos os checks estiverem positivos. Se houver falha, corrigir e repetir os testes.

## Critérios de aceite

- Painel inicial simples, com foco em tarefas e sem atalhos de consumidor redundantes.
- Nenhuma rota ou permissão administrativa necessária foi removida.
- Painel utilizável em telas pequenas, teclado e leitores de tela.
- Compatibilidade pode ser cadastrada, editada, removida e consultada; ausência de dados não quebra páginas.
- Filtros não exibem produtos incompatíveis e não fazem suposições por fabricante apenas.
- A página de filamento apresenta recomendação correspondente ao material escolhido.
- Trocar material não deixa a descrição desatualizada e não altera incorretamente o preço/carrinho.
- Comunicação de marcas usa apenas marcas reais e não sugere parceria/autorização inexistente.
- Testes existentes e novos passam; sem regressões em checkout, catálogo, estoque e administração.
- Cada agente entrega PR e relatório; nenhum agente faz merge direto em `main`.

## Instrução comum para os três agentes

Antes de alterar código, leia `AGENTS.md`, este plano e os arquivos relacionados. Não reescreva módulos existentes sem justificativa. Faça mudanças pequenas, preserve contratos atuais, adicione testes e documente qualquer suposição. Se o repositório divergir deste plano, interrompa a implementação da parte afetada e reporte a divergência antes de adaptar o escopo.
