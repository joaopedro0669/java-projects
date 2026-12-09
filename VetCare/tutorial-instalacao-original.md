Professor Rafael Godoi Orbolato  
18/09/2026

# Instalação PostgreSQL via Docker no Linux

1. Instalar o Docker

   ```bash
   sudo apt install -y apt-transport-https ca-certificates curl software-properties-common gnupg lsb-release

   curl -fsSL [https://download.docker.com/linux/ubuntu/gpg](https://download.docker.com/linux/ubuntu/gpg) | sudo gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg

   sudo chmod a+r /usr/share/keyrings/docker-archive-keyring.gpg

   echo "deb [arch=$(dpkg --print-architecture) signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] [https://download.docker.com/linux/ubuntu](https://download.docker.com/linux/ubuntu) "$(. /etc/os-release && echo "$UBUNTU_CODENAME")" stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

   sudo apt update && sudo apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
   ```

2. Instalar o Portainer via Docker

   ```bash
   sudo docker volume create portainer_data

   sudo docker run -d -p 8000:8000 -p 9443:9443 --name portainer --restart=always -v /var/run/docker.sock:/var/run/docker.sock -v portainer_data:/data portainer/portainer-ce:latest
   ```

   1. Abra um terminal e rode

      ```bash
      sudo docker logs portainer
      ```

      No meio da saída gerada vai aparecer um *setup token.* Copie o código hash ao lado dele para colarmos na próxima etapa.

   2. Acesse o endereço *https://localhost:9443*

      Se o navegador reclamar sobre segurança, ignore e siga adiante.

   3. Na 1a execução você vai cadastrar a senha do admin, use 123456789012 para não esquecer depois

   4. No campo indicado cole o token que você copiou anteriormente e crie o usuário

   5. Selecione o botão com o desenho da baleia com containers em cima do lado esquerdo

   6. Crie um *Bookmark/Favorito* para este endereço no navegador

3. Instalar o PostgreSQL via Docker

   1. Crie um diretório chamado postgresql (por exemplo dentro de Programas)

      ```bash
      mkdir Programas			→ Se ele não existir!
      cd ~/Programas
      mkdir postgresql
      cd postgresql
      ```

   2. Crie um arquivo chamado *docker-compose.yml* com o seguinte conteúdo:

      ```bash
      xed docker-compose.yml
      ```

      ```yaml
      services:
        postgresql:
          image: postgres:18
          container_name: postgresql
          restart: always
          environment:
            POSTGRES_USER: postgres
            POSTGRES_PASSWORD: 12345
            POSTGRES_INITDB_ARGS: "--locale-provider=icu --icu-locale=pt-BR"
          ports:
            - "5432:5432"
          volumes:
            - postgresql_data:/var/lib/postgresql
          healthcheck:
            test: ["CMD-SHELL", "pg_isready -d postgres -U postgres"]
            interval: 30s
            timeout: 5s
            retries: 3

      volumes:
        postgresql_data:
      ```

   3. Criar o container do PostgreSQL

      ```bash
      sudo docker compose up -d
      ```

4. Instalar o *pgAdmin4* como aplicação desktop

   ```bash
   curl -fsS [https://www.pgadmin.org/static/packages_pgadmin_org.pub](https://www.pgadmin.org/static/packages_pgadmin_org.pub) | sudo gpg --dearmor -o /usr/share/keyrings/packages-pgadmin-org.gpg

   sudo sh -c 'echo "deb [signed-by=/usr/share/keyrings/packages-pgadmin-org.gpg] [https://ftp.postgresql.org/pub/pgadmin/pgadmin4/apt/noble](https://ftp.postgresql.org/pub/pgadmin/pgadmin4/apt/noble) pgadmin4 main" > /etc/apt/sources.list.d/pgadmin4.list'

   sudo apt update && sudo apt install -y pgadmin4-desktop
   ```

   1. Abra o *pgAdmin4*

   2. Adicione o servidor do PostgreSQL clicando em Add Server:

      *General → Name:* PostgreSQL Container  
      *Connection → Host name/address:* localhost  
      *Connection → Username:* postgres  
      *Connection → Password:* 12345

## **PostgreSQL**

Um computador pode ter um ou mais clusters  
Um servidor de banco de dados é um cluster  
Um cluster tem catalogs (Catalog = Database)  
Catalogs tem *schemas* (Schema = namespace de tables e fronteira de segurança)  
Schemas tem *tabelas (tables)*  
Tabelas tem *linhas*  
Linhas tem *valores*, definidos por colunas

```text
Cluster PostgreSQL 16.2 (instalação via container Docker)
  armazem → catalog (database)
    inventario → schema
      produto → tabela
      … outras tabelas
    contabilidade → schema
      livro_razao → table
      … outras tabelas
    public → schema
  vendas → catalog (database)
    pessoal → schema
      … outras tabelas
    contabilidade → schema
      livro_razao → table
      … outras tabelas
    public → schema
```

armazem.inventario.produto

Tabelas criadas no schema public podem ser acessadas diretamente

armazem.public.tabela → armazem.tabela