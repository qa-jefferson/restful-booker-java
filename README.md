# Restful Booker: testes de API em Java

[![Testes de API](https://github.com/qa-jefferson/restful-booker-java/actions/workflows/testes.yml/badge.svg)](https://github.com/qa-jefferson/restful-booker-java/actions/workflows/testes.yml)

Testes automatizados da [Restful Booker](https://restful-booker.herokuapp.com/), uma API de reservas criada para a prática de testes, com Java, REST Assured e JUnit.

- **Regressão:** 49 testes do comportamento correto da API. Devem sempre passar.
- **Bugs conhecidos:** 11 bugs encontrados, em 15 testes que **falham de propósito** enquanto o bug existir.

Os testes rodam contra a API online por padrão. Também dá para rodar contra uma cópia local, no Docker.

## Como rodar

Requisito: Java 17 ou mais novo. O Maven não precisa ser instalado, porque o projeto usa o Maven Wrapper.

No Windows (PowerShell):

```powershell
.\mvnw test
```

No Linux ou macOS:

```bash
./mvnw test
```

| Comando                                | O que faz                                                         |
| -------------------------------------- | ----------------------------------------------------------------- |
| `.\mvnw test`                          | Roda a regressão contra a API online                              |
| `.\mvnw test -Pbugs`                   | Roda os bugs conhecidos, que falham de propósito                  |
| `.\mvnw test -Dambiente=local`         | Roda a regressão contra a API local                               |
| `.\mvnw test "-Dtest=CriarReservaTest"` | Roda uma classe                                                   |
| `.\mvnw allure:serve`                  | Abre o relatório Allure com os resultados que estão em `target`   |
| `.\mvnw clean`                         | Apaga os resultados, para o próximo relatório começar do zero     |

### API local

Requisito: Docker. A imagem ocupa cerca de 1,7 GB.

```powershell
docker compose up -d --wait
```

```powershell
.\mvnw test -Dambiente=local
```

```powershell
docker compose down
```

A API fica em `http://localhost:3001`. Para apontar para outro endereço, use `"-DbaseUrl=http://endereco"`.

## Bugs encontrados

| ID     | Severidade  | Situação                                      | Esperado               | Atual                                    |
| ------ | ----------- | --------------------------------------------- | ---------------------- | ---------------------------------------- |
| BUG-01 | Crítica     | Login com senha errada                        | 401                    | 200                                      |
| BUG-02 | Média       | Reserva sem um campo obrigatório              | 400                    | 500                                      |
| BUG-03 | Crítica     | Preço em texto                                | 400                    | 200, e o preço vira `null`               |
| BUG-04 | Crítica     | Preço negativo                                | 400                    | 200, e o preço é gravado                 |
| BUG-05 | Crítica     | Preço 150.75                                  | Gravar 150.75          | Grava 150                                |
| BUG-06 | Crítica     | Depósito `"false"` em texto                   | 400                    | 200, e a reserva fica como paga          |
| BUG-07 | Crítica     | Check-out antes do check-in                   | 400                    | 200, e o período é gravado               |
| BUG-08 | Média       | Filtro pela data exata do check-in            | Encontrar a reserva    | Lista vazia                              |
| BUG-09 | Média       | Filtro com data inválida                      | 400                    | 500                                      |
| BUG-10 | Baixa       | Excluir uma reserva que não existe            | 404                    | 405                                      |
| BUG-11 | Bloqueadora | Enviar `bookingid` em uma alteração           | O ID não muda          | O ID muda e a reserva some do endereço original |

- **BUG-08:** a documentação da API promete datas maiores **ou iguais** à informada.
- **Demais casos:** a documentação não define o comportamento. O esperado segue o significado dos status HTTP e as regras de um sistema de reservas.

## Técnicas de teste

| Técnica                    | Onde                                                                       |
| -------------------------- | -------------------------------------------------------------------------- |
| Partição de equivalência   | `CriarReservaTest`, `AutenticacaoTest`, `BugsDeCriacaoTest`                |
| Análise de valor limite    | `CriarReservaTest`: preço 0 e 1, estadia de 1 noite, 29 de fevereiro       |
| Tabela de decisão          | `AutorizacaoTest`: operação x credencial                                   |
| Transição de estados       | `CicloDeVidaDaReservaTest`                                                 |
| Teste de contrato (schema) | `CriarReservaTest`, `ConsultarReservaTest`                                 |
| Teste exploratório         | Origem dos bugs                                                            |

## Arquitetura

```
src/test/java/io/github/qajefferson/booker/
  config/      ambiente e endereço da API
  client/      uma classe por recurso da API; só envia a requisição
  model/       reserva e respostas, como records
  data/        massa de dados
  support/     extensões do JUnit: espera pela API e limpeza das reservas
  regressao/   testes que devem passar
  bugs/        testes dos bugs conhecidos
src/test/resources/
  schemas/     contrato das respostas em JSON Schema
```

## Decisões técnicas

| Decisão                                              | Motivo                                                                                   |
| ---------------------------------------------------- | ---------------------------------------------------------------------------------------- |
| Clientes devolvem a resposta sem verificar           | O mesmo método serve para o caso de sucesso e o de erro; quem verifica é o teste         |
| Extensões do JUnit em vez de uma classe `BaseTest`   | Cada teste usa só o que precisa, sem herança                                             |
| Cada teste cria a própria reserva                    | A API online é compartilhada: nenhum teste depende de ID fixo ou de outro teste          |
| Sobrenome único, conferido antes de apagar           | A API online reinicia, e um ID pode passar a ser da reserva de outra pessoa              |
| Uma nova tentativa só na regressão online            | Absorve um reinício no meio do teste; o Allure mostra a repetição                        |
| Espera pela API antes do primeiro teste              | Separa ambiente fora do ar de falha de teste                                             |
| No máximo 4 classes em paralelo                      | Mais rápido sem sobrecarregar um serviço público                                         |
| Compilação com todos os avisos tratados como erro    | Mantém o código limpo desde o início                                                     |

## Integração contínua

O GitHub Actions roda a cada push e pull request:

- **Site online:** regressão, bugs conhecidos e relatório Allure, disponível para baixar na execução.
- **API local no Docker:** a mesma regressão, contra uma cópia isolada.

Para publicar o relatório no GitHub Pages, escolha **GitHub Actions** em Settings > Pages e crie a variável de repositório `PUBLICAR_RELATORIO` com o valor `true`.
