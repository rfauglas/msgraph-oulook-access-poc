# msgraph-outlook-access

Spring Boot application that reads messages from an Exchange Online mailbox using the Microsoft Graph API (app-only / client credentials flow).

## Prerequisites

- Java 17+
- Maven 3.9+
- Terraform 1.6+
- An Azure AD tenant with Exchange Online
- [Exchange Online PowerShell module](https://learn.microsoft.com/en-us/powershell/exchange/exchange-online-powershell) (for mailbox restriction)

---

## Setup

### 1. Provision the Azure AD app with Terraform

```bash
cd terraform
terraform init

terraform apply \
  -var="tenant_id=<your-tenant-id>" \
  -var="mailbox_user_upn=user@yourdomain.com"
```

This creates:
- An app registration with the `Mail.Read` application permission
- A service principal
- A client secret
- Admin consent granted automatically

Retrieve the generated secret:

```bash
terraform output -raw client_secret
```

### 2. Restrict access to a single mailbox (Exchange Online)

Terraform cannot manage Exchange Online `ApplicationAccessPolicy`. Run these PowerShell commands once:

```powershell
Connect-ExchangeOnline

$mailGroup = New-DistributionGroup `
    -Name "MsgraphOutlookReaders" `
    -Type "Security"

Add-DistributionGroupMember `
    -Identity "MsgraphOutlookReaders" `
    -Member "user@yourdomain.com"

New-ApplicationAccessPolicy `
    -AppId "<client_id from terraform output>" `
    -PolicyScopeGroupId "MsgraphOutlookReaders" `
    -AccessRight RestrictAccess `
    -Description "Restrict msgraph-outlook-reader to a single mailbox"
```

### 3. Configure environment variables

```bash
cp .env.example .env
```

Edit `.env` and fill in the values:

```env
AZURE_TENANT_ID=<your-tenant-id>
AZURE_CLIENT_ID=<client_id from terraform output>
AZURE_CLIENT_SECRET=<client_secret from terraform output>
MAILBOX_USER_ID=user@yourdomain.com
```

### 4. Run the application

```bash
./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

---

## API

### List messages

```
GET /api/mail/messages?top=25&skip=0
```

| Parameter | Default | Description                     |
|-----------|---------|---------------------------------|
| `top`     | 25      | Number of messages to return    |
| `skip`    | 0       | Number of messages to skip      |

Messages are ordered by `receivedDateTime` descending.

```bash
curl http://localhost:8080/api/mail/messages
curl "http://localhost:8080/api/mail/messages?top=10&skip=20"
```

### Get a single message

```
GET /api/mail/messages/{messageId}
```

```bash
curl http://localhost:8080/api/mail/messages/<messageId>
```

---

## Project structure

```
├── .env.example
├── pom.xml
├── src/main/
│   ├── java/com/example/msoutlook/
│   │   ├── MsOutlookApplication.java
│   │   ├── config/GraphClientConfig.java   # builds GraphServiceClient
│   │   ├── service/MailService.java        # calls Graph API
│   │   ├── controller/MailController.java  # REST endpoints
│   │   └── dto/MailMessageDto.java
│   └── resources/application.properties
└── terraform/
    ├── providers.tf
    ├── variables.tf
    ├── main.tf
    └── outputs.tf
```
