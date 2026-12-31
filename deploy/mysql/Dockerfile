FROM mysql:8.0
COPY cate-v112.sql /docker-entrypoint-initdb.d/01-cate.sql
COPY deploy/mysql/02-nickname.sql /docker-entrypoint-initdb.d/02-nickname.sql
