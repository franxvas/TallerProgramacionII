# Ferreteria OpenXava

Aplicacion empresarial para gestion de ferreteria construida con Java, OpenXava, JPA/Hibernate, Maven, PostgreSQL y Apache Tomcat.

## Modulos

- Dashboard: indicadores de productos, clientes, proveedores, ventas/compras del dia y alertas de inventario.
- Catalogos: productos, categorias y marcas.
- Comercial: clientes y ventas.
- Compras: proveedores y compras.
- Inventario: stock actual, stock minimo, productos agotados y bajo stock.
- Administracion: empleados.

## Base de datos PostgreSQL

Crear la base de datos antes de desplegar:

```sql
CREATE DATABASE ferreteriadb ENCODING 'UTF8';
```

El datasource esta en `src/main/webapp/META-INF/context.xml`:

```xml
<Resource name="jdbc/ferreteriaDS"
          username="postgres"
          password="postgres"
          driverClassName="org.postgresql.Driver"
          url="jdbc:postgresql://localhost:5432/ferreteriadb"/>
```

En produccion cambia usuario, clave y URL por valores reales. Hibernate esta configurado con `javax.persistence.schema-generation.database.action=update`, por lo que crea/actualiza tablas automaticamente al iniciar.

## Compilacion

```bash
mvn clean package
```

El artefacto generado queda en:

```text
target/ferreteria.war
```

## Despliegue en Tomcat

1. Copiar el driver PostgreSQL a Tomcat:

```bash
cp ~/.m2/repository/org/postgresql/postgresql/42.7.11/postgresql-42.7.11.jar "$CATALINA_HOME/lib/"
```

2. Copiar el WAR:

```bash
cp target/ferreteria.war "$CATALINA_HOME/webapps/"
```

3. Iniciar Tomcat:

```bash
"$CATALINA_HOME/bin/startup.sh"
```

4. Abrir:

```text
http://localhost:8080/ferreteria
```

Usuario inicial de OpenXava/NaviOX:

```text
admin / admin
```

## Simulacion: driver JDBC eliminado

Para reproducir el fallo pedido:

```bash
mv "$CATALINA_HOME/lib/postgresql-42.7.11.jar" /tmp/postgresql-42.7.11.jar.bak
"$CATALINA_HOME/bin/shutdown.sh"
"$CATALINA_HOME/bin/startup.sh"
```

Error esperado:

```text
java.sql.SQLException: Cannot load JDBC driver class 'org.postgresql.Driver'
Caused by: java.lang.ClassNotFoundException: org.postgresql.Driver
```

Causa: el pool JNDI de Tomcat intenta crear `jdbc/ferreteriaDS`, pero el driver no esta en el classpath comun de Tomcat.

Solucion:

```bash
mv /tmp/postgresql-42.7.11.jar.bak "$CATALINA_HOME/lib/postgresql-42.7.11.jar"
"$CATALINA_HOME/bin/shutdown.sh"
"$CATALINA_HOME/bin/startup.sh"
```

Luego volver a entrar a `http://localhost:8080/ferreteria` y probar CRUD de catalogos, compras y ventas.

## Nota de verificacion local

En esta maquina el arranque embebido de OpenXava inicio Tomcat correctamente en `http://localhost:8080/ferreteria`, pero PostgreSQL no estaba escuchando en `localhost:5432`. El error capturado fue `org.postgresql.util.PSQLException: Connection to localhost:5432 refused`, que se resuelve iniciando PostgreSQL y creando `ferreteriadb`.
