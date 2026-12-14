# API REST para Gestão de Categorias e Equipamentos

## 1. Introdução

Este trabalho apresenta o desenvolvimento de uma API REST destinada ao gerenciamento de categorias e equipamentos, elaborada como atividade avaliativa da disciplina de Desenvolvimento Web. A solução foi construída sobre o ecossistema Spring e contempla autenticação baseada em token do tipo *Bearer*, autorização fundamentada em perfis de acesso, versionamento do esquema de banco de dados por meio de *migrations* e tratamento explícito das situações de erro nos próprios fluxos da aplicação.

## 2. Objetivos

### 2.1 Objetivo geral

Disponibilizar um serviço web, aderente ao estilo arquitetural REST, capaz de cadastrar, consultar, alterar e remover informações relativas a categorias e equipamentos, assegurando a integridade dos dados e o controle de acesso às operações.

### 2.2 Objetivos específicos

- Organizar a aplicação em camadas com responsabilidades bem delimitadas;
- Modelar as entidades do domínio e o relacionamento entre elas, preservando as restrições de integridade;
- Criar e versionar a estrutura do banco de dados exclusivamente por meio do Flyway;
- Implementar autenticação com e-mail e senha, armazenando as senhas sob a forma de *hash*;
- Restringir as operações administrativas ao perfil `ADMIN`, permitindo ao perfil `USUARIO` apenas consultas;
- Responder às requisições com códigos HTTP coerentes e mensagens compreensíveis, sem exposição de detalhes internos.

## 3. Tecnologias utilizadas

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | 21 | Linguagem de programação |
| Spring Boot | 3.5.6 | Configuração e execução da aplicação |
| Spring Web | 6.2 | Exposição dos *endpoints* REST |
| Spring Data JPA / Hibernate | 3.5 / 6.6 | Mapeamento objeto-relacional e persistência |
| Spring Security | 6.5 | Autenticação e autorização |
| Bean Validation (Hibernate Validator) | 8.0 | Validação dos dados de entrada |
| PostgreSQL | 14 ou superior | Sistema gerenciador de banco de dados |
| Flyway | 11 | Versionamento do esquema do banco de dados |
| JJWT | 0.12.6 | Geração e validação de tokens JWT |
| JUnit 5 e Mockito | 5 | Testes unitários |
| Maven (*wrapper*) | 3.9.9 | Gerenciamento de dependências e construção |

## 4. Arquitetura e organização do código

Adotou-se uma arquitetura em camadas, na qual cada pacote concentra uma única responsabilidade. Essa separação reduz o acoplamento entre os componentes e facilita a manutenção, a leitura e a realização de testes.

```
src/main/java/br/com/exame/gestaoequipamentos
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
└── service
```

| Pacote | Responsabilidade |
|---|---|
| `controller` | Recebimento das requisições HTTP, acionamento da validação dos dados de entrada e composição das respostas, inclusive as de erro. |
| `service` | Regras de negócio, como verificação de duplicidades, existência de categorias, conversão de status e controle transacional. |
| `repository` | Acesso a dados por meio de interfaces do Spring Data JPA. |
| `entity` | Entidades persistentes (`Usuario`, `Categoria`, `Equipamento`) e enumerações do domínio (`Perfil`, `StatusEquipamento`). |
| `dto` | Objetos de entrada e de saída, implementados como `record`, que desacoplam o contrato da API do modelo de persistência. |
| `exception` | Exceções da aplicação, cada uma associada a um código HTTP e a uma descrição de erro. |
| `security` | Configuração do Spring Security, emissão e validação de tokens, filtro de autenticação e respostas para 401 e 403. |

O fluxo de uma requisição autenticada percorre as seguintes etapas: o filtro `JwtAuthenticationFilter` valida o token e identifica o usuário; o Spring Security verifica se o perfil possui permissão para a rota; o *controller* valida os dados recebidos e aciona o *service*; este aplica as regras de negócio e utiliza o *repository* para acessar o banco; por fim, o resultado é convertido em DTO e devolvido ao cliente.

## 5. Modelagem do domínio

O domínio é composto por três entidades. Uma categoria pode possuir vários equipamentos, ao passo que cada equipamento pertence a uma única categoria, o que caracteriza um relacionamento do tipo um-para-muitos (1:N).

| Entidade | Atributo | Regras |
|---|---|---|
| Categoria | `id` | Gerado automaticamente |
| | `nome` | Obrigatório, único e com 3 a 80 caracteres |
| | `descricao` | Opcional, com até 255 caracteres |
| Equipamento | `id` | Gerado automaticamente |
| | `patrimonio` | Obrigatório e único |
| | `nome` | Obrigatório, com 3 a 100 caracteres |
| | `descricao` | Opcional, com até 255 caracteres |
| | `status` | Aceita somente `DISPONIVEL`, `EM_USO` ou `MANUTENCAO` |
| | `categoria` | Obrigatória (chave estrangeira para `categorias`) |
| Usuário | `email` | Obrigatório e único |
| | `senha` | Armazenada exclusivamente como *hash* BCrypt |
| | `perfil` | Aceita somente `ADMIN` ou `USUARIO` |

