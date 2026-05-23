# Chronicles of Etherion - Player Assistant

---

# Como executar

## Pré-requisitos

- Docker
- Java
- Maven

---

## 1. Clone o repositório

```bash
git clone https://github.com/SulamitaViegas123/chronicles-of-etherion-player-assistant
cd chronicles-of-etherion-player-assistant
```

---

## 2. Inicie o banco de dados vetorial

```bash
docker compose up -d
```

---

## 3. Inicie a aplicação

```bash
mvn spring-boot:run
```

---

# Documentação

## POST `/chat`

Recebe uma pergunta em linguagem natural e retorna uma resposta gerada pela IA com base exclusivamente nos documentos indexados.

---

## Corpo de requisição

```json
{
  "message": "string"
}
```

---

## Corpo de resposta

```json
{
  "response": "string",
  "source": "string"
}
```

---

# Exemplo de requisição

```json
{
  "message": "Qual artefato é capaz de derrotar o dragão?"
}
```

---

# Exemplo de resposta

```json
{
  "response": "O mineral Pyronite consegue romper as escamas congeladas dos dragões. Ferreiros especializados utilizam este mineral para produzir armas anti-dragão, que são capazes de derrotá-los.",
  "source": "Documento 3 — Os Dragões de Gelo de Nythara Nythara é uma vasta região congelada localizada ao extremo norte de Etherion..."
}
```

---

# Arquitetura do projeto

```text
src/main/java
│
├── presentation
│   ├── controllers
│   └── transferobjects
│
├── service
│   └── IngestionService.java
│
└── config
```

- **presentation**: responsável pelos endpoints REST e objetos de transferência de dados da API.
- **service**: contém as regras de negócio, ingestão dos documentos e indexação vetorial.
- **config**: responsável pelas configurações do Spring AI, banco de dados e integração com o modelo generativo.

---

# Integrantes do grupo

- RM561089 - Sulamita Viegas dos Santos
- RM561090 - Matteus Viegas dos Santos
- RM560914 - Lucas Almeida de Siqueira