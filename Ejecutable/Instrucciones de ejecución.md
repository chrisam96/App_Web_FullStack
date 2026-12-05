## Instrucciones de ejecución

<p>Para ejecutar esta aplicación MVC necesita:</p>

- JDK o JRE del `Java 17`
- Cargar las propiedades del archivo env.properties / env.yaml

Posterior a tener esos requisitos desde el **`CMD, PowerShell o Consola de su Sistema Opertaivo`** con Java instalado debe ejecutar la siguiente linea:

``` sh
java -jar backend-usuario-1.jar --spring.config.additional-location=file:./env.properties
```

Si no se cuenta con un archivo `.properties`/`.yaml` sino con un `.env` entonces solo se tiene que añadir ``[.properties]`` al final de la ruta en el comando para que Spring Boot entienda la sintaxis **CLAVE=VALOR** del archivo ``.env``: 

``` sh
java -jar <app-name>.jar --spring.config.import=file:./<archivo>.env[.properties]
``` 

Ejemplo:

``` sh
java -jar backend-usuario-1.jar --spring.config.import=file:./config.env[.properties]
```

O si simplemente se llama ".env":

``` sh
java -jar backend-usuario-1.jar --spring.config.import=file:./.env[.properties]
``` 