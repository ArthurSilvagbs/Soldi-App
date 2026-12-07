# Histórias de Usuário — MVP v1

Guia de teste funcional do backend, feature a feature, a partir da F04 (F01–F03 já têm cobertura própria). Cada história segue o formato `Como <papel>, quero <ação>, para <benefício>`, com os critérios de aceite em cenários Dado/Quando/Então — cobrindo as regras do [MVP v1](MVP%20v1.md), não só listando-as.

## Convenções usadas em todas as histórias

- Papel único: **usuário autenticado** (toda rota exige `Authorization: Bearer <token>`, obtido em `POST /auth/login`).
- Formato de erro (`ErrorResponse`): `{ "status": <int>, "error": "<NOME>", "message": "<texto>", "path": "<rota>", "timestamp": "<data-hora>" }`.
- Isolamento por padrão: a API nunca distingue "não existe" de "existe mas é de outro usuário" — responde o mesmo 404 nos dois casos, de propósito, para não revelar dados de outra conta.

---

## F04 — Gastos

Rotas: `POST /gasto`, `GET /gasto/{id}`, `GET /gasto`, `GET /gasto?valor=`, `GET /gasto?categoria=`, `PUT /gasto/{id}`, `DELETE /gasto/{id}`.
> O service já existe; o controller ainda não foi publicado. As rotas acima são a convenção já usada em `/categoria` — confirme o path exato quando o controller for criado.

### HU-04.01 — Registrar um gasto

**Como** usuário autenticado, **quero** registrar um gasto com categoria, descrição, valor e data, **para** manter meus gastos do mês organizados.

**Critérios de aceite:**

- **Dados válidos**
  Dado que tenho a categoria "Alimentação" cadastrada
  Quando envio `POST /gasto` com `{"idCategoria": "<id da categoria>", "descricao": "Mercado", "valor": 150.50, "data": "2026-11-05"}`
  Então recebo `201 Created`
  E o corpo traz um `idGasto` novo, `idUser` igual ao meu usuário e os demais campos exatamente como enviados.

- **Valor zero ou negativo**
  Quando envio `"valor": 0` (ou um valor negativo)
  Então recebo `400 Bad Request` com `message` contendo `"valor: O valor deve ser maior que zero."`

- **Valor com mais de duas casas decimais**
  Quando envio `"valor": 150.555`
  Então recebo `400 Bad Request` com `message` contendo `"valor: O valor deve ter no máximo 17 dígitos inteiros e 2 casas decimais."`

- **Categoria não informada**
  Quando omito `idCategoria`
  Então recebo `400 Bad Request` com `message` contendo `"idCategoria: A categoria é obrigatória."`

- **Categoria inexistente ou de outro usuário**
  Dado um `idCategoria` que não existe, ou que existe mas pertence a outra conta
  Quando cadastro o gasto
  Então recebo `404 Not Found` com `message: "Categoria não encontrada."` — a mesma resposta nos dois casos.

- **Descrição ausente**
  Quando omito `descricao` (ou envio string vazia ou só espaços)
  Então recebo `400 Bad Request` com `message` contendo `"descricao: A descrição é obrigatória."`

- **Descrição maior que 255 caracteres**
  Então recebo `400 Bad Request` com `message` contendo `"descricao: A descrição deve ter no máximo 255 caracteres."`

- **Data ausente**
  Então recebo `400 Bad Request` com `message` contendo `"data: A data é obrigatória."`

### HU-04.02 — Consultar um gasto específico

**Como** usuário autenticado, **quero** buscar um gasto pelo ID, **para** revisar seus detalhes.

**Critérios de aceite:**

- **Gasto existe e é meu**
  Quando envio `GET /gasto/{id}` com o ID de um gasto que cadastrei
  Então recebo `200 OK` com o gasto completo (`idGasto`, `idUser`, `idCategoria`, `descricao`, `valor`, `data`, `createdAt`).

- **Gasto não existe, ou é de outro usuário**
  Quando envio o ID de um gasto inexistente, ou o ID de um gasto cadastrado por outra conta
  Então recebo `404 Not Found` — resposta idêntica nos dois casos, então não há como descobrir se o ID pertence a alguém.

### HU-04.03 — Listar meus gastos

**Como** usuário autenticado, **quero** listar meus gastos, **para** ter uma visão geral do período.

**Critérios de aceite:**

- **Listagem simples**
  Quando envio `GET /gasto`
  Então recebo uma página de até 20 itens, ordenada por `data` decrescente, contendo só gastos meus.

- **Filtro por valor**
  Quando envio `GET /gasto?valor=150.50`
  Então recebo só os gastos meus com esse valor exato.

- **Filtro por categoria**
  Quando envio `GET /gasto?categoria={idCategoria}` com uma categoria minha
  Então recebo só os gastos meus dessa categoria.
  Quando a categoria informada é de outro usuário
  Então recebo `404 Not Found` com `message: "Categoria não encontrada"`, em vez de uma lista vazia.

- **Isolamento entre contas**
  Dado que outro usuário tem gastos cadastrados
  Quando eu listo meus gastos, com ou sem filtro
  Então nenhum gasto da outra conta aparece no resultado.

> **Divergência a registrar:** a regra 7 do MVP diz que "a listagem filtra por mês", mas hoje só existem os filtros por valor e por categoria — não há filtro por mês implementado. Vale testar como está e reportar o gap, não assumir que existe.

### HU-04.04 — Editar um gasto

**Como** usuário autenticado, **quero** corrigir descrição, valor, data ou categoria de um gasto, **para** manter meu histórico certo depois de um erro de digitação.

**Critérios de aceite:**

