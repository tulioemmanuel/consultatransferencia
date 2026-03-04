# Infrastructure

## Docker

The Java application lives in `app/`. Build and run from the **project root**:

```bash
# Build image
docker build -f infrastructure/Dockerfile -t consultatransferencia:latest .

# Run container (port 8080)
docker run -p 8080:8080 consultatransferencia:latest
```

Optional environment variables (e.g. for Spring):

```bash
docker run -p 8080:8080 \
  -e "SPRING_PROFILES_ACTIVE=prod" \
  -e "ACCOUNT_API_MAX_DAILY_TRANSFER_VALUE=5000" \
  consultatransferencia:latest
```

## Terraform

Terraform in `terraform/` implements the architecture in the repository root **architecture.PNG**:

| Component | Terraform | Role |
|----------|-----------|------|
| API Gateway | `api_gateway.tf` | Entry point → VPC Link → NLB |
| Network Load Balancer | `nlb.tf` | Forwards to ECS |
| ECS (Fargate) + sidecar | `ecs.tf`, `ecr.tf` | App containers + logging sidecar; Auto Scaling |
| RDS MySQL | `rds.tf` | Database for ECS |
| SQS | `sqs.tf` | Processamento/reprocessamento queue |
| Lambda | `lambda.tf` | Consumes SQS, calls BACEN API, publishes to SNS |
| EventBridge | `eventbridge.tf` | Scheduler for periodic processing |
| SNS | `sns.tf` | Notifications / status updates |
| VPC, subnets, SGs | `vpc.tf`, `security_groups.tf` | Networking |
| IAM | `iam.tf` | Roles for ECS, Lambda |

**Usage**

```bash
cd infra/terraform
cp terraform.tfvars.example terraform.tfvars   # set rds_username, rds_password
terraform init
terraform plan
terraform apply
```
