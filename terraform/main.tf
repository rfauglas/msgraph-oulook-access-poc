# ---------------------------------------------------------------------------
# Retrieve the Microsoft Graph service principal that exists in every tenant
# ---------------------------------------------------------------------------
data "azuread_application_published_app_ids" "well_known" {}

data "azuread_service_principal" "msgraph" {
  client_id = data.azuread_application_published_app_ids.well_known.result["MicrosoftGraph"]
}

# ---------------------------------------------------------------------------
# App registration
# ---------------------------------------------------------------------------
resource "azuread_application" "this" {
  display_name = var.app_display_name

  # Application (not delegated) permissions — required for app-only access
  required_resource_access {
    resource_app_id = data.azuread_application_published_app_ids.well_known.result["MicrosoftGraph"]

    # Mail.Read — read mail in all mailboxes (restricted below via policy)
    resource_access {
      id   = "810c84a8-4a9e-49e6-bf7d-12d183f40d01" # Mail.Read (Application)
      type = "Role"
    }
  }
}

# ---------------------------------------------------------------------------
# Service principal for the app
# ---------------------------------------------------------------------------
resource "azuread_service_principal" "this" {
  client_id = azuread_application.this.client_id
}

# ---------------------------------------------------------------------------
# Client secret
# ---------------------------------------------------------------------------
resource "azuread_application_password" "this" {
  application_id = azuread_application.this.id
  display_name   = "spring-app-secret"
  end_date       = "2026-12-31T00:00:00Z"
}

# ---------------------------------------------------------------------------
# Grant admin consent for the Mail.Read application role
# ---------------------------------------------------------------------------
resource "azuread_app_role_assignment" "mail_read" {
  app_role_id         = "810c84a8-4a9e-49e6-bf7d-12d183f40d01" # Mail.Read
  principal_object_id = azuread_service_principal.this.object_id
  resource_object_id  = data.azuread_service_principal.msgraph.object_id
}

# ---------------------------------------------------------------------------
# Exchange Online – restrict access to a single mailbox
#
# Terraform does not have a native resource for Exchange Online
# ApplicationAccessPolicy. Run the following PowerShell commands once, using
# the Exchange Online PowerShell module (Connect-ExchangeOnline), to scope
# the app to only the mailbox defined in var.mailbox_user_upn:
#
#   $mailGroup = New-DistributionGroup `
#       -Name "MsgraphOutlookReaders" `
#       -Type "Security"
#
#   Add-DistributionGroupMember `
#       -Identity "MsgraphOutlookReaders" `
#       -Member "<var.mailbox_user_upn>"
#
#   New-ApplicationAccessPolicy `
#       -AppId "<azuread_application.this.client_id>" `
#       -PolicyScopeGroupId "MsgraphOutlookReaders" `
#       -AccessRight RestrictAccess `
#       -Description "Restrict msgraph-outlook-reader to a single mailbox"
# ---------------------------------------------------------------------------
