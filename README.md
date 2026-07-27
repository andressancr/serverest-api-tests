# Carrefour API Tests

Projeto de automação de testes de API com **RestAssured + JUnit 5**, cobrindo os fluxos de cadastro, autenticação, listagem, consulta, atualização e exclusão de usuários da API [ServeRest](https://serverest.dev/#/), incluindo os cenários de erro e a validação de contrato das respostas.

**API testada:** [ServeRest](https://serverest.dev/) — API REST de estudo, mantida pela comunidade brasileira de qualidade, criada especificamente para prática de automação de testes de API.

Este projeto foi desenvolvido como parte do **Desafio de Automação de Testes de API do Banco Carrefour**.

## Cenários de Teste

Os testes estão organizados por endpoint, cada um em seu próprio arquivo dentro de `src/test/java/com/carrefour/api/tests/`.

### Autenticação — `LoginTest.java`
Valida o fluxo de autenticação via token JWT no endpoint `POST /login`.

| Cenário | Ação | Resultado Esperado |
|---------|------|--------------------|
| CT01 - Login com credenciais válidas | Autentica com e-mail e senha de um usuário cadastrado | `200` + token `Bearer` (valida schema) |
| CT02 - Login com senha incorreta | Autentica com senha inválida | `401` "Email e/ou senha inválidos" |
| CT03 - Login com e-mail não cadastrado | Autentica com e-mail inexistente | `401` "Email e/ou senha inválidos" |
| CT04 - Login sem campos obrigatórios | Envia corpo vazio | `400` com mensagens por campo |

### Cadastro — `UsuarioPostTest.java`
Valida a criação de usuários no endpoint `POST /usuarios`.

| Cenário | Ação | Resultado Esperado |
|---------|------|--------------------|
| CT05 - Cadastrar administrador | Envia corpo válido com `administrador: "true"` | `201` + `_id` de 16 chars (valida schema) |
| CT06 - Cadastrar usuário comum | Envia corpo válido com `administrador: "false"` | `201` "Cadastro realizado com sucesso" |
| CT07 - E-mail duplicado | Cadastra dois usuários com o mesmo e-mail | `400` "Este email já está sendo usado" |
| CT08 - Campos obrigatórios ausentes | Envia corpo vazio | `400` com mensagem para cada campo |
| CT09 - E-mail em formato inválido | Envia e-mail sem formato válido | `400` "email deve ser um email válido" |
| CT10 - Campo administrador inválido | Envia `administrador` fora de `true`/`false` | `400` "administrador deve ser 'true' ou 'false'" |

### Listagem — `UsuarioGetTest.java`
Valida a listagem e os filtros do endpoint `GET /usuarios`.

| Cenário | Ação | Resultado Esperado |
|---------|------|--------------------|
| CT11 - Listar todos os usuários | Consulta a lista completa | `200` com `quantidade` e array (valida schema) |
| CT12 - Filtrar por e-mail | Filtra por um e-mail existente | Retorna exatamente 1 usuário |
| CT13 - Filtrar por e-mail inexistente | Filtra por um e-mail que não existe | `quantidade = 0` |

### Consulta por id — `UsuarioGetByIdTest.java`
Valida a busca individual no endpoint `GET /usuarios/{id}`.

| Cenário | Ação | Resultado Esperado |
|---------|------|--------------------|
| CT14 - Buscar usuário existente | Consulta um id válido | `200` com os dados corretos |
| CT15 - Buscar id inexistente | Consulta um id que não existe | `400` "Usuário não encontrado" |

### Atualização — `UsuarioPutTest.java`
Valida a atualização no endpoint `PUT /usuarios/{id}`, incluindo o comportamento de *upsert* do ServeRest.

| Cenário | Ação | Resultado Esperado |
|---------|------|--------------------|
| CT16 - Atualizar usuário existente | Altera os dados de um usuário | `200` "Registro alterado com sucesso" (e persiste) |
| CT17 - PUT com id inexistente | Envia um PUT para um id que não existe | `201` — o usuário é criado (upsert) |
| CT18 - Atualizar com e-mail duplicado | Altera para um e-mail já usado por outro | `400` "Este email já está sendo usado" |

### Exclusão — `UsuarioDeleteTest.java`
Valida a exclusão no endpoint `DELETE /usuarios/{id}`.

| Cenário | Ação | Resultado Esperado |
|---------|------|--------------------|
| CT19 - Excluir usuário existente | Exclui um usuário e consulta novamente | `200` "Registro excluído com sucesso" + `400` na consulta |
| CT20 - Excluir id inexistente | Exclui um id que não existe | `200` "Nenhum registro excluído" |

### Fluxo E2E — `UsuarioCrudE2ETest.java`
Encadeia o ciclo de vida completo de um usuário na ordem real de uso.

| Cenário | Ação | Resultado Esperado |
|---------|------|--------------------|
| CT21 - Cadastra | POST do usuário | `201` + `_id` |
| CT22 - Autentica | Login com o usuário recém-criado | `200` + token `Bearer` |
| CT23 - Consulta | GET por id | `200` com os dados |
| CT24 - Atualiza | PUT alterando o nome | `200` e a alteração persiste |
| CT25 - Exclui | DELETE e confirmação | `200` + `400` na consulta seguinte |

### Cadastro Data-Driven — `UsuarioDataDrivenTest.java`
Utiliza um arquivo de dados externo (JSON) para executar o mesmo fluxo de cadastro com diferentes perfis, sem repetir a lógica do teste.

| Cenário | Origem dos Dados | Resultado Esperado |
|---------|------------------|--------------------|
| CT-DD - Cadastro de administrador | `test/resources/data/usuarios.data.json` | `201` "Cadastro realizado com sucesso" |
| CT-DD - Cadastro de usuário comum | `test/resources/data/usuarios.data.json` | `201` "Cadastro realizado com sucesso" |
| CT-DD - Cadastro com nome composto | `test/resources/data/usuarios.data.json` | `201` "Cadastro realizado com sucesso" |

## Resultados dos Testes

| Suíte | Arquivo | Casos de Teste |
|-------|---------|----------------|
| Autenticação | `LoginTest.java` | 4 |
| Cadastro | `UsuarioPostTest.java` | 6 |
| Listagem | `UsuarioGetTest.java` | 3 |
| Consulta por id | `UsuarioGetByIdTest.java` | 2 |
| Atualização | `UsuarioPutTest.java` | 3 |
| Exclusão | `UsuarioDeleteTest.java` | 2 |
| Fluxo E2E | `UsuarioCrudE2ETest.java` | 5 |
| Cadastro Data-Driven | `UsuarioDataDrivenTest.java` | 3 |
| **Total** | **—** | **28** |

O resultado consolidado (passou/falhou) de cada execução fica no **relatório Allure**, publicado como artefato da pipeline e gerável localmente com `mvn allure:serve`.

## Padrão de Camada de Serviço (Clients)

Para evitar repetição de código e facilitar a manutenção, as chamadas HTTP de cada recurso ficam isoladas em classes chamadas **Clients**, dentro de `client/`. Os arquivos de teste (specs) não montam requisições diretamente: eles apenas chamam os métodos dos Clients.

| Client | Responsabilidade |
|--------|------------------|
| `LoginClient.java` | Chamadas ao endpoint `POST /login` e extração do token de autenticação |
| `UsuarioClient.java` | Chamadas aos 5 endpoints CRUD de `/usuarios` (listar, cadastrar, buscar, atualizar, excluir) |

**Vantagem:** se a API mudar uma rota ou o formato de uma requisição, a correção é feita em um único lugar — o Client — e todos os testes que o utilizam continuam funcionando, sem precisar alterar os arquivos de teste. Os testes ficam mais legíveis, descrevendo *o que* está sendo validado e não *como* a requisição é montada.

## Testes Orientados a Dados (Data-Driven)

O arquivo `UsuarioDataDrivenTest.java` demonstra a técnica de *data-driven testing*, na qual os dados de teste ficam separados da lógica do teste.

Em vez de escrever um teste para cada perfil de usuário, os dados ficam em um arquivo JSON (`src/test/resources/data/usuarios.data.json`) e o teste percorre esse arquivo com o `@ParameterizedTest` do JUnit 5, gerando um caso de teste para cada item da lista. Para adicionar um novo cenário de cadastro, basta acrescentar um objeto ao JSON — nenhum código precisa ser alterado.

Exemplo do arquivo de dados:

```json
[
  {
    "cenario": "usuário administrador",
    "nome": "Ana Administradora",
    "administrador": "true"
  }
]
```

O e-mail é gerado dinamicamente em tempo de execução (não fica no arquivo) para garantir unicidade no ambiente online compartilhado do ServeRest.

## Geração de Evidências

### Log automático de requisição e resposta
O projeto está configurado para registrar automaticamente a requisição e a resposta completas sempre que uma validação falha, por meio do `enableLoggingOfRequestAndResponseIfValidationFails()` no setup base. Isso facilita a análise da falha diretamente no console e no CI.

### Allure Report
Cada request/response é anexado ao relatório por meio do filtro `AllureRestAssured`, e os passos de cada teste são descritos com a anotação `@Step`. O relatório traz o resumo dos testes executados, o detalhe de cada chamada HTTP, a severidade e o agrupamento por *Epic / Feature / Story*.

Para gerar e abrir o relatório após uma execução:

```bash
mvn allure:report   # gera o HTML em target/site/allure-maven-plugin
mvn allure:serve    # sobe o relatório em um servidor local e abre no navegador
```

As pastas `allure-results/` e `target/` são geradas automaticamente e não são versionadas (estão no `.gitignore`).

## Execução em Diferentes Ambientes

O projeto foi estruturado para rodar tanto contra o ambiente online quanto contra uma instância local do ServeRest. A base URI é resolvida no `BaseTest`, sem precisar alterar código.

| Forma | Comando | Finalidade |
|-------|---------|------------|
| Padrão (online) | `mvn test` | Executa contra `https://serverest.dev` |
| Via propriedade | `mvn test -DbaseUri=http://localhost:3000` | Executa contra um ServeRest local |
| Via variável de ambiente | `BASE_URI=http://localhost:3000 mvn test` | Mesma finalidade, útil em pipelines |

**Observação sobre o ambiente online:** o ServeRest online tem seus dados reiniciados diariamente e é compartilhado entre vários usuários. Por isso, cada teste cria a própria massa de dados com e-mails únicos, sem depender de registros pré-existentes.

## Executar Localmente

### Pré-requisitos
- **JDK 17** ou superior (`java -version`)
- **Maven 3.8+** (`mvn -version`) — ou o Maven embutido do VS Code / IntelliJ
- Conexão com a internet (para baixar as dependências e acessar o ServeRest online)

### 1. Clonar o repositório
```bash
git clone https://github.com/SEU_USUARIO/serverest-api-tests.git
cd serverest-api-tests
```

### 2. Rodar os testes
```bash
mvn test
```

### 3. Gerar e abrir o relatório Allure
```bash
mvn allure:serve
```

## Scripts / Comandos Disponíveis

Os comandos abaixo usam o Maven.

| Comando | Descrição |
|---------|-----------|
| `mvn test` | Executa toda a suíte de testes contra o ServeRest online |
| `mvn test -Dtest=UsuarioPostTest` | Executa apenas uma classe de teste |
| `mvn test -Dtest=UsuarioPostTest#deveCadastrarUsuarioAdministrador` | Executa apenas um método |
| `mvn test -DbaseUri=http://localhost:3000` | Executa contra um ServeRest local |
| `mvn allure:report` | Gera o relatório Allure em HTML |
| `mvn allure:serve` | Gera e abre o relatório Allure no navegador |

## Integração Contínua (CI/CD)

O projeto possui um pipeline configurado no arquivo `.github/workflows/ci.yml`, executado automaticamente a cada `push` e `pull_request` quando hospedado no GitHub.

O pipeline executa os seguintes passos:

| Passo | O que faz |
|-------|-----------|
| setup | Configura o JDK 17 com cache das dependências Maven |
| test | Executa os testes com `mvn test` |
| report | Gera o relatório Allure em HTML |
| artifacts | Publica `allure-report`, `allure-results` e `surefire-reports` como artefatos |

Os artefatos ficam disponíveis para download na aba **Actions > (execução) > Artifacts**. O job é marcado como falho caso algum teste falhe, mas o relatório é sempre gerado antes disso.

**Observação sobre a plataforma:** foi escolhido o GitHub Actions por ser o padrão de entrega do desafio (código no GitHub). A mesma lógica pode ser portada para GitLab CI ou Jenkins alterando apenas o arquivo de pipeline.

## Decisões Técnicas

Esta seção reúne as principais escolhas feitas ao longo do desenvolvimento e o raciocínio por trás delas.

### Ferramenta: RestAssured + JUnit 5
O desafio citava o RestAssured como exemplo, e essa foi a opção adotada. É o padrão de mercado para testes de API em Java, com sintaxe fluente Given/When/Then, e integra bem com JUnit 5, Allure e validação de schema. O JUnit 5 foi escolhido pelo suporte nativo a testes parametrizados (`@ParameterizedTest`), usados no data-driven.

### Organização em Clients (camada de serviço)
Todas as chamadas HTTP foram isoladas em Clients, em vez de escritas diretamente nos testes. Essa separação faz com que qualquer mudança de rota ou de corpo de requisição seja corrigida em um único lugar, sem impacto nos testes que dependem dela. Também torna os testes mais legíveis, já que descrevem o cenário e a asserção, não o detalhe da requisição.

### Massa de dados dinâmica (Datafaker)
Os usuários são gerados com dados aleatórios e e-mails únicos por execução. Isso evita colisões de "e-mail já em uso", já que o ambiente online do ServeRest é compartilhado e reiniciado diariamente, e mantém cada teste independente dos demais.

### Validação de contrato (JSON Schema)
Além de validar valores específicos, os testes validam a estrutura das respostas contra schemas JSON (`src/test/resources/schemas/`), garantindo que o contrato da API não quebre silenciosamente.

### Cobertura de autenticação
Os endpoints de usuário do ServeRest são públicos, mas o desafio pede autenticação via JWT. Por isso, o fluxo de `POST /login` foi coberto de forma dedicada (caminho feliz e cenários de erro) e também dentro do fluxo E2E, demonstrando a geração e o formato do token `Bearer`.

## Desafios e Limitações

### Ambiente online compartilhado e efêmero
O ServeRest online é compartilhado e tem os dados reiniciados diariamente. Para não deixar os testes dependentes de massa pré-existente, cada suíte cria seus próprios dados em `@BeforeAll` ou no próprio teste, com e-mails únicos. Isso torna a suíte reexecutável quantas vezes for necessário, sem efeitos colaterais entre execuções.

### Limite de requisições (rate limit)
A API possui limite de 100 requisições por minuto. A suíte foi mantida enxuta e com testes independentes justamente para operar com folga dentro desse limite em uma execução completa. Caso o limite seja atingido em execuções repetidas em sequência, basta aguardar a janela de 1 minuto.

### Comportamento de upsert no PUT
O endpoint `PUT /usuarios/{id}` do ServeRest cria o usuário quando o id não existe, em vez de retornar `404`. Esse comportamento não convencional foi tratado como um cenário de teste explícito (CT17), para documentar e validar a regra real da API.

## Estrutura do Projeto

```
serverest-api-tests/
├── .github/workflows/ci.yml            Pipeline de CI/CD (GitHub Actions)
├── pom.xml                             Dependências e plugins (Maven)
├── README.md
├── .gitignore
└── src/test/
    ├── java/com/carrefour/api/
    │   ├── base/
    │   │   └── BaseTest.java            Setup base compartilhado (RestAssured + Allure)
    │   ├── client/
    │   │   ├── LoginClient.java         Camada de serviço da autenticação
    │   │   └── UsuarioClient.java       Camada de serviço do recurso usuário
    │   ├── factory/
    │   │   └── UsuarioFactory.java      Massa de dados dinâmica (Datafaker)
    │   ├── model/
    │   │   └── Usuario.java             POJO do recurso usuário
    │   └── tests/
    │       ├── LoginTest.java           Testes de autenticação (4)
    │       ├── UsuarioPostTest.java     Testes de cadastro (6)
    │       ├── UsuarioGetTest.java      Testes de listagem (3)
    │       ├── UsuarioGetByIdTest.java  Testes de consulta por id (2)
    │       ├── UsuarioPutTest.java      Testes de atualização (3)
    │       ├── UsuarioDeleteTest.java   Testes de exclusão (2)
    │       ├── UsuarioCrudE2ETest.java  Fluxo E2E completo (5)
    │       └── UsuarioDataDrivenTest.java  Cadastro data-driven (3)
    └── resources/
        ├── data/
        │   └── usuarios.data.json       Dados para os testes data-driven
        └── schemas/
            ├── cadastro-response-schema.json
            ├── usuarios-lista-schema.json
            └── login-response-schema.json
```

## Tecnologias Utilizadas

| Tecnologia | Função no Projeto |
|------------|-------------------|
| Java 17 | Linguagem usada para escrever os testes |
| Maven | Gerenciamento de dependências e execução do build/testes |
| RestAssured | Framework de automação que faz as requisições HTTP e valida as respostas |
| JUnit 5 | Framework de organização e execução dos testes (incl. testes parametrizados) |
| Hamcrest | Biblioteca de asserções (matchers) usada nas validações |
| JSON Schema Validator | Validação de contrato das respostas da API |
| Datafaker | Geração de massa de dados dinâmica |
| Jackson | Serialização/desserialização de JSON e leitura do arquivo data-driven |
| Allure | Geração de relatórios visuais detalhados |
| GitHub Actions | Pipeline que executa os testes automaticamente a cada commit ou pull request |
| JSON | Formato usado nos schemas e nos dados data-driven |
| YAML | Formato usado na configuração do pipeline de CI/CD |
| Git | Controle de versão do projeto |
