variable "tenant_id" {
  description = "Azure AD tenant ID"
  type        = string
  default     = "43ee4df6-1544-49f5-a37f-2e18b59b2859"
}

variable "app_display_name" {
  description = "Display name for the app registration"
  type        = string
  default     = "msgraph-outlook-reader"
}

variable "mailbox_user_upn" {
  description = "UPN of the Exchange Online mailbox the app is allowed to access (used for ApplicationAccessPolicy)"
  type        = string
  default     = "dev-rf@teemant.io"
}
