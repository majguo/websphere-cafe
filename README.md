# WebSphere Cafe — GWT client on Spring 6 + Tomcat 10

A small CRUD sample. The **GWT 2.8.2 client** and its **GWT-RPC wire
contract** are preserved verbatim from the original Java EE / WebSphere
traditional version; the **server side has been rearchitected** off
WebSphere + EJB onto Spring Framework 6 running as a plain WAR on
**standalone Apache Tomcat 10**.

| Aspect | This project |
|---|---|
| Client | **GWT 2.8.2** (Java compiled to JavaScript) |
| Client ↔ Server protocol | **GWT-RPC** (`text/x-gwt-rpc` POST) — unchanged |
| Server-side framework | **Spring Framework 6.1** (no Spring Boot) — Spring-managed `@Service` + JPA |
| Persistence | **Hibernate 6.4** (JPA 3.1) + **HikariCP 5.1** + **IBM DB2 JCC 11.5** |
| Packaging | Single **WAR** |
| Target runtime | **Apache Tomcat 10.1** (Java 17, `jakarta.*` namespace) |

The previous-generation source tree (J2EE 7 `@Stateless` EJB + EAR + WAS
traditional V9.0 + DB2 via JNDI) lives in Git history; see the `gwt`
branch tip before this commit.

## Module layout

```
websphere-cafe/                          (pom)
└── websphere-cafe-web/                  (war, finalName=websphere-cafe)
    ├── cafe/Cafe.gwt.xml                GWT module descriptor       — UNCHANGED
    ├── cafe.client.Cafe                 EntryPoint                  — UNCHANGED
    ├── cafe.client.CafeService(Async)   @RemoteServiceRelativePath  — UNCHANGED
    ├── cafe.shared.CoffeeDTO            GWT-serializable DTO        — UNCHANGED
    ├── cafe.server.CafeServiceImpl      extends RemoteServiceServlet
    │                                    + @Autowired Spring service
    ├── cafe.service.CafeService         @Service @Transactional, JPA EntityManager
    ├── cafe.model.entity.Coffee         JPA @Entity (jakarta.persistence)
    ├── cafe.config.AppConfig            @Configuration: DataSource, EMF, TxManager
    ├── resources/application.properties DB2 connection settings
    └── webapp/WEB-INF/web.xml           web-app 6.0 + ContextLoaderListener
```

## Runtime URL plan

| Resource | URL on Tomcat |
|---|---|
| Host page | `http://<host>:8080/websphere-cafe/Cafe.html` |
| GWT bootstrap | `…/websphere-cafe/cafe/cafe.nocache.js` |
| GWT-RPC endpoint | `…/websphere-cafe/cafe/cafe`  (POST, `Content-Type: text/x-gwt-rpc`) |

Composition rule (unchanged from before): WAR context root `/websphere-cafe`
\+ GWT module `rename-to="cafe"` + `@RemoteServiceRelativePath("cafe")`.

## How the server side wires up

```
HTTP POST /websphere-cafe/cafe/cafe
        │
        ▼
cafe.server.CafeServiceImpl
        ├── extends com.google.gwt.user.server.rpc.jakarta.RemoteServiceServlet
        │       (from org.gwtproject:gwt-servlet-jakarta:2.12.1 — jakarta-namespaced)
        ├── init(ServletConfig): SpringBeanAutowiringSupport.processInjectionBasedOnCurrentContext(this)
        └── @Autowired cafe.service.CafeService
                ├── @Service @Transactional
                ├── @PersistenceContext EntityManager
                ▼
            HikariCP → IBM DB2
```

Spring root context is bootstrapped by `ContextLoaderListener` reading
`cafe.config.AppConfig` (no XML beans, no Spring Boot).

## Prerequisites

* **JDK 17** (`maven.compiler.{source,target}=17`). Verified with Temurin 17.0.16.
* **Maven 3.9+**.
* **Apache Tomcat 10.1.x** for serving (any 10.1.x works; verified on 10.1.34).
* Reachable **IBM DB2** instance (the DB2 JCC driver is bundled in the WAR).

### Install Tomcat 10.1

Pick a version (10.1.34 is the one verified end-to-end here) and drop it
anywhere on disk. Then point `CATALINA_HOME` at the extracted folder.

