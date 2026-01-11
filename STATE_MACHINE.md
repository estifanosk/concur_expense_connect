# State Machine Diagram

This document describes the state machines and component interactions in the Concur Expense Connect service.

## Application State Machine

```mermaid
stateDiagram-v2
    [*] --> Idle: Application Start

    state "Application Lifecycle" as AppLifecycle {
        Idle --> Initializing: ConnectService.run()
        Initializing --> MongoConnected: MongoDB initialized
        MongoConnected --> ResourcesRegistered: JAX-RS resources registered
        ResourcesRegistered --> Running: Server started (port 8443)
        Running --> Shutdown: Application stop
        Shutdown --> [*]
    }
```

## OAuth Authentication Flow

```mermaid
stateDiagram-v2
    [*] --> UserVisitsConnect: GET /connect
    UserVisitsConnect --> UserCreated: Create User in MongoDB
    UserCreated --> RedirectToGoogle: DriveAuth.newAuthUrl()
    RedirectToGoogle --> AwaitingAuthorization: User at Google consent
    AwaitingAuthorization --> CallbackReceived: GET /drivecallback?code=X
    CallbackReceived --> TokensExchanged: DriveAuth.retrieve()
    TokensExchanged --> UserUpdated: Store tokens in MongoDB
    UserUpdated --> FolderCreated: Create concur_expense folder
    FolderCreated --> WatchSetup: DriveService.watchFile()
    WatchSetup --> Authenticated: User ready
    Authenticated --> [*]
```

## File Notification Flow

```mermaid
stateDiagram-v2
    [*] --> Monitoring: Webhook registered
    Monitoring --> ChangeDetected: Google Drive change
    ChangeDetected --> NotificationReceived: POST /drive-notification
    NotificationReceived --> ChangeLogged: Log FileChange
    ChangeLogged --> Monitoring: Return 200 OK
```

## User States

```mermaid
stateDiagram-v2
    [*] --> New: Created at /connect
    New --> Pending: Awaiting OAuth
    Pending --> Active: OAuth complete + folder created
    Active --> Watching: File watch enabled
```

## Component Interaction Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           ConnectService (Main)                              │
│                                                                              │
│  ┌──────────────────┐    ┌──────────────────┐    ┌───────────────────────┐  │
│  │ ConnectConfig    │    │  MongoManaged    │    │   MongoHealthCheck    │  │
│  │ (config.yml)     │    │  (lifecycle)     │    │   (health endpoint)   │  │
│  └──────────────────┘    └────────┬─────────┘    └───────────────────────┘  │
└──────────────────────────────────┼──────────────────────────────────────────┘
                                   │
                                   ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│                              MongoDB                                          │
│                    ┌─────────────┬─────────────┐                             │
│                    │   users     │    blogs    │                             │
│                    └─────────────┴─────────────┘                             │
└──────────────────────────────────────────────────────────────────────────────┘
                                   ▲
         ┌─────────────────────────┼─────────────────────────┐
         │                         │                         │
┌────────┴────────┐    ┌──────────┴──────────┐    ┌─────────┴─────────┐
│ ConnectResource │    │   DriveResource     │    │  BlogResource     │
│   GET /connect  │    │ GET /drivecallback  │    │  GET/POST /blogs  │
└────────┬────────┘    └──────────┬──────────┘    └───────────────────┘
         │                        │
         │                        │
         ▼                        ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                              DriveAuth                                       │
│     ┌─────────────┐       ┌───────────┐       ┌───────────────────┐         │
│     │newAuthUrl() │       │retrieve() │       │   getUserInfo()   │         │
│     └─────────────┘       └───────────┘       └───────────────────┘         │
└─────────────────────────────────────────────────────────────────────────────┘
         │                        │
         ▼                        ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                         Google OAuth 2.0                                     │
│                    accounts.google.com/o/oauth2                              │
└─────────────────────────────────────────────────────────────────────────────┘
                                  │
                                  ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                            DriveService                                      │
│            ┌──────────────┐            ┌─────────────────────┐              │
│            │buildService()│            │    watchFile()      │              │
│            └──────────────┘            └─────────────────────┘              │
└─────────────────────────────────────────────────────────────────────────────┘
         │                        │
         ▼                        ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                         Google Drive API v2                                  │
│               (folders, files, change notifications)                         │
└────────────────────────────────┬────────────────────────────────────────────┘
                                 │
                                 │ webhook
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                        NotificationResource                                  │
│                      POST /drive-notification                                │
│                                                                              │
│                          FileChange model                                    │
└─────────────────────────────────────────────────────────────────────────────┘
```

## Key State Transitions

| From State | Event | To State | Component |
|------------|-------|----------|-----------|
| Idle | User visits `/connect` | UserCreated | ConnectResource |
| UserCreated | Redirect | AwaitingAuth | DriveAuth |
| AwaitingAuth | OAuth callback | TokensExchanged | DriveResource |
| TokensExchanged | Folder created | Watching | DriveService |
| Monitoring | File change | NotificationReceived | NotificationResource |

## Components Summary

| Component | Responsibility |
|-----------|----------------|
| **ConnectService** | Main Dropwizard application bootstrap |
| **ConnectConfiguration** | Configuration management (MongoDB, server settings) |
| **DriveAuth** | OAuth 2.0 authentication with Google |
| **DriveService** | Google Drive API interactions and file watching |
| **ConnectResource** | Initiates OAuth flow (`/connect`) |
| **DriveResource** | OAuth callback handler (`/drivecallback`) |
| **NotificationResource** | Webhook endpoint for file changes |
| **MongoManaged** | MongoDB connection lifecycle |
| **MongoHealthCheck** | Health check for MongoDB connectivity |
