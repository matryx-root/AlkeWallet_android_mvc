# AlkeWallet MVC JSP

Proyecto desarrollado para la evaluacion del Modulo 5: Arquitectura y ciclo de vida de componentes Android.

Aunque el modulo trabaja conceptos de arquitectura, el enunciado del ABP solicita una version web de Alke Wallet usando Java Web, patron MVC y vistas JSP.

## Que Hace La Aplicacion

AlkeWallet MVC es una billetera digital web que permite administrar fondos en pesos chilenos desde una interfaz simple.

Funcionalidades principales:

- Login de usuario.
- Logout con cierre de sesion.
- Visualizacion del saldo disponible.
- Deposito de fondos.
- Retiro de fondos.
- Validacion de montos positivos.
- Bloqueo de retiros superiores al saldo disponible.
- Historial de movimientos.
- Persistencia de usuarios, cuentas y transacciones en MySQL.

## Tecnologias Utilizadas

- Java 17.
- Maven.
- Jakarta Servlet 6.
- JSP.
- JSTL.
- Patron MVC.
- MySQL.
- JDBC.
- Apache Tomcat 10+.
- Jetty Maven Plugin para ejecucion local.
- HTML5.
- CSS3.
- JUnit 5.
- Eclipse IDE for Enterprise Java and Web Developers.

## Arquitectura Del Proyecto

El proyecto esta organizado con el patron MVC.

```text
JSP Views
   |
Servlet Controllers
   |
WalletService
   |
WalletRepository
   |
MySQL
```

Responsabilidades principales:

- `model`: clases del dominio, como usuario, cuenta y transaccion.
- `web`: controladores Servlet que reciben las peticiones HTTP.
- `service`: reglas de negocio de la wallet.
- `repository`: acceso a datos usando JDBC.
- `WEB-INF/views`: pantallas JSP.
- `assets/css`: estilos visuales.
- `database/schema.sql`: script para crear la base de datos.

## Estructura Principal

```text
AlkeWallet_android_mvc
|
|-- database
|   |-- schema.sql
|
|-- src
|   |-- main
|   |   |-- java
|   |   |   |-- cl/alkewallet/config
|   |   |   |-- cl/alkewallet/model
|   |   |   |-- cl/alkewallet/repository
|   |   |   |-- cl/alkewallet/service
|   |   |   |-- cl/alkewallet/web
|   |   |
|   |   |-- webapp
|   |       |-- assets/css
|   |       |-- WEB-INF/views
|   |       |-- WEB-INF/web.xml
|   |       |-- index.jsp
|   |
|   |-- test
|
|-- pom.xml
|-- README.md
|-- AlkeWallet MVC Jetty.launch
```

## Requisitos Previos

Antes de ejecutar el proyecto se necesita:

- JDK 17 o superior.
- Maven instalado.
- Eclipse IDE for Enterprise Java and Web Developers.
- MySQL Server activo.
- MySQL Workbench para ejecutar el script de base de datos.
- Apache Tomcat 10 o superior si se quiere probar el despliegue formal con WAR.

## Base De Datos MySQL

La aplicacion usa persistencia real en MySQL mediante JDBC.

Base de datos:

```text
WalletRepository
```

En MySQL Workbench puede aparecer como:

```text
walletrepository
```

Esto es normal en Windows/MySQL.

Tablas principales:

```text
usuario
cuenta
transaccion
```

Relaciones:

- Un usuario tiene una cuenta.
- Una cuenta tiene muchas transacciones.
- Cada transaccion pertenece a una cuenta.

Script de creacion:

```text
C:\Dev\New project\AlkeWallet_android_mvc\database\schema.sql
```

### Crear La Base Desde MySQL Workbench

1. Abrir MySQL Workbench.
2. Abrir el archivo `database/schema.sql`.
3. Seleccionar todo el contenido.
4. Ejecutar el script completo.
5. Verificar que aparezca la base `WalletRepository` o `walletrepository`.
6. Verificar que existan las tablas `usuario`, `cuenta` y `transaccion`.

### Crear La Base Desde Consola

Desde la carpeta del proyecto:

```powershell
cd "C:\Dev\New project\AlkeWallet_android_mvc"
mysql -u root -p < database/schema.sql
```

## Configuracion De Conexion

La configuracion por defecto esta pensada para entorno local.

Valores por defecto:

```text
URL: jdbc:mysql://127.0.0.1:3306/WalletRepository
Usuario: wallet_app
Password: wallet_app_2026
```

Tambien se puede cambiar usando variables de entorno:

```text
ALKEWALLET_DB_URL
ALKEWALLET_DB_USER
ALKEWALLET_DB_PASSWORD
```

O usando propiedades del sistema Java:

```text
alkewallet.db.url
alkewallet.db.user
alkewallet.db.password
```

## Usuarios Demo

El script crea usuarios de prueba para ingresar rapidamente.

| Usuario | Correo | Password |
|---|---|---|
| Valentina Alvarez | valentina@alke.cl | 123456 |
| Javier Perez | javier@alke.cl | 123456 |
| Antonio Banderas | antonio@alke.cl | 123456 |

## Como Ejecutar El Proyecto

El proyecto no se ejecuta desde un archivo `main`. Es una aplicacion web Java, por lo tanto debe correr dentro de un servidor web como Jetty o Tomcat.

Existen 3 formas recomendadas de ejecucion.

## Forma 1: Eclipse Con Maven Y Jetty Desde `pom.xml`

Esta es la forma mas facil para trabajar durante el desarrollo.

