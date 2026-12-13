# DIO Spring Boot - Final Project 05: Spring AI (budgeting)

## Contexto
Este projeto parte do módulo `05-spring-ai` da trilha Spring Boot da DIO. Trata-se de uma API de controle financeiro pessoal construída com Spring Boot e Spring AI, mantendo a arquitetura em camadas inspirada em DDD/Clean Architecture (`domain`, `application` e `infrastructure`) adotada ao longo da trilha.

O intuito da entrega foi evoluir o projeto base com base nos conhecimentos adquiridos durante o curso. A melhoria escolhida foi a criação de um novo caso de uso exposto como Tool de IA (`SummarizeTransactionsByCategoryUseCase`), responsável por retornar o valor total gasto e a quantidade de transações de uma categoria.

## Tecnologias utilizadas
- Java 25
- Spring Boot 4
- Spring AI
- Groq API (`openai/gpt-oss-20b`, `whisper-large-v3`, `canopylabs/orpheus-v1-english`)
- Spring Data JPA
- MySQL (via Docker Compose)
- H2 (em memória, configurado em `testRuntimeOnly` para os testes)
- JUnit 5, Mockito e AssertJ
- Gradle

## Melhorias e adaptações implementadas

### Migração da OpenAI para o Groq
Como a chave usada no projeto base era da OpenAI, foi necessária a mudança de provedor para um que fornecesse um plano gratuito para uso. Porém, apenas trocar a chave não foi suficiente, algumas alterações essenciais precisaram ser feitas para manter a compatibilidade com o fluxo completo do projeto:
- Apontamento da `spring.ai.openai.base-url` para o endpoint compatível com OpenAI do Groq (`https://api.groq.com/openai`);
- Troca dos modelos de chat/Tool Calling (`openai/gpt-oss-20b`), transcrição (`whisper-large-v3`) e síntese de voz (`canopylabs/orpheus-v1-english`, voz `troy`);
- Adaptação dos prompts, descrições de tools e áudios para **inglês**, mudança do formato de áudio de saída para **`wav`** e instrução de respostas curtas (abaixo de **200 caracteres**), respeitando as restrições específicas do modelo de TTS (`canopylabs/orpheus-v1-english`), que atualmente suporta inglês/árabe, saída em `wav` e textos curtos;
- Inclusão do banco em memória **H2** (`testRuntimeOnly`) no `build.gradle` para executar a suíte de testes sem depender do Docker.

### Nova funcionalidade: Resumo de gastos por categoria
Foi implementada a funcionalidade de resumo de gastos por categoria, disponível tanto via REST quanto por linguagem natural no assistente de IA (Tool Calling):
- **Caso de uso e Tool**: criação de `SummarizeTransactionsByCategoryUseCase` (anotado com `@Tool(name = "summarize-transactions-by-category")`) e `CategorySummaryOutput`, registrado no `ChatClient` em `TransactionController`;
- **Endpoint REST**: criação de `CategorySummaryResponse` e da rota `GET /transactions/{category}/summary`;
- **Moeda e conversão**: acompanhando a mudança de idioma para o inglês, os valores passaram a ser tratados em dólares, com conversão de centavos para dólares utilizando `BigDecimal` na saída do resumo;
- **Decisão de design**: por questões de simplicidade e para manter a regra de negócio independente do banco de dados, a soma e a contagem dos gastos foram feitas na camada `application` reutilizando `findAllByCategory` com `stream()`.

## Como executar a aplicação

### Pré-requisitos
- Java 25
- Docker (o MySQL sobe automaticamente via `compose.yml` no `bootRun`)
- Uma conta no Groq (plano gratuito é suficiente; na primeira chamada ao TTS, aceite os termos do modelo `canopylabs/orpheus-v1-english` no Groq Console)
- Variável de ambiente `GROQ_API_KEY` configurada

### Execução
```bash
export GROQ_API_KEY=<chave-do-groq>
./gradlew bootRun
```

## Como testar o fluxo principal

### Endpoints da API
1. `POST /transactions`: cadastra uma nova transação
2. `GET /transactions/{category}`: lista transações de uma categoria (`GROCERIES`, `PHARMA`, `AUTO`)
3. `GET /transactions/{category}/summary` *(novo)*: retorna a quantidade de transações e o valor total gasto em dólares na categoria
4. `POST /transactions/ai`: recebe um áudio, transcreve com Whisper, aciona o LLM com Tool Calling e devolve a resposta em áudio (`audio/wav`)

### Exemplo rápido do novo endpoint
```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Supermarket","category":"GROCERIES","amount":1550}'

curl http://localhost:8080/transactions/GROCERIES/summary
```

Resposta esperada:
```json
{
  "category": "GROCERIES",
  "transactionCount": 1,
  "totalAmount": 15.50
}
```

No fluxo de IA (`SummarizeToolCallingIT`), ao perguntar *"How much did I spend on auto and how many transactions are there?"* após cadastrar duas transações de `$50.00` e `$30.00`, o modelo aciona automaticamente a tool `summarize-transactions-by-category` e responde:

> *"You spent $80.00 on auto in 2 transactions."*

### Testes automatizados
Para rodar os testes (unitários com Mockito e de integração com o Groq):
```bash
export GROQ_API_KEY=<chave-do-groq>
./gradlew test
```

Foram adicionados:
- `SummarizeTransactionsByCategoryUseCaseTest`: testes unitários cobrindo categoria com transações e categoria vazia;
- `SummarizeToolCallingIT`: teste de integração validando o LLM selecionando a nova tool de resumo.

## O que eu aprendi durante o desafio
O maior aprendizado neste projeto foi, sem dúvida, o **Spring AI** na prática. Para realizar a migração de provedor, foi necessário entender como integrar uma API compatível com OpenAI no Spring AI e adaptar o fluxo às exigências reais de cada modelo: como idioma, formato de áudio (`wav`) e o limite de caracteres do modelo de síntese de voz.

Outro ponto importante foi o primeiro contato prático com **DDD e Arquitetura em Camadas**, um padrão de design que dá ênfase ao objetivo e às regras do negócio:
- **`domain`**: concentra as entidades, enums e contratos centrais da lógica de negócio;
- **`application`**: orquestra os casos de uso (`UseCases`) e expõe as ferramentas (`@Tool`) para a IA por meio de inputs e outputs independentes;
- **`infrastructure`**: cuida da comunicação externa, tanto nas requisições HTTP (`Controllers`, `Request`/`Response`) quanto na persistência no banco de dados (JPA/MySQL).

Por fim, aprendi a escrever meus primeiros testes utilizando o padrão **Arrange → Act → Assert**: no *Arrange*, preparamos os dados de entrada e os *Mocks* (objetos simulados de dependências como o `TransactionRepository`, evitando acesso ao banco real nos testes unitários); no *Act*, chamamos o método a ser testado e guardamos o resultado; e no *Assert*, verificamos se o retorno corresponde ao esperado. Com essa base, foram criados tanto testes unitários quanto testes de integração.