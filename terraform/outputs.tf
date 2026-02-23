output "tenant_id" {
  description = "Azure AD tenant ID"
  value       = var.tenant_id
}

output "client_id" {
  description = "App registration client ID — use as AZURE_CLIENT_ID in .env"
  value       = azuread_application.this.client_id
}

output "client_secret" {
  description = "Client secret value — use as AZURE_CLIENT_SECRET in .env"
  value       = azuread_application_password.this.value
  sensitive   = true
}