```pwsh
# PowerShell
$ver = "10.1.34"
$dest = "$env:USERPROFILE\tools"
New-Item -ItemType Directory -Force -Path $dest | Out-Null
Invoke-WebRequest "https://archive.apache.org/dist/tomcat/tomcat-10/v$ver/bin/apache-tomcat-$ver.zip" `
  -OutFile "$env:TEMP\tomcat-$ver.zip"
Expand-Archive -Force -Path "$env:TEMP\tomcat-$ver.zip" -DestinationPath $dest
$env:CATALINA_HOME = "$dest\apache-tomcat-$ver"
```

```bash
# bash
VER=10.1.34
mkdir -p "$HOME/tools"
curl -fsSL "https://archive.apache.org/dist/tomcat/tomcat-10/v$VER/bin/apache-tomcat-$VER.tar.gz" \
  | tar -xz -C "$HOME/tools"
export CATALINA_HOME="$HOME/tools/apache-tomcat-$VER"
chmod +x "$CATALINA_HOME/bin/"*.sh
```

For a permanent install, copy `apache-tomcat-$VER` under
`C:\Program Files\` (Windows) or `/opt/` (Linux/macOS) and set
`CATALINA_HOME` in your shell profile.

## Configure DB connection

Edit `websphere-cafe-web/src/main/resources/application.properties`:

```properties
db2.url=jdbc:db2://<host>:50000/<dbname>
db2.user=<user>
db2.password=${DB2_PASSWORD:}
db2.driver=com.ibm.db2.jcc.DB2Driver

# Switch to "update" once real creds are in place so Hibernate can
# auto-create the COFFEE table on first request. Default "none" keeps
# startup independent of DB2 reachability (useful while creds are
# still placeholders).
hibernate.hbm2ddl.auto=update
hibernate.show_sql=false
```

`db2.password` resolves the `DB2_PASSWORD` environment variable at
boot — keep the secret out of git and out of the WAR. Export it in the
same shell that starts Tomcat (see [Deploy to Tomcat 10](#deploy-to-tomcat-10)).

The HikariCP pool is configured with `initializationFailTimeout=-1` so
the WAR will start (and serve static GWT assets) even if DB2 is
temporarily unreachable; connection attempts then happen lazily on the
first JPA call.

## Build

```pwsh
mvn -B -ntp clean package
```

Output: `websphere-cafe-web/target/websphere-cafe.war` (≈ 37 MB — includes
compiled GWT permutations, Spring 6, Hibernate, HikariCP, DB2 JCC,
`gwt-servlet-jakarta`).

## Deploy to Tomcat 10

The WAR is deployed via Tomcat's **autoDeploy** mechanism: drop
`websphere-cafe.war` into `$CATALINA_HOME/webapps/` and Tomcat's
`HostConfig` (running because `conf/server.xml` declares
`<Host ... autoDeploy="true">`) expands it into `webapps/websphere-cafe/`
and registers the context. The context path is derived from the file
name minus `.war` — that's where the `/websphere-cafe` URL prefix comes
from. Spring's `ContextLoaderListener` (declared in `web.xml`) then
boots `AppConfig` inside the expanded webapp.

### Required environment

| Variable | Value |
|---|---|
| `JAVA_HOME` | path to JDK 17 (Tomcat 10.1 requires Java 11+; verified with Temurin 17.0.16) |
| `CATALINA_HOME` | path to the unpacked `apache-tomcat-10.1.x` directory |
| `DB2_PASSWORD` | resolved by `application.properties` at boot (see [Configure DB connection](#configure-db-connection)) |

`application.properties` resolves `${DB2_PASSWORD}` from the Tomcat
process environment, so the secret never lands in the WAR or in git.
Export it in the same shell that starts Tomcat.

### Start / deploy

PowerShell (Windows):

```pwsh
$env:JAVA_HOME    = "C:\Program Files\Eclipse Adoptium\jdk-17.0.16.8-hotspot"
$env:CATALINA_HOME = "C:\path\to\apache-tomcat-10.1.34"
$env:DB2_PASSWORD = Read-Host -AsSecureString -Prompt "DB2 password" `
                    | ForEach-Object { [System.Net.NetworkCredential]::new('', $_).Password }

Copy-Item websphere-cafe-web\target\websphere-cafe.war "$env:CATALINA_HOME\webapps\" -Force
& "$env:CATALINA_HOME\bin\catalina.bat" start
```

bash (Linux/macOS):

