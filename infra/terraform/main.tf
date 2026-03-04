# ------------------------------------------------------------------------------
# Architecture (see repository root architecture.PNG):
# - API Gateway -> Network Load Balancer -> ECS Service (Auto Scaling, sidecar)
# - ECS -> RDS MySQL; ECS -> SQS (processamento/reprocessamento)
# - EventBridge Scheduler -> Lambda (process SQS, call BACEN API)
# - Lambda -> SNS (notifications / status updates)
# - Sidecar on ECS for logging (Datadog / Logging API)
# ------------------------------------------------------------------------------

terraform {
  required_version = ">= 1.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = var.aws_region
}
