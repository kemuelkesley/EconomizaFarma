# 🛒 Economiza Alagoas - Backend API (v1.0)

Esta é a API central do **Economiza Alagoas**, um sistema projetado para buscar e fornecer os menores preços de medicamentos no Estado de Alagoas. O backend atua de forma autônoma, consumindo dados governamentais e servindo informações otimizadas para aplicações clientes.

## 🚀 Arquitetura e Tecnologias
- **Linguagem:** Java 17+
- **Framework:** Spring Boot 3
- **Banco de Dados:** PostgreSQL
- **Infraestrutura:** Docker e Docker Compose
- **Integração Externa:** API Economiza Alagoas (SEFAZ-AL)
- **Rotinas Autônomas (Cron):** Spring `@Scheduled`

## ⚙️ O Robô Sincronizador (SefazSyncService)
O núcleo inteligente do sistema mantém a base de dados atualizada sem intervenção humana:
- O serviço autônomo executa diariamente às **03:00 da manhã (Horário de Maceió)**.
- Consulta a tabela `medicamento_monitorado` para iterar sobre os medicamentos ativos.
- Comunica-se com a SEFAZ solicitando o histórico de notas fiscais dos últimos 3 dias, filtrando geograficamente (código IBGE) e por setor (GPC `51000000`).
- Consolida os preços, informações das farmácias e as coordenadas geográficas exatas (Latitude/Longitude) no banco de dados relacional.

## 📋 Pré-requisitos
Para executar este projeto em ambiente de desenvolvimento, você precisará de:
- Java JDK 17 ou superior
- Maven
- Docker e Docker Compose instalados

## 🐳 Subindo o Banco de Dados
O projeto utiliza um contêiner Docker para o PostgreSQL. Para inicializar o banco, abra o terminal na raiz do projeto onde está o arquivo `docker-compose.yml` e execute:

```bash
docker-compose up -d
```
## 🔑 Configuração de Ambiente de Segurança

```
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/economiza_db
    username: postgres
    password: admin
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true

sefaz:
  api:
    token: ${SEFAZ_TOKEN:}
```

## Variável de execução

````
SEFAZ_TOKEN: [Insira seu token pessoal de acesso à SEFAZ]
````

## Endpoint

````
GET /api/produtos/menor-preco?nome={nome_do_remedio}
````

## Json de Retorno

````
[
    {
        "nomeFarmacia": "FARMACIA DO TRABALHADOR DAS ALAGOAS",
        "logradouro": "Rua FORMOSA",
        "bairro": "PONTA GROSSA",
        "telefone": "(82) 99919995",
        "latitude": -9.6634151,
        "longitude": -35.7558823,
        "nomeProduto": "LOSARTANA POTASSICA CP 50MG",
        "preco": 1.25,
        "dataAtualizacao": "24/08/2026 10:42"
    }
]