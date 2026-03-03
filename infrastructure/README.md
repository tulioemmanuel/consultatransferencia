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

Terraform files are in `terraform/`. Initialize and plan from that directory:

```bash
cd infrastructure/terraform
terraform init
terraform plan
```

Uncomment and configure the provider in `main.tf` (e.g. AWS), then add your resources.
