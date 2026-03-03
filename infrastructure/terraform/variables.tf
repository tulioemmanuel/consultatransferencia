# Application
variable "app_name" {
  description = "Application name"
  type        = string
  default     = "consultatransferencia"
}

variable "environment" {
  description = "Environment (e.g. dev, staging, prod)"
  type        = string
  default     = "dev"
}

# Example: add variables for your cloud provider (region, profile, etc.)
