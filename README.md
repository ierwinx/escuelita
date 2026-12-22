# 🏫 Escuelita

![Java](https://img.shields.io/badge/Java-27-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=springboot&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.9-02303A?logo=gradle&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)

Ejemplo de Java y Spring Boot moderno con JDK 27: un pequeño sistema para administrar los alumnos de una escuela. Es un proyecto de aprendizaje, no está pensado para producción.

## ✨ Qué hace

- Alta, edición, eliminación y listado paginado de alumnos, con validación de formularios
- Foto de perfil por alumno (JPG, PNG o WebP, máximo 2 MB)
- Inicio de sesión con usuarios guardados en la base de datos y dos roles
- Exportación de alumnos a CSV y generación de un PDF de ejemplo
- Envío de correos HTML con plantillas de Thymeleaf
- HTTPS con HTTP/2 y redirección automática desde HTTP
- Hilos virtuales activados

## 🚀 Cómo iniciarlo

Necesitas **JDK 27** y **PostgreSQL**. Gradle ya viene incluido (`./gradlew`). Ejecuta todo desde la raíz del proyecto.

### 1. Crear la base de datos (solo la primera vez)

```bash
psql postgres -c "CREATE ROLE curso LOGIN PASSWORD 'curso'"
createdb -O curso curso_java
```

Las tablas las crea Hibernate al arrancar.

### 2. Crear el certificado (solo si no existe `certificados/escuelita.p12`)

```bash
mkdir -p certificados
keytool -genkeypair -alias escuelita -keyalg EC -groupname secp256r1 -validity 365 \
  -dname "CN=localhost" -ext "SAN=dns:localhost,ip:127.0.0.1" \
  -storetype PKCS12 -keystore certificados/escuelita.p12 -storepass cambiame
```

Dura un año. Cuando caduque, borra el archivo y repite este paso.

### 3. Arrancar

```bash
ESCUELITA_CERTIFICADO_CONTRASENA=cambiame ./gradlew bootRun --args='--spring.profiles.active=dev,https'
```

Abre **https://localhost/**. El navegador avisará que el sitio no es seguro porque el certificado es autofirmado; en local puedes continuar.

Los usuarios de prueba se crean en el primer arranque. Están en [`CrearAdministrador.java`](src/main/java/com/ierwinx/escuelita/seguridad/CrearAdministrador.java).

## 🧑‍💻 Arrancar desde VS Code

`.vscode/` no se sube a Git, así que en una copia nueva hay que crear `.vscode/launch.json`:

```json
{
    "configurations": [
        {
            "type": "java",
            "name": "Escuelita",
            "request": "launch",
            "cwd": "${workspaceFolder}",
            "mainClass": "com.ierwinx.escuelita.EscuelitaApplication",
            "projectName": "escuelita",
            "args": "--spring.profiles.active=dev,https",
            "env": {
                "ESCUELITA_CERTIFICADO_CONTRASENA": "cambiame"
            }
        }
    ]
}
```

Después, presiona **F5**.

## 📦 Compilar el JAR y ejecutarlo como app final

### 1. Compilar

```bash
./gradlew clean bootJar
```

El resultado queda en `build/libs/escuelita-0.0.1-SNAPSHOT.jar`. Ya incluye las dependencias y el servidor web, así que para ejecutarlo solo hacen falta Java 27 y PostgreSQL. No lleva dentro el certificado ni las fotos.

### 2. Preparar la carpeta de la app

Puede estar en cualquier lugar, por ejemplo en `~/escuelita-app`:

```bash
mkdir -p ~/escuelita-app/certificados
cp build/libs/escuelita-0.0.1-SNAPSHOT.jar ~/escuelita-app/escuelita.jar
cp certificados/escuelita.p12 ~/escuelita-app/certificados/
```

Si quieres conservar las fotos que ya subiste, copia también `datos/`:

```bash
cp -R datos ~/escuelita-app/
```

### 3. Ejecutar

```bash
cd ~/escuelita-app
ESCUELITA_CERTIFICADO_CONTRASENA=cambiame java -jar escuelita.jar --spring.profiles.active=https
```

Abre **https://localhost/**. Para detenerla, presiona `Ctrl+C`.

Hay que ejecutarla desde su carpeta, porque busca `certificados/` y guarda las fotos en `datos/` a partir de donde se arranca. Usa la misma base de datos que en desarrollo.

Cualquier propiedad se puede cambiar al arrancar sin volver a compilar, por ejemplo `--server.port=8443`.

## ⚙️ Configuración

| Variable de entorno | Para qué sirve | Valor por defecto |
| --- | --- | --- |
| `ESCUELITA_CERTIFICADO_CONTRASENA` | Contraseña del certificado | Ninguno, es obligatoria |
| `AGENDA_BD_CONTRASENA` | Contraseña de la base de datos | `curso` |

| Puerto | Uso |
| --- | --- |
| `443` | La aplicación, por HTTPS |
| `8080` | Solo redirige a HTTPS (con el perfil `https`) |
| `5432` | PostgreSQL |
| `1025` | Servidor SMTP de pruebas, necesario solo para enviar correos |

Lo demás está en [`application.properties`](src/main/resources/application.properties), incluido un ejemplo para enviar correos con Gmail. Las fotos se guardan en `datos/<id del alumno>/`.

## 🔐 Roles

| Acción | `USUARIO` | `ADMIN` |
| --- | :---: | :---: |
| Ver la lista de alumnos y sus fotos | ✅ | ✅ |
| Agregar, editar y eliminar alumnos | ❌ | ✅ |
| Exportar a CSV y PDF | ❌ | ✅ |
| Enviar el correo de felicitación (`/email/felicitar`) | ❌ | ✅ |

## 🧪 Pruebas

Necesitan la base de datos encendida:

```bash
ESCUELITA_CERTIFICADO_CONTRASENA=cambiame ./gradlew test
```

## 🩹 Si no arranca

| Mensaje | Solución |
| --- | --- |
| `Could not resolve placeholder 'ESCUELITA_CERTIFICADO_CONTRASENA'` | Falta la variable de entorno con la contraseña del certificado |
| `Port 443 was already in use` | La app ya está corriendo en otra terminal o en VS Code |
| `Connection to localhost:5432 refused` | PostgreSQL está apagado |
| No encuentra `certificados/escuelita.p12` | Estás arrancando desde otra carpeta, o falta crear o copiar el certificado |

## 📁 Estructura

```text
src/main/java/com/ierwinx/escuelita/
├── configs/        Seguridad y redirección a HTTPS
├── controllers/    Rutas web
├── entities/       Tablas de la base de datos
├── models/         Datos y validaciones de los formularios
├── repositories/   Consultas con Spring Data JPA
├── seguridad/      Creación de los usuarios de prueba
└── services/       Lógica: alumnos, fotos, correos y exportaciones
src/main/resources/
├── static/         JavaScript e imágenes
└── templates/      Vistas y correos en Thymeleaf
```