- **Edição válida**
  Dado um gasto meu existente
  Quando envio `PUT /gasto/{id}` com novos valores válidos para todos os campos
  Então recebo `200 OK` com o gasto atualizado refletindo os novos valores.

- **Valor zero ou negativo na edição**
  Então recebo `400 Bad Request`, com a mesma validação do cadastro (HU-04.01).

- **Gasto de outro usuário, ou inexistente**
  Então recebo `404 Not Found` com `message: "Gasto não encontrado."`

- **Troca de categoria para uma categoria minha**
  Então o gasto passa a referenciar a nova categoria.

- **Troca de categoria para uma categoria de outro usuário**
  Dado um `idCategoria` de outra conta
  Quando edito o gasto informando esse ID
  Então a API deveria rejeitar com `404`/categoria não encontrada — **ponto de atenção**: é o cenário mais frágil da edição, confirme o comportamento real no teste em vez de assumir que está correto.

### HU-04.05 — Excluir um gasto

**Como** usuário autenticado, **quero** excluir um gasto cadastrado por engano, **para** manter meu histórico limpo.

**Critérios de aceite:**

- **Exclusão válida**
  Quando envio `DELETE /gasto/{id}` de um gasto meu
  Então recebo `204 No Content`, e o gasto some de qualquer listagem ou busca por ID seguinte.

- **Gasto de outro usuário, ou inexistente**
  Então recebo `404 Not Found`.

---

## F05 — Renda

> Service e controller ainda não existem. As histórias abaixo descrevem o comportamento esperado pelas regras do MVP (descrição, valor, mês de referência; valor sempre maior que zero; mês pode ter mais de uma renda), para servir de roteiro quando a feature for implementada — campos e rotas propostos seguem a convenção de `/gasto`.

### HU-05.01 — Registrar a renda do mês

**Como** usuário autenticado, **quero** registrar a renda líquida que recebi em um mês, **para** que o resumo do mês leve esse valor em conta.

**Critérios de aceite:**

- **Dados válidos**
  Quando envio `POST /renda` com `{"descricao": "Salário", "valor": 3500.00, "mesReferencia": "2026-11-01"}`
  Então recebo `201 Created` com a renda criada, vinculada ao meu usuário.

- **Mês de referência normalizado para o dia 1**
  Quando informo `"mesReferencia": "2026-11-17"`
  Então a renda é salva com `mesReferencia = "2026-11-01"` (regra: mês de referência sempre cai no dia 1).

- **Valor zero ou negativo**
  Então recebo `400 Bad Request` (mesma regra do F04: valor de renda é sempre maior que zero).

- **Mais de uma renda no mesmo mês**
  Dado que já registrei o salário de novembro
  Quando registro uma segunda renda em novembro (ex.: um extra)
  Então ambas são aceitas e persistidas — nenhuma renda substitui a outra no mesmo mês.

### HU-05.02 — Listar as rendas de um mês

**Como** usuário autenticado, **quero** listar as rendas que registrei em um mês, **para** revisar o que recebi.

**Critérios de aceite:**

- **Listagem por mês**
  Quando envio `GET /renda?mes=2026-11`
  Então recebo só as rendas minhas com `mesReferencia` dentro de novembro de 2026.

- **Isolamento entre contas**
  Então rendas registradas por outro usuário nunca aparecem no resultado.

### HU-05.03 — Editar uma renda

**Como** usuário autenticado, **quero** corrigir a descrição, o valor ou o mês de uma renda já registrada, **para** corrigir um lançamento errado.

**Critérios de aceite:**

- **Edição válida** → `200 OK` com os novos valores.
- **Valor zero ou negativo** → `400 Bad Request`.
- **Renda de outro usuário, ou inexistente** → `404 Not Found`.

### HU-05.04 — Excluir uma renda

**Como** usuário autenticado, **quero** excluir uma renda registrada por engano, **para** manter meu histórico correto.

**Critérios de aceite:**

- **Exclusão válida** → `204 No Content`; a renda some da listagem e passa a ser ignorada no resumo do mês.
- **Renda de outro usuário, ou inexistente** → `404 Not Found`.

---

## F06 — Resumo do mês

> Depende de F04 e F05 estarem implementadas. Histórias abaixo descrevem o comportamento esperado pela regra 6 do MVP: `sobra = renda líquida do mês − total de gastos do mês`, podendo ser negativa.

### HU-06.01 — Consultar o resumo de um mês

**Como** usuário autenticado, **quero** ver o resumo financeiro de um mês escolhido, **para** saber quanto sobrou e onde gastei mais.

**Critérios de aceite:**

- **Mês com renda e gastos**
  Dado que registrei R$ 3.500,00 de renda e R$ 2.100,00 em gastos em novembro de 2026, sendo R$ 800,00 em "Alimentação" e R$ 1.300,00 em "Transporte"
  Quando envio `GET /resumo?mes=2026-11`
  Então recebo `200 OK` com `rendaLiquida: 3500.00`, `totalGastos: 2100.00`, `sobra: 1400.00`, e `totalPorCategoria` trazendo `"Alimentação": 800.00` e `"Transporte": 1300.00`.

- **Gastos maiores que a renda**
  Dado que os gastos do mês somam mais que a renda do mês
  Então `sobra` vem negativa — a API não rejeita nem arredonda esse resultado.

- **Mês sem nenhum lançamento**
  Dado um mês sem nenhuma renda ou gasto registrado
  Então recebo `200 OK` com `rendaLiquida: 0`, `totalGastos: 0`, `sobra: 0` e `totalPorCategoria` vazio — não é um erro `404`.

- **Isolamento entre contas**
  Então o resumo de um usuário nunca inclui rendas ou gastos de outra conta, mesmo no mesmo mês de referência.