As regras foram aplicadas em dois níveis complementares: na aplicação, por meio de Bean Validation e de verificações nos serviços, e no banco de dados, por meio de restrições `NOT NULL`, `UNIQUE`, `CHECK` e `FOREIGN KEY`. Desse modo, a integridade é preservada mesmo diante de acessos concorrentes ou de operações realizadas fora da API. A verificação de duplicidade do nome da categoria e do patrimônio desconsidera diferenças entre letras maiúsculas e minúsculas, e os espaços nas extremidades dos textos são removidos antes da gravação.

## 6. Migrations

A estrutura do banco de dados é criada e versionada exclusivamente pelo Flyway, a partir dos *scripts* localizados em `src/main/resources/db/migration`:

| Versão | Descrição |
|---|---|
| `V1__criar_tabela_usuarios.sql` | Tabela de usuários, com unicidade do e-mail e restrição dos perfis |
| `V2__criar_tabela_categorias.sql` | Tabela de categorias, com unicidade e limites de tamanho do nome |
| `V3__criar_tabela_equipamentos.sql` | Tabela de equipamentos, chave estrangeira para categorias, restrição de status e índices |
| `V4__inserir_usuarios_de_teste.sql` | Usuários iniciais para os perfis `ADMIN` e `USUARIO` |

A propriedade `spring.jpa.hibernate.ddl-auto` foi definida como `validate`. Assim, o Hibernate apenas confere a compatibilidade entre as entidades e o esquema criado pelas *migrations*, sem criar ou alterar tabelas.

## 7. Segurança

### 7.1 Autenticação

A autenticação ocorre na rota `POST /api/auth/login`, que recebe e-mail e senha. As credenciais são verificadas pelo `AuthenticationManager` do Spring Security, que utiliza o `UsuarioDetailsService` para recuperar o usuário no banco de dados e o `BCryptPasswordEncoder` para comparar a senha informada com o *hash* armazenado. Quando as credenciais são válidas, a aplicação emite um JSON Web Token (JWT) assinado com algoritmo HMAC-SHA, contendo o e-mail do usuário, o perfil, o emissor e a data de expiração (120 minutos, por padrão).

Nas requisições seguintes, o token deve ser enviado no cabeçalho `Authorization: Bearer <token>`. O filtro `JwtAuthenticationFilter` valida a assinatura, o emissor e a validade do token e, em seguida, registra o usuário autenticado no contexto de segurança. A aplicação opera de forma *stateless*, ou seja, não mantém sessão no servidor.

As senhas nunca são devolvidas nas respostas da API, uma vez que nenhum DTO de saída contém esse atributo.

### 7.2 Autorização

Somente a rota de autenticação é pública. As demais exigem um usuário autenticado e obedecem à seguinte matriz de permissões:

| Operação | `ADMIN` | `USUARIO` |
|---|:---:|:---:|
| Consultar categorias e equipamentos (`GET`) | Sim | Sim |
| Cadastrar categorias e equipamentos (`POST`) | Sim | Não |
| Alterar o status de equipamentos (`PATCH`) | Sim | Não |
| Remover equipamentos (`DELETE`) | Sim | Não |

### 7.3 Usuários de teste

| Perfil | E-mail | Senha |
|---|---|---|
| `ADMIN` | `admin@empresa.com` | `123456` |
| `USUARIO` | `usuario@empresa.com` | `123456` |

Os usuários são inseridos pela *migration* `V4`, que armazena apenas o *hash* BCrypt da senha.

## 8. Endpoints

| Método | Rota | Perfis | Sucesso | Erros previstos |
|---|---|---|---|---|
| `POST` | `/api/auth/login` | Público | 200 | 400, 401 |
| `POST` | `/api/categorias` | `ADMIN` | 201 | 400, 401, 403, 409 |
| `GET` | `/api/categorias` | `ADMIN`, `USUARIO` | 200 | 401 |
| `POST` | `/api/equipamentos` | `ADMIN` | 201 | 400, 401, 403, 404, 409 |
| `GET` | `/api/equipamentos` | `ADMIN`, `USUARIO` | 200 | 400, 401, 404 |
| `GET` | `/api/equipamentos/{id}` | `ADMIN`, `USUARIO` | 200 | 401, 404 |
| `PATCH` | `/api/equipamentos/{id}/status` | `ADMIN` | 200 | 400, 401, 403, 404 |
| `DELETE` | `/api/equipamentos/{id}` | `ADMIN` | 204 | 401, 403, 404 |

