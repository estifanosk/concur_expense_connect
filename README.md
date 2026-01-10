# Concur Expense Connect

A Dropwizard-based REST service that integrates Google Drive with Concur expense management. Users can authenticate with their Google account, and the service automatically creates a `concur_expense` folder in their Google Drive and monitors it for file changes.

## Features

- OAuth 2.0 authentication with Google
- Automatic folder creation in Google Drive
- Real-time file change notifications via webhooks
- MongoDB persistence for user credentials and tokens

## Tech Stack

- **Framework:** Dropwizard 0.6.2
- **Database:** MongoDB (via MongoJack)
- **APIs:** Google Drive API v2, Google OAuth 2.0
- **Server:** Embedded Jetty with HTTPS (port 8443)

## Prerequisites

- Java 8+
- Maven
- MongoDB
- Google Cloud Console project with Drive API enabled

## Configuration

### Environment Variables

```bash
export GOOGLE_CLIENT_ID="your-client-id"
export GOOGLE_CLIENT_SECRET="your-client-secret"
export KEYSTORE_PASSWORD="your-keystore-password"
```

### config.yml

```yaml
mongohost: localhost
mongoport: 27017
mongodb: mydb

server:
  applicationConnectors:
    - type: https
      port: 8443
      keyStorePath: keystore.jks
      keyStorePassword: ${KEYSTORE_PASSWORD}
      validateCerts: false
```

## Build

```bash
mvn clean package
```

## Run

```bash
java -jar target/concur_expense_connect-0.0.1-SNAPSHOT.jar server config.yml
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/connect` | Initiates OAuth flow with Google |
| GET | `/drivecallback` | OAuth callback - exchanges code for tokens |
| POST | `/drive-notification` | Webhook for Google Drive file changes |

## How It Works

1. User visits `/connect`
2. Service creates a user record and redirects to Google OAuth consent
3. User grants permissions
4. Google redirects to `/drivecallback` with authorization code
5. Service exchanges code for access/refresh tokens
6. Service creates `concur_expense` folder in user's Google Drive
7. Service subscribes to file change notifications
8. File changes trigger webhooks to `/drive-notification`

## License

MIT
