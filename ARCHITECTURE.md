# GDriveConnect Architecture

Dropwizard REST service integrating Google Drive with Concur expense management via MongoDB.

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           GDRIVECONNECT ARCHITECTURE                            │
│                     (Dropwizard REST Service on HTTPS:8443)                     │
└─────────────────────────────────────────────────────────────────────────────────┘

                                    ┌─────────┐
                                    │  User   │
                                    │ Browser │
                                    └────┬────┘
                                         │
                         ┌───────────────┼───────────────┐
                         │               │               │
                         ▼               ▼               ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                              REST RESOURCES (JAX-RS)                            │
├─────────────────┬──────────────────┬────────────────────┬───────────────────────┤
│  IndexResource  │ ConnectResource  │   DriveResource    │ NotificationResource  │
│     GET /       │   GET /connect   │ GET /drivecallback │POST /drive-notification│
│                 │                  │                    │                       │
│  ┌───────────┐  │ • Create User    │ • Exchange OAuth   │ • Receive webhook     │
│  │ IndexView │  │ • Redirect to    │   code for tokens  │ • Log file changes    │
│  │ (FTL)     │  │   Google OAuth   │ • Create folder    │                       │
│  └───────────┘  │                  │ • Setup watch      │                       │
└─────────────────┴────────┬─────────┴─────────┬──────────┴───────────┬───────────┘
                           │                   │                      │
                           │                   │                      │
┌──────────────────────────┼───────────────────┼──────────────────────┼───────────┐
│                          │    SERVICES       │                      │           │
│    ┌─────────────────────▼──────────┐  ┌─────▼──────────────────────▼─────┐     │
│    │          DriveAuth             │  │          DriveService            │     │
│    │                                │  │                                  │     │
│    │ • newAuthUrl()                 │  │ • buildService()                 │     │
│    │ • exchangeCode()               │  │ • watchFile()                    │     │
│    │ • getCredentials()             │  │                                  │     │
│    │ • retrieve()                   │  │                                  │     │
│    │ • getUserInfo()                │  │                                  │     │
│    │                                │  │                                  │     │
│    │ ENV: GOOGLE_CLIENT_ID          │  │                                  │     │
│    │ ENV: GOOGLE_CLIENT_SECRET      │  │                                  │     │
│    └────────────────┬───────────────┘  └──────────────┬───────────────────┘     │
└─────────────────────┼─────────────────────────────────┼─────────────────────────┘
                      │                                 │
                      ▼                                 ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                              EXTERNAL SERVICES                                  │
│  ┌────────────────────────────────────┐  ┌───────────────────────────────────┐  │
│  │         Google OAuth 2.0           │  │        Google Drive API v2        │  │
│  │                                    │  │                                   │  │
│  │ • accounts.google.com/o/oauth2     │  │ • Create folders                  │  │
│  │ • Authorization code flow          │  │ • File change subscriptions       │  │
│  │ • Scopes: drive.file, email,       │  │ • Webhook notifications           │  │
│  │           profile                  │  │                                   │  │
│  └────────────────────────────────────┘  └───────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────┐
│                              DATA LAYER                                         │
│  ┌─────────────────────────────────────────────────────────────────────────┐    │
│  │                     MongoDB (via MongoJack)                             │    │
│  │  ┌─────────────────────────────────┐  ┌──────────────────────────────┐  │    │
│  │  │         users Collection        │  │      blogs Collection        │  │    │
│  │  │                                 │  │                              │  │    │
│  │  │ • _id (ObjectId)                │  │ • id                         │  │    │
│  │  │ • name                          │  │ • title                      │  │    │
│  │  │ • driveAuthCode                 │  │ • url                        │  │    │
│  │  │ • driveAccessToken              │  │ • publishedOn                │  │    │
│  │  │ • driveRefreshToken             │  │                              │  │    │
│  │  │ • driveResourceId               │  │                              │  │    │
│  │  └─────────────────────────────────┘  └──────────────────────────────┘  │    │
│  └─────────────────────────────────────────────────────────────────────────┘    │
│                                                                                 │
│  ┌────────────────────────┐  ┌─────────────────────────┐                        │
│  │     MongoManaged       │  │    MongoHealthCheck     │                        │
│  │  (Lifecycle mgmt)      │  │   (Health endpoint)     │                        │
│  └────────────────────────┘  └─────────────────────────┘                        │
└─────────────────────────────────────────────────────────────────────────────────┘
```

## OAuth 2.0 Flow

```
┌──────┐         ┌─────────────┐         ┌────────────┐         ┌─────────┐
│ User │         │ /connect    │         │  Google    │         │/callback│
└──┬───┘         └──────┬──────┘         └─────┬──────┘         └────┬────┘
   │   1. Start         │                      │                     │
   │──────────────────▶ │                      │                     │
   │                    │ 2. Create User       │                     │
   │                    │    in MongoDB        │                     │
   │                    │                      │                     │
   │   3. Redirect      │                      │                     │
   │◀──────────────────│                      │                     │
   │                    │                      │                     │
   │   4. OAuth consent │                      │                     │
   │───────────────────────────────────────▶  │                     │
   │                    │                      │                     │
   │   5. Grant access  │                      │                     │
   │◀───────────────────────────────────────  │                     │
   │                    │                      │                     │
   │   6. Redirect with code                   │                     │
   │───────────────────────────────────────────────────────────────▶│
   │                    │                      │  7. Exchange code   │
   │                    │                      │◀────────────────────│
   │                    │                      │  8. Return tokens   │
   │                    │                      │────────────────────▶│
   │                    │                      │                     │
   │                    │                      │  9. Create folder   │
   │                    │                      │◀────────────────────│
   │                    │                      │ 10. Setup webhook   │
   │                    │                      │◀────────────────────│
   │  11. Success       │                      │                     │
   │◀──────────────────────────────────────────────────────────────│
   │                    │                      │                     │
```

## Environment Variables

| Variable | Description |
|----------|-------------|
| `GOOGLE_CLIENT_ID` | Google OAuth 2.0 client ID |
| `GOOGLE_CLIENT_SECRET` | Google OAuth 2.0 client secret |
| `KEYSTORE_PASSWORD` | SSL/TLS keystore password |

## Technology Stack

- **Framework:** Dropwizard 0.6.2
- **Database:** MongoDB (via MongoJack)
- **APIs:** Google Drive API v2, Google OAuth 2.0
- **Server:** Embedded Jetty (HTTPS on port 8443)
- **Templates:** Freemarker
