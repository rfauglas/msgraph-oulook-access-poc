terraform {
  required_version = ">= 1.6"

  required_providers {
    azuread = {
      source  = "hashicorp/azuread"
      version = "~> 2.47"
    }
  }
}

# Authenticate via environment variables:
#   ARM_TENANT_ID, ARM_CLIENT_ID, ARM_CLIENT_SECRET
# or via Azure CLI (az login).
provider "azuread" {
  tenant_id = var.tenant_id
}
