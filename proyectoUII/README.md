# Proyecto UII

Aplicación web de catálogo desarrollada con Jakarta Faces y CDI. Es la migración de un proyecto JSF de 2012 a Jakarta EE, preparada para compilarse como un archivo WAR y desplegarse en Eclipse GlassFish 8.

## Requisitos

- JDK 21 (requerido por GlassFish 8).
- Apache Maven 3.8 o superior.
- Eclipse GlassFish 8.
- PostgreSQL 14 o superior, accesible en `localhost:5432`.

La aplicación se compila con `--release 17`, por lo que su bytecode es compatible con Java 17; GlassFish 8, sin embargo, se ejecuta con JDK 21 o superior.

## Base de datos

La configuración actual de la aplicación se encuentra en `src/java/modelo/AccesoDatos.java`:

| Parámetro  | Valor                                  |
| ---------- | -------------------------------------- |
| URL        | `jdbc:postgresql://localhost/tiendasw` |
| Usuario    | `usrtiendasw`                          |
| Contraseña | `usrtiendasw`                          |

Crear la base de datos y ejecutar los scripts desde la raíz de este módulo:

```bash
sudo -u postgres createdb tiendasw
sudo -u postgres psql -d tiendasw -f ../script/creacion.sql
PGPASSWORD=usrtiendasw psql -h localhost -U usrtiendasw -d tiendasw -f ../script/llenado.sql
```

> Los valores de conexión se mantienen para respetar el comportamiento del proyecto original. Para un entorno real deben sustituirse por un `DataSource` de GlassFish y credenciales externas al código.

## Compilación

Desde el directorio que contiene este README:

```bash
mvn clean package
```

El archivo generado es:

```text
target/proyecto-uii-2.0.0.war
```

## Despliegue en GlassFish 8

Definir la ruta de instalación de GlassFish y desplegar el WAR:

```bash
$GLASSFISH_HOME/bin/asadmin start-domain
$GLASSFISH_HOME/bin/asadmin deploy --force /proyecto-uii/target/proyecto-uii-2.0.0.war
```

Abrir la aplicación en:

```text
http://localhost:8080/proyecto-uii/
```

Para retirarla del servidor:

```bash
$GLASSFISH_HOME/bin/asadmin undeploy proyecto-uii
```

## Credenciales de prueba

El script de carga crea una cuenta de administrador:

| Usuario | Contraseña | Rol           |
| ------- | ---------- | ------------- |
| `admin` | `123456`   | Administrador |

La cuenta permite iniciar sesión y realizar las operaciones de alta, modificación y baja lógica de artículos. El catálogo puede consultarse sin iniciar sesión.

## Funcionalidad implementada

Además de conservar el catálogo y la administración de artículos, la lista del catálogo incorpora:

- Búsqueda por clave, nombre, marca o tipo.
- Paginación de cinco artículos por página.

La lógica se encuentra en `src/java/modelo/jbs/ConsultaArticulos.java` y su interfaz en `web/consultarCatalogo.xhtml`.

## Tecnologías

- Java 17 (compilación) / Java 21 (ejecución de GlassFish 8)
- Jakarta EE 10 API
- Jakarta Faces y CDI
- PostgreSQL JDBC 42.7.5
- Maven WAR Plugin