Pasos:

1. Abrir Eclipse.
2. Usar como workspace:

```text
C:\Dev\New project
```

3. Abrir el proyecto:

```text
AlkeWallet_android_mvc
```

4. Click derecho sobre:

```text
pom.xml
```

5. Seleccionar:

```text
Run As > Maven build...
```

6. En `Goals` colocar:

```powershell
-Djetty.http.port=8081 org.eclipse.jetty.ee10:jetty-ee10-maven-plugin:12.0.16:run
```

7. Presionar `Run`.
8. Abrir en el navegador:

```text
http://localhost:8081/login
```

Esta forma es recomendable para probar cambios rapidamente desde Eclipse.

## Forma 2: Eclipse Con El Archivo `AlkeWallet MVC Jetty.launch`

Esta forma es similar a la anterior, pero ya viene configurada.

Pasos:

1. Abrir Eclipse.
2. Abrir el proyecto `AlkeWallet_android_mvc`.
3. Buscar el archivo:

```text
AlkeWallet MVC Jetty.launch
```

4. Click derecho sobre el archivo.
5. Ejecutar con `Run As`.
6. Abrir en el navegador:

```text
http://localhost:8081/login
```

Esta es la opcion mas comoda dentro de Eclipse porque evita escribir manualmente el comando de Maven.

## Forma 3: Generar WAR Y Ejecutar En Apache Tomcat 10

Esta es la forma mas formal de ejecucion y es recomendable para validar el entregable antes de subirlo o presentarlo.

### 3.1 Generar El Archivo WAR

Desde PowerShell:

```powershell
cd "C:\Dev\New project\AlkeWallet_android_mvc"
mvn -DskipTests package
```

Esto genera:

```text
C:\Dev\New project\AlkeWallet_android_mvc\target\alkewallet-mvc.war
```

Se recomienda usar `-DskipTests` para generar el WAR sin reiniciar datos demo de la base.

Si se desea compilar y ejecutar pruebas:

```powershell
mvn clean test package
```

Importante: las pruebas pueden reiniciar datos de demostracion en MySQL.

### 3.2 Instalar O Usar Tomcat 10

El proyecto usa Jakarta Servlet, por eso debe ejecutarse con Tomcat 10 o superior.

Ruta recomendada:

```text
C:\Dev\apache-tomcat-10.1.55
```

Tambien puede usarse otra carpeta de Tomcat 10, por ejemplo:

```text
C:\Dev\apache-tomcat-10
```

### 3.3 Copiar El WAR A Tomcat

Copiar este archivo:

```text
C:\Dev\New project\AlkeWallet_android_mvc\target\alkewallet-mvc.war
```

Dentro de:

```text
C:\Dev\apache-tomcat-10.1.55\webapps
```

Tomcat desplegara automaticamente la aplicacion con el contexto:

```text
alkewallet-mvc
```

### 3.4 Iniciar Tomcat

Desde PowerShell:

```powershell
cd "C:\Dev\apache-tomcat-10.1.55\bin"
.\startup.bat
```

Luego abrir:

```text
http://localhost:8080/alkewallet-mvc/login
```

Tambien puede abrirse:

```text
http://localhost:8080/alkewallet-mvc/
```

### 3.5 Verificar Que Todo Este Activo

Antes de probar la aplicacion en Tomcat, confirmar:

- MySQL esta iniciado.
- Existe la base `WalletRepository` o `walletrepository`.
- Existen las tablas `usuario`, `cuenta` y `transaccion`.
- El usuario `wallet_app` tiene permisos.
- El WAR esta dentro de la carpeta `webapps`.
- Tomcat esta iniciado correctamente.

### 3.6 Si El Puerto 8080 Esta Ocupado

Editar:

```text
C:\Dev\apache-tomcat-10.1.55\conf\server.xml
```

Buscar:

```xml
<Connector port="8080"
```

Cambiar `8080` por otro puerto, por ejemplo:

```xml
<Connector port="8082"
```

Reiniciar Tomcat y abrir:

```text
http://localhost:8082/alkewallet-mvc/login
```

### 3.7 Revisar Logs De Tomcat

Si ocurre un error, revisar:

```text
C:\Dev\apache-tomcat-10.1.55\logs
```

Archivos utiles:

```text
catalina.log
localhost.log
```

## Pruebas

Para ejecutar las pruebas unitarias:

```powershell
cd "C:\Dev\New project\AlkeWallet_android_mvc"
mvn test
```

Para compilar, probar y generar el WAR:

```powershell
mvn clean test package
```

Nota: las pruebas estan orientadas a validar reglas de negocio como depositos, retiros, montos positivos y saldo insuficiente.

## Rutas De Acceso

Con Jetty:

```text
http://localhost:8081/login
```

Con Tomcat:

```text
http://localhost:8080/alkewallet-mvc/login
```

## Checklist De Entrega

- Proyecto Java Web con Maven.
- Patron MVC aplicado.
- Vistas JSP.
- Controladores Servlet.
- Logica de negocio en servicios.
- Persistencia en MySQL con JDBC.
- Saldo disponible.
- Depositos.
- Retiros.
- Historial de movimientos.
- Validaciones de negocio.
- Pruebas unitarias.
- Archivo WAR generable.
- Compatible con Tomcat 10+.
- Codigo listo para subir a GitHub.

## Entregable

Subir el codigo fuente a GitHub y entregar el enlace del repositorio en Moodle.

Se recomienda no subir la carpeta `target`, porque contiene archivos generados por Maven.
