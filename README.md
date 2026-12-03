# Sistema de Monitoramento e CRUD de Telemetria (`CRUD-java`)

Aplicação CLI desenvolvida em Java 25 com persistência relacional em banco embarcado **H2 Database** via **JDBC** e **Maven**. O sistema simula o cadastro, consulta, atualização e exclusão de recursos críticos de infraestrutura (servidores de aplicação e instâncias de banco de dados), aplicando conceitos de Programação Orientada a Objetos (abstração, herança, polimorfismo e composição/agregação) e testes automatizados com **JUnit 5**.

---

## Diagrama de Classes

![Diagrama de Classes UML](./diagrama-CRUD.png)

---

## Arquitetura e Modelagem Orientada a Objetos

O projeto está organizado nos pacotes `school.sptech` e `school.sptech.especialistas`:

* **`RecursoMonitorado` (Classe Abstrata):** Define os atributos base de telemetria (`id`, `hostname`, `ambiente`, `usoCpuPercentual`, `usoRamPercentual`) e os contratos polimórficos `getTipoRecurso()`, `estaEmAlerta()` e `calcularIndicePressao()`.
* **`ServidorAplicacao` (Subclasse):** Estende `RecursoMonitorado` adicionando métricas específicas de aplicação (`latenciaP99Ms` e `threadsAtivas`) e regras próprias de criticidade e pressão.
* **`BancoDadosInstancia` (Subclasse):** Estende `RecursoMonitorado` adicionando métricas específicas de persistência (`ioWaitPercentual` e `conexoesAtivas`) e cálculo ponderado de alerta.
* **`CentralMonitoramento` (Agregação):** Gerencia uma coleção de `RecursoMonitorado` em memória, consolidando médias de CPU, filtragem por especialização e identificação de recursos em estado de alerta.
* **`ConexaoH2` e `RecursoMonitoradoDao` (Persistência JDBC):** Gerenciam a conexão com o banco embarcado H2 (`./data/telemetria_db`), executam o script `src/main/resources/sql/schema.sql` e implementam as operações completas de CRUD e buscas filtradas usando `PreparedStatement`.

---

## Estrutura de Diretórios

```text
CRUD-java/
├── data/
│   └── telemetria_db.mv.db
├── src/
│   ├── main/
│   │   ├── java/school/sptech/
│   │   │   ├── especialistas/
│   │   │   │   ├── BancoDadosInstancia.java
│   │   │   │   └── ServidorAplicacao.java
│   │   │   ├── CentralMonitoramento.java
│   │   │   ├── ConexaoH2.java
│   │   │   ├── Main.java
│   │   │   ├── RecursoMonitorado.java
│   │   │   └── RecursoMonitoradoDao.java
│   │   └── resources/sql/
│   │       └── schema.sql
│   └── test/
│       └── java/school/sptech/
│           └── RecursoMonitoradoDaoTest.java
├── diagrama-CRUD.png
├── pom.xml
└── README.md