```bash
export JAVA_HOME=/path/to/jdk-17
export CATALINA_HOME=/path/to/apache-tomcat-10.1.34
read -s -p "DB2 password: " DB2_PASSWORD && export DB2_PASSWORD && echo

cp websphere-cafe-web/target/websphere-cafe.war "$CATALINA_HOME/webapps/"
"$CATALINA_HOME/bin/catalina.sh" start
```

Then open <http://localhost:8080/websphere-cafe/Cafe.html>.

Add `run` instead of `start` to keep Tomcat in the foreground with
stdout/stderr attached to the current shell (Ctrl+C to stop):

```pwsh
& "$env:CATALINA_HOME\bin\catalina.bat" run
```

### Stop

```pwsh
& "$env:CATALINA_HOME\bin\catalina.bat" stop
```

(Linux: `"$CATALINA_HOME/bin/catalina.sh" stop`.) The `stop` command
talks to the shutdown port declared in `conf/server.xml` (`8005` by
default) — make sure the same `CATALINA_HOME` / `CATALINA_BASE` env
vars are set when stopping as when starting, otherwise it can't find
the shutdown port and password.

### Redeploy a new build

Tomcat will pick up a replaced WAR automatically while it's running,
but the safest sequence for a clean redeploy is:

```pwsh
& "$env:CATALINA_HOME\bin\catalina.bat" stop
Remove-Item -Recurse -Force `
  "$env:CATALINA_HOME\webapps\websphere-cafe", `
  "$env:CATALINA_HOME\webapps\websphere-cafe.war" `
  -ErrorAction SilentlyContinue
Copy-Item websphere-cafe-web\target\websphere-cafe.war "$env:CATALINA_HOME\webapps\" -Force
& "$env:CATALINA_HOME\bin\catalina.bat" start
```

To **undeploy**, stop Tomcat, delete both `webapps/websphere-cafe.war`
and the expanded `webapps/websphere-cafe/` directory, then start
Tomcat again.

### Logs

Tomcat writes one log file per category under `$CATALINA_HOME/logs/`:

| File | Use it for |
|---|---|
| `catalina.<date>.log` | server lifecycle, deployment, Spring root context boot, Hibernate banner |
| `localhost.<date>.log` | per-context errors (e.g. listener failures during webapp startup) |
| `localhost_access_log.<date>.txt` | HTTP access log |

A typical successful boot shows `Deploying web application archive
...websphere-cafe.war`, then Spring's `Initializing Spring root
WebApplicationContext`, then Hibernate's `HHH000412: Hibernate ORM
core version 6.4.x`, then `Server startup in [N] milliseconds`.

## Verifying GWT-RPC end-to-end

DevTools → **Network** → click any action in the UI. Expected:

```
POST  /websphere-cafe/cafe/cafe
Content-Type: text/x-gwt-rpc; charset=utf-8
→ 200 OK
   //OK[...,...,...]
```

That round-trip proves the full chain: GWT client → jakarta
`RemoteServiceServlet` → Spring `@Autowired cafe.service.CafeService` →
`@Transactional` JPA `EntityManager` → HikariCP → DB2.

## What changed vs the WebSphere-traditional source

| Concern | Before (WAS trad V9 + EAR) | Now (Tomcat 10 + WAR) |
|---|---|---|
| Java target | 1.8 | 17 |
| Namespace | `javax.*` | `jakarta.*` |
| Packaging | EAR (EJB JAR + WAR) | Single WAR |
| Service bean | `@Stateless` EJB, `@EJB` injection | `@Service @Transactional`, `@Autowired` via `SpringBeanAutowiringSupport` |
| Persistence unit | JTA, `<jta-data-source>jdbc/WebSphereCafeDB</jta-data-source>` | Spring `LocalContainerEntityManagerFactoryBean` over HikariCP, `JpaTransactionManager` |
| GWT servlet | `gwt-user`'s `javax.servlet`-based `RemoteServiceServlet` | `gwt-servlet-jakarta`'s `com.google.gwt.user.server.rpc.jakarta.RemoteServiceServlet` |
| WAS descriptors | `ibm-application-bnd.xml`, `ibm-web-ext.xml` | removed |
| Bootstrap | WAS container lifecycle | `ContextLoaderListener` + `AnnotationConfigWebApplicationContext` over `cafe.config.AppConfig` |
| GWT **client** code | — | **unchanged** (wire contract preserved) |

## License

See [LICENSE.md](LICENSE.md).
