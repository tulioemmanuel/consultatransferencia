# Terraform – architecture from `architecture.PNG`

This directory describes the AWS architecture shown in the repository root **[architecture.PNG](../../architecture.PNG)**.

## Diagram summary

- **API Gateway** → **Network Load Balancer** → **ECS Service** (Fargate, Auto Scaling, sidecar for logging/Datadog).
- **ECS** → **RDS MySQL**; **ECS** → **SQS** (processamento/reprocessamento).
- **EventBridge Scheduler** → **Lambda** (processes SQS, calls BACEN API, publishes to **SNS**).
- **SNS** for notifications / status updates.

## Files

| File | Contents |
|------|----------|
| `main.tf` | Provider, architecture comment |
| `vpc.tf` | VPC, public/private subnets, NAT, route tables |
| `security_groups.tf` | NLB, ECS, RDS, VPC Link SGs |
| `api_gateway.tf` | HTTP API, VPC Link, routes to NLB |
| `nlb.tf` | Network Load Balancer, target group, listeners |
| `ecs.tf` | ECS cluster, task definition (app + sidecar), service, Auto Scaling |
| `ecr.tf` | ECR repository for app image |
| `rds.tf` | RDS MySQL, subnet group, Secrets Manager placeholder |
| `sqs.tf` | SQS queue + DLQ for processamento/reprocessamento |
| `lambda.tf` | Lambda (SQS consumer, BACEN, SNS publisher) |
| `eventbridge.tf` | EventBridge rule (schedule) for processamento |
| `sns.tf` | SNS topic and optional email subscription |
| `iam.tf` | ECS execution/task roles, Lambda role |
| `variables.tf` | Input variables |
| `outputs.tf` | API URL, NLB DNS, ECS, RDS, SQS, SNS, ECR |
| `terraform.tfvars.example` | Example tfvars (copy to `terraform.tfvars`) |

## Required variables

- `rds_username` – RDS master user (no default).
- `rds_password` – RDS master password (no default).

Copy `terraform.tfvars.example` to `terraform.tfvars`, set these, then run `terraform init` and `terraform plan`.
