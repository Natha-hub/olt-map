

# OLT Map

Sistema desktop para documentação e visualização de infraestrutura de telecomunicações.

## Objetivo

O OLT Map tem como objetivo facilitar a documentação da infraestrutura de redes, permitindo visualizar os switches responsáveis pela alimentação das OLTs e identificar as VLANs associadas a cada switch.

## Problema

Em ambientes de telecomunicações, informações sobre equipamentos, conexões físicas e VLANs podem ficar dispersas em planilhas e documentos, dificultando a consulta e a manutenção da infraestrutura.

O sistema propõe centralizar essas informações em uma aplicação desktop.

## Funcionalidades

- Cadastro de equipamentos (Switches e OLTs).
- Cadastro e gerenciamento de VLANs.
- Associação de VLANs aos switches.
- Registro de conexões entre switches e OLTs.
- Visualização gráfica da topologia da infraestrutura.

## Tecnologias

- Java 24
- JavaFX 21
- FXML
- Hibernate / JPA
- SQLite
- Maven

## Arquitetura

- **Model:** entidades e relacionamentos.
- **Repository:** acesso e consultas ao banco de dados.
- **Service:** regras de negócio e transações.
- **Controller:** controle das interfaces JavaFX.
- **Persistência:** configuração e gerenciamento do banco de dados.

## Estrutura do projeto

```text
src/
├── main/
│   ├── java/br/com/oltmap/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── service/
│   │   ├── controller/
│   │   └── persistencia/
│   │
│   └── resources/
│       ├── fxml/
│       ├── css/
│       └── META-INF/
```

## Execução

O projeto utiliza Maven para gerenciamento de dependências e execução.

Comando previsto para execução:

```bash
mvn clean javafx:run
```

## Autor

Projeto acadêmico individual.
