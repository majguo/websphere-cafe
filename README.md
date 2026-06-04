# WebSphere Cafe — GWT + J2EE + EAR sample

A small CRUD sample designed to exhibit the **canonical "legacy WebSphere
traditional" source profile**:

| Aspect | This project |
|---|---|
| Client | **GWT 2.8.2** (Java compiled to JavaScript) |
| Client ↔ Server protocol | **GWT-RPC** (`text/x-gwt-rpc` POST) |
| Server-side framework | **Java EE 7** (`@Stateless` EJB, JPA, container-managed transactions) |
| Packaging | **EAR** (EJB JAR + WAR) |
| Target runtime | **WebSphere Application Server traditional V9.0** (JDK 8, `javax.*`) |

It is intentionally written to match the source side of a typical
"GWT + J2EE on WebSphere traditional → Spring + REST/SPA on Tomcat"
modernization scenario.

## Module layout

```
websphere-cafe/                          (pom)
├── websphere-cafe-ejb/                  (ejb)
│   └── cafe.ejb.CafeServiceBean         @Stateless, @PersistenceContext
│       cafe.model.entity.Coffee         JPA @Entity
│       META-INF/persistence.xml         JTA, jdbc/WebSphereCafeDB
│
├── websphere-cafe-web/                  (war)
│   ├── cafe/Cafe.gwt.xml                GWT module descriptor
│   ├── cafe.client.Cafe                 EntryPoint
│   ├── cafe.client.CafeService(Async)   @RemoteServiceRelativePath("cafe")
│   ├── cafe.shared.CoffeeDTO            GWT-serializable DTO
│   ├── cafe.server.CafeServiceImpl      extends RemoteServiceServlet, @EJB
│   └── webapp/Cafe.html, web.xml, ibm-web-ext.xml
│
└── websphere-cafe-ear/                  (ear)
    └── META-INF/application.xml         + ibm-application-bnd.xml
```

## Runtime URL plan

| Resource | URL on WAS |
|---|---|
| Host page | `https://<host>:9443/websphere-cafe/Cafe.html` |
| GWT bootstrap | `…/websphere-cafe/cafe/cafe.nocache.js` |
| GWT-RPC endpoint | `…/websphere-cafe/cafe/cafe`  (POST, `Content-Type: text/x-gwt-rpc`) |

Computed as:
`<context-root from application.xml>` + `<module rename-to>` + `@RemoteServiceRelativePath("cafe")`.

## Prerequisites

* **JDK 8** (`maven.compiler.source/target = 1.8`).
* **Maven 3.5+**.
* **WebSphere Application Server traditional V9.0** with a JTA-enabled JDBC
  data source registered at JNDI name `jdbc/WebSphereCafeDB`.

## Build

```pwsh
mvn clean package
```

The deployable EAR is produced at:

```
websphere-cafe-ear/target/websphere-cafe.ear
```

It contains:

```
websphere-cafe.ear
├── META-INF/application.xml
├── websphere-cafe-ejb.jar      (the @Stateless bean + JPA entity)
└── websphere-cafe-web.war      (the GWT compiled JS + RemoteServiceServlet)
```

## Deploy to WebSphere traditional V9.0

1. In the WAS admin console, create a JDBC provider + data source bound to
   JNDI name `jdbc/WebSphereCafeDB` (Derby, DB2, Oracle, or any RDBMS your
   instance has drivers for).
2. **Applications → New Application → New Enterprise Application** and
   upload `websphere-cafe-ear/target/websphere-cafe.ear`.
3. Accept defaults; ensure the context root resolves to `/websphere-cafe`.
4. Start the application and open
   `https://<host>:9443/websphere-cafe/Cafe.html`.

## Verifying GWT-RPC end-to-end

Open the browser DevTools → **Network** tab → click any action in the UI.
You should see:

```
POST  /websphere-cafe/cafe/cafe
Content-Type: text/x-gwt-rpc; charset=utf-8
→ 200 OK
   //OK[...,...,...]
```

That round-trip proves: GWT client → `RemoteServiceServlet` →
`@EJB CafeServiceLocal` → JPA `EntityManager` → JTA-managed DB transaction,
all hosted by WebSphere traditional.

## Why this shape?

This repository is a fixture for migration tooling that discovers and
rearchitects legacy WebSphere applications. It deliberately exhibits every
key marker such tooling looks for:

* `*.gwt.xml` module descriptor under `src/main/java`.
* A `RemoteService` + `RemoteServiceAsync` interface pair with
  `@RemoteServiceRelativePath`.
* `RemoteServiceServlet` subclass mapped via `web.xml` (container-hosted,
  **not** Spring-hosted) — `@EJB` injection works because WebSphere is the
  servlet container.
* `@Stateless` session bean façade with `@PersistenceContext` (container-
  managed `EntityManager`) and `@TransactionAttribute(REQUIRED)`.
* JTA `<jta-data-source>jdbc/WebSphereCafeDB</jta-data-source>`.
* WebSphere-specific descriptors: `ibm-web-ext.xml`, `ibm-application-bnd.xml`.
* EAR packaging with separate EJB JAR and WAR modules listed in
  `application.xml`.

## License

See [LICENSE.md](LICENSE.md).
