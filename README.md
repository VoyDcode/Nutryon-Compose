#1º Checkpoint – 2º Semestre: Docker Compose
### Equipe DimDim - Projeto Nutryon

Este projeto representa a modernização da arquitetura do aplicativo Nutryon, migrando de uma execução tradicional para uma solução orquestrada com **Docker Compose**, atendendo à solicitação do desafio da DimDim.

## 🏛️ Arquitetura

O projeto é composto por 2 serviços principais rodando em containers isolados:

1. **`app` (Nutryon API)**: Desenvolvido em Java/Spring Boot.
   - Utiliza um *build multi-stage* com Maven para gerar a aplicação e o `eclipse-temurin:17-jre-alpine` para executá-la de forma otimizada.
   - Roda com um **usuário sem privilégios administrativos** (`appuser`), garantindo segurança na execução.
   
2. **`db` (Oracle DB)**: Banco de dados relacional (Imagem oficial customizada leve `gvenzl/oracle-xe:21-slim-faststart`).
   - Carrega o script `init.sql` na inicialização do container, preparando todas as tabelas, triggers e populando os dados (seed).
   - Utiliza volume `nutryon_db_data` para persistência dos dados.

A comunicação ocorre através da network `nutryon_net`. 

### Variáveis de Ambiente e Health Checks
O arquivo `docker-compose.yml` faz a orquestração segura configurando automaticamente as credenciais pelo container do Oracle DB (com a senha solicitada `211099` e usuário `rm560087`), que as exportam à aplicação via a URL JDBC no ambiente do container `app`.
No docker compose há o uso de **Health checks** no BD. O `app` só sobe depois que o DB estiver `healthy` e aceitando conexões (graças ao `depends_on: db: condition: service_healthy`).

---

## 🚀 Comandos Essenciais do Docker Compose

Para gerenciar a aplicação, navegue até a raiz do diretório onde está o `docker-compose.yml` e execute:

* **Subir a aplicação em segundo plano (e recriar build):**
  `docker compose up -d --build`
* **Verificar o status dos serviços:**
  `docker compose ps`
* **Exibir os logs consolidados (ou de um serviço específico):**
  `docker compose logs -f`
  `docker compose logs -f app`
* **Parar os containers preservando dados:**
  `docker compose stop`
* **Remover os containers e a rede (sem remover volumes de dados):**
  `docker compose down`
* **Limpar os containers e também apagar a persistência de banco de dados:**
  `docker compose down -v`

---

## 📦 Processo de Deploy Passo a Passo

1. Garanta que você tenha o **Docker** e o **Docker Compose** devidamente instalados.
2. Clone ou navegue até o diretório desta aplicação (pasta `Nutryon_Docker`).
3. Abra um terminal de comandos.
4. Execute `docker compose up -d --build`.
5. O Docker fará o download da imagem do Oracle (pode demorar alguns minutos da primeira vez) e efetuará o build do pacote .jar do Java (usando Maven).
6. Aguarde alguns instantes as validações de healthcheck. (Use `docker compose ps` para avaliar se os serviços já estão `healthy`).
7. Quando tudo estiver "Up", acesse os endpoints pelo browser (ex: documentação OpenAPI localmente se ativada ou endpoints da aplicação via Postman: `http://localhost:8080`).

---

## 🛠️ Troubleshooting Básico (Resolução de Problemas)

* **O container `app` fecha inesperadamente alegando falha de conexão com o Banco:**
  Verifique se o container `db` subiu com sucesso rodando `docker compose logs db`. Pode acontecer de a primeira inicialização do Oracle demorar na sua máquina. O `healthcheck` tenta aguardar, contudo caso falhe, reinicie com `docker compose restart app`.
  
* **O script de SQL falhou / A senha está incorreta:**
  Garanta que não há dados sujos de execuções anteriores no volume rodando: `docker compose down -v` e executando `docker compose up -d` novamente, assim ele criará fresth start limpando a base do Oracle.
  
* **A Porta 8080 ou 1521 já está em uso:**
  Se em sua máquina essas portas estiverem tomadas por outra ação, modifique a seção `ports:` dentro do `docker-compose.yml` no lado esquerdo do `:` (ex: de `8080:8080` para `8081:8080`) e suba novamente.

* **Falta de espaço no Docker:**
  O Oracle e a compilação local (build multi-stage) exigem alguns gigabytes livres no Docker Desktop/servidor. Caso trave baixando as camadas de imagem, use `docker system prune` (cuidado para não perder coisas que usa de outros repositórios) ou aumente o disco do Docker pelo Painel de Controle (WSL2/HyperV).
