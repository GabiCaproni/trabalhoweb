# Reading Tracker — Delivery 2 (Full Stack)

Trabalho semestral da disciplina de Desenvolvimento Web da UNIFAL-MG, sob orientação do professor Rodrigo Martins Pagliares.

A aplicação substitui o registro de leituras em Word por uma biblioteca digital com gerenciamento de livros, autores e leituras. A Delivery 2 integra o frontend da primeira entrega a uma API REST e ao banco de dados persistente H2.

- Repositório: https://github.com/GabiCaproni/trabalhoweb
- Branch: `delivery-2`
- Primeira entrega: tag `delivery-1`
- Vídeo da Delivery 2: **pendente — inserir o link antes da submissão.**

## 1. Equipe

| Nome | Matrícula |
|---|---|
| Adauclever Pacheco Lino | 2025.1.08.001 |
| Danilo Carvalho Firme | 2025.1.08.038 |
| Gabriella Caproni | 2025.1.08.008 |
| Guilherme Pereira Falcucci | 2025.1.08.027 |

Giovanne Cabral, integrante da Delivery 1, deixou a equipe conforme informado pelo grupo. A alteração está sujeita à aprovação do professor, pois o enunciado estabelece que a composição não pode mudar entre entregas.

## 2. Tecnologias utilizadas

Java 21 (Eclipse Temurin 21.0.11), Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA, Hibernate, Validation, Maven Wrapper, H2, Jackson 3, HTML, CSS e JavaScript puro (ES Modules, Fetch API e async/await), Git e GitHub.

## 3. Como executar

Requisitos: JDK 21 ou superior, navegador e acesso à internet para baixar as dependências na primeira execução. Não é necessário instalar Maven separadamente, MySQL, Docker ou Live Server.

```bash
git clone -b delivery-2 https://github.com/GabiCaproni/trabalhoweb.git
cd trabalhoweb
```

Windows (CMD):

```cmd
mvnw.cmd spring-boot:run
```

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Abra http://localhost:8080 após a inicialização e a carga inicial. A porta 8080 deve estar livre. Para parar o servidor, pressione Ctrl+C. Desative a tradução automática do navegador para visualizar a interface original em inglês.

## 4. Arquitetura e organização

```text
Frontend (HTML/CSS/JS)
        ↕ HTTP/JSON via fetch
Controller (API REST)
        ↕
Service (regras de negócio e transações)
        ↕
Repository (Spring Data JPA)
        ↕
Hibernate / H2
```

O Tomcat embutido serve a interface e a API na mesma origem. Os controllers recebem requisições, os services aplicam regras de negócio, os repositories acessam o banco e os DTOs definem os formatos JSON. GlobalExceptionHandler padroniza erros. O `store.js` centraliza as chamadas HTTP e substitui o localStorage da Delivery 1.

```text
trabalhoweb/
├── .mvn/
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/br/edu/unifal/readingtracker/
│   │   │   ├── ReadingtrackerApplication.java
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   └── config/SeedDataLoader.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── seed.json
│   │       └── static/
│   │           ├── index.html, books.html, authors.html, readings.html
│   │           ├── header.html, footer.html, style.css
│   │           └── js/
│   └── test/
└── data/ (banco local gerado na execução)
```

## 5. Banco de dados e persistência

```properties
spring.datasource.url=jdbc:h2:file:./data/readingtracker
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
server.port=8080
```

| Entidade | Responsabilidade |
|---|---|
| Country | Países e nacionalidades |
| Author | Autores e datas biográficas |
| Theme | Temas literários |
| Book | Livros, classificações, autores e temas |
| Reading | Histórico, status, ano, nota, prioridade e observações |

Relacionamentos: Country 1:N Author; Author N:N Book; Theme N:N Book; Book 1:N Reading. As associações N:N utilizam book_authors e book_themes.

Na primeira execução, SeedDataLoader importa `src/main/resources/seed.json` na ordem países, temas, autores, livros e leituras. Os identificadores são gerados pelo banco e as referências são remapeadas. Nas próximas execuções, os dados existentes são preservados.

O seed publicado contém 27 países, 101 autores, 135 temas, 143 livros e 143 leituras. O guia indica 132 temas; a divergência permanece pendente de conferência com o arquivo oficial. Foi preservado o JSON da primeira entrega.