A listagem de equipamentos aceita os filtros opcionais `status` e `categoriaId`, que podem ser utilizados de forma isolada ou combinada, como em `/api/equipamentos?status=DISPONIVEL&categoriaId=1`.

Quanto à semântica HTTP, observaram-se as seguintes decisões:

- O cadastro de equipamento responde com `201 Created` e informa, no cabeçalho `Location`, o endereço do recurso criado;
- A alteração de status utiliza o método `PATCH`, apropriado para a modificação parcial de um recurso, conforme a RFC 5789;
- A remoção responde com `204 No Content`, sem corpo;
- Duplicidades de nome de categoria ou de patrimônio resultam em `409 Conflict`;
- A referência a uma categoria inexistente resulta em `404 Not Found`, por se tratar de recurso não localizado, em consonância com o exemplo de erro apresentado no enunciado.

### 8.1 Exemplos de requisição e resposta

**Autenticação**

```http
POST /api/auth/login
Content-Type: application/json

{ "email": "admin@empresa.com", "senha": "123456" }
```

```json
{ "token": "eyJhbGciOiJIUzM4NCJ9...", "tipo": "Bearer" }
```

**Cadastro de categoria**

```http
POST /api/categorias
Authorization: Bearer <token>
Content-Type: application/json

{ "nome": "Informática", "descricao": "Equipamentos de tecnologia" }
```

```json
{ "id": 1, "nome": "Informática", "descricao": "Equipamentos de tecnologia" }
```

**Cadastro de equipamento**

```http
POST /api/equipamentos
Authorization: Bearer <token>
Content-Type: application/json

{
  "patrimonio": "PAT-1001",
  "nome": "Notebook Dell",
  "descricao": "Notebook para desenvolvimento",
  "status": "DISPONIVEL",
  "categoriaId": 1
}
```

```json
{
  "id": 1,
  "patrimonio": "PAT-1001",
  "nome": "Notebook Dell",
  "descricao": "Notebook para desenvolvimento",
  "status": "DISPONIVEL",
  "categoria": { "id": 1, "nome": "Informática" }
}
```

**Alteração de status**

```http
PATCH /api/equipamentos/1/status
Authorization: Bearer <token>
Content-Type: application/json

{ "status": "MANUTENCAO" }
```

## 9. Validação e tratamento de erros

Em atendimento ao enunciado, não foram utilizados manipuladores globais de exceção, como `@ControllerAdvice` ou `@ExceptionHandler`. As situações de erro são tratadas diretamente nos fluxos implementados, da seguinte forma:

1. **Dados de entrada inválidos:** os DTOs possuem anotações do Bean Validation. Cada método do *controller* recebe o objeto `BindingResult` e, havendo violações, devolve imediatamente `400 Bad Request` com as mensagens correspondentes. A ausência do corpo da requisição também é verificada no próprio *controller*.
2. **Regras de negócio:** os serviços lançam exceções específicas (`RecursoNaoEncontradoException`, `RegistroDuplicadoException`, `DadosInvalidosException` e `CredenciaisInvalidasException`), que são capturadas por blocos `try/catch` no *controller* responsável pela operação e convertidas na resposta adequada.
3. **Status do equipamento:** o campo é recebido como texto e convertido no serviço. Dessa forma, um valor fora do conjunto permitido é tratado dentro do fluxo e produz `400 Bad Request` com a relação dos valores aceitos, em vez de provocar uma falha de desserialização antes da chegada ao *controller*.
4. **Ausência de autenticação e falta de permissão:** como essas verificações ocorrem na cadeia de filtros do Spring Security, antes de qualquer *controller*, foram tratadas pelos componentes que o próprio *framework* destina a essa finalidade, configurados em `SecurityConfig`: o `AuthenticationEntryPoint` (401) e o `AccessDeniedHandler` (403), ambos implementados na classe `RespostaErroSeguranca`.

Todas as respostas de erro adotam o mesmo formato:

```json
{ "status": 404, "erro": "Recurso não encontrado", "mensagem": "Equipamento não encontrado" }
```

| Situação | Código HTTP |
|---|---|
| Campos inválidos, status inexistente ou corpo ausente | 400 |
| Credenciais inválidas, token ausente, inválido ou expirado | 401 |
| Usuário autenticado sem permissão para a operação | 403 |
| Categoria ou equipamento inexistente | 404 |
| Nome de categoria ou patrimônio duplicado | 409 |

Além disso, as propriedades `server.error.include-stacktrace=never`, `server.error.include-message=never` e `server.error.include-exception=false` impedem a exposição de *stack trace*, comandos SQL ou nomes de classes internas. Requisições sintaticamente malformadas, como um JSON incompleto ou um identificador não numérico na URL, são rejeitadas pelo próprio Spring antes de alcançarem o *controller*. Nesses casos, devolve-se `400 Bad Request` no formato padrão do Spring Boot, também sem detalhes internos. Optou-se por manter esse comportamento porque padronizá-lo exigiria justamente um tratamento global, vedado pelo enunciado.

