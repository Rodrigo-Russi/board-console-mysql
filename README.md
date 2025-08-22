# Projeto Board Console com MySQL

## Pré-requisitos
- Java 17+
- Maven
- MySQL rodando localmente

## Instalação

1. Crie o banco de dados e tabelas:
```bash
mysql -u root -p < db/schema.sql
```

2. Rode o projeto:
```bash
mvn clean compile exec:java
```

## Credenciais MySQL
- Usuário: root
- Senha: root