Reset Data pede confirmação, exclui os registros e recarrega o seed dentro de uma transação. Os IDs podem mudar após a restauração. Download Backup exporta os dados atuais da API em JSON. O arquivo do banco não deve ser versionado.

## 6. Checklist de requisitos

Situação baseada na implementação e nos testes manuais relatados pelo grupo.

| ID | Requisito | Situação |
|---|---|---|
| FR-01 | Gerenciar autores, incluindo bloqueio de exclusão quando vinculados a livros | Implementado |
| FR-02 | Gerenciar livros, associar autores e temas existentes e criar temas | Implementado |
| FR-03 | Gerenciar leituras, cadastrar livro e primeira leitura juntos, excluir leituras vinculadas após confirmação | Implementado |
| FR-04 | Fluxo de status, limpeza de campos incompatíveis e confirmações | Implementado na interface e com validações no servidor |
| FR-05 | Histórico ordenável por título, autor, status, ano e nota, com tratamento de valores ausentes | Implementado |
| FR-06 | Validações na interface e no servidor, mensagens de erro | Implementado; revisão de casos de borda recomendada |
| FR-07 | Carga inicial, persistência e restauração | Implementado |
| FR-15 (opcional) | Importação e exportação | Parcial: exportação de backup JSON |
| FR-18 (opcional) | DTOs e tratamento global de erros | Implementação de DTOs e tratamento global de exceções; verificação integral pendente |

Não são reivindicados os demais requisitos opcionais.

## 7. API REST

URL base: http://localhost:8080/api. Os corpos das requisições e respostas utilizam application/json.

| Método | Endpoint | Finalidade | Sucesso |
|---|---|---|---|
| GET | `/api/authors` | Listar autores | 200 |
| POST | `/api/authors` | Cadastrar autor | 201 |
| GET | `/api/authors/{id}` | Consultar autor | 200 |
| PUT | `/api/authors/{id}` | Editar autor | 200 |
| DELETE | `/api/authors/{id}` | Excluir autor | 204 |
| GET | `/api/books` | Listar livros | 200 |
| POST | `/api/books` | Cadastrar livro | 201 |
| GET | `/api/books/{id}` | Consultar livro | 200 |
| PUT | `/api/books/{id}` | Editar livro | 200 |
| DELETE | `/api/books/{id}` | Excluir livro e leituras | 204 |
| GET | `/api/books/{id}/readings` | Listar leituras de um livro | 200 |
| POST | `/api/books/{id}/readings` | Cadastrar leitura | 201 |
| GET | `/api/readings` | Listar leituras | 200 |
| PUT | `/api/readings/{id}` | Editar leitura | 200 |
| DELETE | `/api/readings/{id}` | Excluir leitura | 204 |
| GET | `/api/themes` | Listar temas | 200 |
| POST | `/api/themes` | Cadastrar tema | 201 |
| GET | `/api/countries` | Listar países | 200 |
| POST | `/api/reset` | Restaurar dados iniciais | 204 |
| POST | `/api/books/with-reading` | Cadastrar livro e primeira leitura em uma transação | 201 |

### Exemplos de requisição e resposta

Os IDs são ilustrativos; utilize os identificadores retornados pelo servidor.

**POST /api/authors** — requisição:

```json
{"name":"Sample Author","countryId":null,"birthDate":null,"deathDate":null}
```

Resposta 201:

```json
{"id":102,"name":"Sample Author","countryId":null,"birthDate":null,"deathDate":null}
```

**POST /api/books** — requisição:

```json
{"title":"Sample Book","authorIds":[102],"publicationYear":2020,"form":"Novel","mode":"Prose","content":"Fiction","themeIds":[]}
```

Resposta 201:

```json
{"id":144,"title":"Sample Book","authorIds":[102],"publicationYear":2020,"form":"Novel","mode":"Prose","content":"Fiction","themeIds":[]}
```

**POST /api/books/144/readings** — requisição:

```json
{"bookId":144,"status":"Read","yearRead":2026,"grade":8.5,"recommendedBy":null,"priority":null,"notes":null}
```

Resposta 201:

```json
{"id":144,"bookId":144,"status":"Read","yearRead":2026,"grade":8.5,"recommendedBy":null,"priority":null,"notes":null}
```

**POST /api/books/with-reading** — requisição:

