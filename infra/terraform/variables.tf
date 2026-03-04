# ------------------------------------------------------------------------------
# Variables (aligned with architecture.PNG)
# ------------------------------------------------------------------------------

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

variable "aws_region" {
  description = "AWS region"
  type        = string
  default     = "us-east-1"
}

# VPC
variable "vpc_cidr" {
  description = "CIDR for VPC"
  type        = string
  default     = "10.0.0.0/16"
}

variable "availability_zones" {
  description = "Availability zones for subnets (e.g. [\"us-east-1a\", \"us-east-1b\"])"
  type        = list(string)
  default     = ["us-east-1a", "us-east-1b"]
}

# App / NLB
variable "app_port" {
  description = "Application container port"
  type        = number
  default     = 8080
}

variable "nlb_https_certificate_arn" {
  description = "ACM certificate ARN for NLB HTTPS (optional)"
  type        = string
  default     = ""
}

# ECS
variable "app_image_tag" {
  description = "Docker image tag for ECS task"
  type        = string
  default     = "latest"
}

variable "sidecar_image" {
  description = "Sidecar image for logging/observability (e.g. Datadog, Fluent Bit)"
  type        = string
  default     = "amazon/aws-for-fluent-bit:latest"
}

variable "ecs_task_cpu" {
  description = "ECS task CPU units"
  type        = number
  default     = 256
}

variable "ecs_task_memory" {
  description = "ECS task memory (MB)"
  type        = number
  default     = 512
}

variable "ecs_desired_count" {
  description = "ECS service desired count"
  type        = number
  default     = 1
}

variable "ecs_autoscale_min" {
  description = "ECS Auto Scaling minimum capacity"
  type        = number
  default     = 1
}

variable "ecs_autoscale_max" {
  description = "ECS Auto Scaling maximum capacity"
  type        = number
  default     = 4
}

# Application config (passed to ECS)
variable "account_max_daily_transfer_value" {
  description = "Max daily transfer value (app config)"
  type        = number
  default     = 1000
}

variable "bacen_max_retries" {
  description = "BACEN API max retries (app config)"
  type        = number
  default     = 3
}

# Logs
variable "log_retention_days" {
  description = "CloudWatch log retention (days)"
  type        = number
  default     = 14
}

# RDS
variable "rds_engine_version" {
  description = "MySQL engine version"
  type        = string
  default     = "8.0"
}

variable "rds_instance_class" {
  description = "RDS instance class"
  type        = string
  default     = "db.t3.micro"
}

variable "rds_allocated_storage" {
  description = "RDS allocated storage (GB)"
  type        = number
  default     = 20
}

variable "rds_max_allocated_storage" {
  description = "RDS max allocated storage for autoscaling (GB)"
  type        = number
  default     = 100
}

variable "rds_username" {
  description = "RDS master username"
  type        = string
  sensitive   = true
}

variable "rds_password" {
  description = "RDS master password"
  type        = string
  sensitive   = true
}

variable "rds_multi_az" {
  description = "RDS Multi-AZ deployment"
  type        = bool
  default     = false
}

variable "rds_backup_retention_days" {
  description = "RDS backup retention (days)"
  type        = number
  default     = 7
}

variable "rds_deletion_protection" {
  description = "RDS deletion protection"
  type        = bool
  default     = false
}

# Lambda / BACEN
variable "bacen_api_url" {
  description = "BACEN API base URL (for Lambda)"
  type        = string
  default     = "https://api.bacen.gov.br"
}

variable "scheduler_cron_expression" {
  description = "EventBridge schedule for processamento (cron)"
  type        = string
  default     = "rate(5 minutes)"
}

# SNS
variable "sns_notification_email" {
  description = "Email for SNS notifications (optional)"
  type        = string
  default     = ""
}
