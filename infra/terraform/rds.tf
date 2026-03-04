# ------------------------------------------------------------------------------
# RDS MySQL (architecture: ECS -> RDS)
# ------------------------------------------------------------------------------

resource "aws_db_subnet_group" "main" {
  name       = "${var.app_name}-${var.environment}"
  subnet_ids = aws_subnet.private[*].id

  tags = {
    Name = "${var.app_name}-${var.environment}"
  }
}

resource "aws_db_instance" "main" {
  identifier     = "${var.app_name}-${var.environment}"
  engine         = "mysql"
  engine_version = var.rds_engine_version
  instance_class = var.rds_instance_class

  allocated_storage     = var.rds_allocated_storage
  max_allocated_storage = var.rds_max_allocated_storage
  storage_encrypted     = true

  db_name  = replace("${var.app_name}${var.environment}", "-", "")
  username = var.rds_username
  password = var.rds_password

  db_subnet_group_name   = aws_db_subnet_group.main.name
  vpc_security_group_ids = [aws_security_group.rds.id]
  multi_az               = var.rds_multi_az
  publicly_accessible    = false

  backup_retention_period = var.rds_backup_retention_days
  backup_window          = "03:00-04:00"
  maintenance_window     = "mon:04:00-mon:05:00"

  deletion_protection = var.rds_deletion_protection

  tags = {
    Name = "${var.app_name}-${var.environment}"
  }
}

# Placeholder for Secrets Manager (optional: store RDS creds here and reference in ECS)
resource "aws_secretsmanager_secret" "rds_credentials" {
  name        = "${var.app_name}/${var.environment}/rds"
  description = "RDS credentials for ECS"

  tags = {
    Name = "${var.app_name}-${var.environment}-rds"
  }
}

resource "aws_secretsmanager_secret_version" "rds_credentials" {
  secret_id = aws_secretsmanager_secret.rds_credentials.id
  secret_string = jsonencode({
    username = aws_db_instance.main.username
    password = var.rds_password
  })
}