```json
{"book":{"title":"Wishlist example","authorIds":[],"themeIds":[]},"firstReading":{"status":"Want to read","priority":"High"}}
```

Resposta 201: objeto com `book` e `firstReading`, contendo os DTOs persistidos.

### Tratamento de erros

200 indica sucesso, 201 criação, 204 sucesso sem corpo, 400 dados inválidos, 404 recurso inexistente, 409 conflito e 500 falha interna.

Exemplo de resposta 400:

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": [
    {"field": "yearRead", "message": "Year read is required when status is Read"}
  ]
}
```

## 8. Regras de negócio

- Autor: nome obrigatório e único sem distinção entre maiúsculas e minúsculas; país da lista fixa; nascimento não futuro; falecimento posterior ao nascimento quando ambas as datas forem informadas. Autores associados a livros não podem ser excluídos.
- Livro: título obrigatório, autores e temas existentes, temas sem duplicatas, ano de publicação não futuro e diferente de zero. Anos negativos são permitidos para obras a.C. Classificações utilizam listas controladas.
- Leitura: livro e status obrigatórios, ano não futuro nem anterior à publicação, nota de 0 a 10 em passos de 0,5. Prioridade somente para Want to read.
- A interface confirma a limpeza de ano e nota incompatíveis com o novo status e preserva recomendações e observações no fluxo de edição.
- A exclusão de um livro elimina suas leituras; o cadastro conjunto de livro e primeira leitura é transacional.
- Países são somente consultados; temas têm nomes únicos.

| Status | Ano | Nota | Prioridade |
|---|---|---|---|
| Want to read | Não permitido | Não permitida | Opcional |
| Reading | Não permitido | Não permitida | Não permitida |
| Paused | Não permitido | Não permitida | Não permitida |
| Read | Obrigatório | Opcional | Não permitida |
| Abandoned | Opcional | Opcional | Não permitida |

## 9. Testes realizados

Testes manuais relatados pelo grupo:

- Compilação Maven e inicialização do Spring Boot.
- Consulta da API, cadastro pela interface e confirmação do registro retornado em JSON.
- Persistência de registro de teste após reiniciar o servidor.
- CRUD de autores, livros e leituras; bloqueio de autor duplicado e exclusão de autor vinculado.
- Mudanças de status, ordenação do histórico e rejeição de anos e notas inválidos.
- Restauração dos dados iniciais.
- Clone limpo da branch delivery-2 com execução pelo Maven Wrapper e exibição de 143 livros, 101 autores e 143 leituras.

Para repetir a compilação: `mvnw.cmd clean compile` (Windows). Para inspecionar a integração, use F12 → Network → Fetch/XHR e confira as chamadas a /api. Para verificar a persistência, cadastre um registro de teste, reinicie o servidor e consulte novamente. Faça backup antes de Reset Data, pois a operação elimina alterações atuais.

Não declaramos cobertura automatizada integral. Os testes manuais não substituem uma suíte completa de testes automatizados.

## 10. Declaração de uso de inteligência artificial

| Ferramenta | Utilização | Partes afetadas |
|---|---|---|
| ChatGPT | Apoio conceitual, geração e adaptação de código, configuração, integração, depuração, planejamento de testes e documentação | Entidades, repositories, DTOs, services, controllers, exceções, SeedDataLoader, application.properties, organização do projeto, store.js e README; apoio a HTML/CSS/JS na Delivery 1 |
| Claude | Revisão da Delivery 1, validações, padronização de erros, centralização de mensagens e documentação, conforme declaração original | validation.js, store.js, authors.js, books.js, readings.js, home.js, messages.js, style.css e README |

As ferramentas foram utilizadas como apoio ao desenvolvimento. Os integrantes devem compreender e saber explicar o código submetido. Os testes manuais foram realizados pelo grupo.

## 11. Entrega

O vídeo de até 15 minutos deve demonstrar os requisitos em execução, a persistência após reinicialização e explicar controllers, services, repositories, configuração do banco e chamadas HTTP do frontend.

Antes de enviar, inserir o link público do vídeo neste README, confirmar a composição da equipe e criar a tag definitiva `delivery-2` no commit a ser avaliado.

Prazo: 11/12/2026 às 23h59 (Brasília). Enviar ao professor por e-mail o link do repositório, o vídeo e a autoavaliação de 0 a 5, conforme o enunciado.
