# Compliance Service (Study Project)

Projeto de estudo para praticar **Spring Cloud** com **OpenFeign** em um fluxo de compliance de empresas.

A ideia principal e demonstrar como integrar servicos externos (sancoes e AML), aplicar regras de risco no dominio e persistir o resultado usando Spring Data.

## Objetivo de estudo

Este projeto foi criado para estudo, com foco em:

- Spring Boot
- Spring Cloud OpenFeign
- Circuit Breaker com Resilience4j
- Spring Data REST
- Organizacao em camadas (application, domain, infrastructure)

## O que a aplicacao faz

Quando uma empresa e criada, o sistema:

1. Busca dados de sancoes em um servico externo.
2. Busca perfil AML (anti-money laundering) em outro servico externo.
3. Monta um screening consolidado.
4. Aplica politica de compliance para definir status e nivel de risco.
5. Salva a empresa com o resultado da analise.

### Regras principais de risco

- Se houver sancao com `confidence > 0.8` -> `REJECTED`
- Senao, se houver PEP -> `MANUAL_REVIEW`
- Se aprovado, mas score AML > 70 -> `MANUAL_REVIEW`
- Nivel de risco:
  - `CRITICAL` para rejeitado
  - `HIGH` para score AML > 70
  - `MEDIUM` para score AML > 30
  - `LOW` caso contrario

## Stack tecnica

- Java 25
- Spring Boot 4.2.0
- Spring Cloud 2026.0.0
- OpenFeign
- Resilience4j Circuit Breaker
- Spring Data REST + KeyValue
- Gradle (wrapper incluso)

## Estrutura principal

- `src/main/java/springcloud/compliance/application` -> caso de uso
- `src/main/java/springcloud/compliance/domain` -> regras de negocio
- `src/main/java/springcloud/compliance/infrastructure` -> persistencia e integracoes externas
- `src/main/resources/application.properties` -> configuracoes

## Pre-requisitos

- Java 25 instalado
- Acesso ao terminal
- Servicos externos locais para simulacao:
  - Sanctions API em `http://localhost:3001`
  - AML API em `http://localhost:3002`

> Observacao: sem esses servicos, as chamadas Feign podem falhar (o cliente de sancoes possui fallback).

## Como rodar localmente

Na raiz do projeto, execute:

```powershell
.\gradlew.bat bootRun
```

A aplicacao sobe na porta padrao do Spring Boot (normalmente `8080`, se nao houver override).

## Como testar

Rodar testes:

```powershell
.\gradlew.bat test
```

Gerar build completo:

```powershell
.\gradlew.bat clean build
```

Rodar via JAR (apos build):

```powershell
java -jar build\libs\compliance-0.0.1-SNAPSHOT.jar
```

## API e fluxo de uso

A exposicao HTTP principal e feita pelo Spring Data REST no recurso `companies`.

Endpoint base esperado:

- `POST /companies` para criar empresa
- `GET /companies` para listar

Ao criar uma empresa, o evento de persistencia dispara automaticamente a analise de risco.

### Exemplo de criacao (PowerShell)

```powershell
$body = @{
  name = "Empresa Exemplo"
  registrationNumber = "123456789"
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "http://localhost:8080/companies" -ContentType "application/json" -Body $body
```

Depois, consulte:

```powershell
Invoke-RestMethod -Method Get -Uri "http://localhost:8080/companies"
```

## Configuracoes importantes

Arquivo: `src/main/resources/application.properties`

- `sanction-client.url=http://localhost:3001/`
- `sanction-client.api-key=<valor>`
- `aml-client.url=http://localhost:3002/`
- `aml-client.api-token=<valor>`
- `spring.cloud.openfeign.circuitbreaker.enabled=true`

Ajuste essas propriedades conforme o seu ambiente.

## Observacoes finais

- Este e um projeto educacional para praticar arquitetura e integracoes com Spring Cloud + Feign.
- Nao e um produto pronto para producao.
- Evolucoes sugeridas:
  - adicionar testes de integracao
  - validar payloads de entrada
  - adicionar observabilidade (metrics/tracing)
  - documentar endpoints com OpenAPI