## 10. Execução do projeto

### 10.1 Pré-requisitos

- JDK 21;
- PostgreSQL 14 ou superior, ou Docker com Docker Compose.

O Maven não precisa estar instalado, pois o projeto inclui o Maven Wrapper (`mvnw` e `mvnw.cmd`).

### 10.2 Preparação do banco de dados

O banco de dados deve se chamar `exame_final`. Com o PostgreSQL instalado localmente, basta executar:

```sql
CREATE DATABASE exame_final;
```

Alternativamente, é possível iniciar um contêiner já configurado:

```bash
docker compose up -d
```

As tabelas e os usuários de teste são criados automaticamente pelo Flyway na primeira inicialização da aplicação.

### 10.3 Configuração

Os parâmetros de conexão e de segurança podem ser definidos por variáveis de ambiente. Na ausência delas, são adotados os valores padrão abaixo:

| Variável | Valor padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/exame_final` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | `postgres` |
| `JWT_SECRET` | Chave de desenvolvimento definida em `application.properties` |
| `JWT_EXPIRACAO_MINUTOS` | `120` |

Em ambiente de produção, recomenda-se definir `JWT_SECRET` com uma chave aleatória de, no mínimo, 32 caracteres.

### 10.4 Inicialização

Linux ou macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

A API ficará disponível em `http://localhost:8080`. Também é possível gerar o pacote executável e iniciá-lo diretamente:

```bash
./mvnw clean package
java -jar target/gestao-equipamentos-1.0.0.jar
```

### 10.5 Testes automatizados

```bash
./mvnw test
```

Os testes unitários verificam as regras de negócio dos serviços de categorias e de equipamentos, entre elas o cadastro válido, a recusa de duplicidades, a categoria inexistente, o status inválido, a aplicação dos filtros de listagem, a alteração de status e a remoção de registros. Por utilizarem objetos simulados (Mockito), dispensam a conexão com o banco de dados.

## 11. Considerações finais

A solução desenvolvida atende aos requisitos propostos ao integrar persistência relacional versionada, autenticação por token e autorização por perfis em uma arquitetura organizada em camadas. A aplicação das restrições de integridade tanto na aplicação quanto no banco de dados, aliada ao tratamento explícito dos erros nos fluxos, resulta em um serviço previsível para os clientes e seguro quanto à exposição de informações internas. Como possíveis evoluções, destacam-se a paginação das listagens, a renovação de tokens (*refresh token*) e a documentação interativa dos *endpoints* com a especificação OpenAPI.

## Referências

DUSSEAULT, L.; SNELL, J. **PATCH Method for HTTP**. RFC 5789. Internet Engineering Task Force, 2010. Disponível em: https://www.rfc-editor.org/rfc/rfc5789. Acesso em: 14 dez. 2026.

FIELDING, R. T. **Architectural Styles and the Design of Network-based Software Architectures**. 2000. Tese (Doutorado em Ciência da Computação) – University of California, Irvine, 2000.

FIELDING, R.; NOTTINGHAM, M.; RESCHKE, J. **HTTP Semantics**. RFC 9110. Internet Engineering Task Force, 2022. Disponível em: https://www.rfc-editor.org/rfc/rfc9110. Acesso em: 14 dez. 2026.

JONES, M.; BRADLEY, J.; SAKIMURA, N. **JSON Web Token (JWT)**. RFC 7519. Internet Engineering Task Force, 2015. Disponível em: https://www.rfc-editor.org/rfc/rfc7519. Acesso em: 14 dez. 2026.

JONES, M.; HARDT, D. **The OAuth 2.0 Authorization Framework: Bearer Token Usage**. RFC 6750. Internet Engineering Task Force, 2012. Disponível em: https://www.rfc-editor.org/rfc/rfc6750. Acesso em: 14 dez. 2026.

PROVOS, N.; MAZIÈRES, D. A Future-Adaptable Password Scheme. In: USENIX ANNUAL TECHNICAL CONFERENCE, 1999, Monterey. **Proceedings** [...]. Berkeley: USENIX Association, 1999.

REDGATE. **Flyway Documentation**. Disponível em: https://documentation.red-gate.com/flyway. Acesso em: 14 dez. 2026.

SPRING. **Spring Boot Reference Documentation**. Disponível em: https://docs.spring.io/spring-boot/. Acesso em: 14 dez. 2026.

SPRING. **Spring Security Reference**. Disponível em: https://docs.spring.io/spring-security/reference/. Acesso em: 14 dez. 2026.
