# ------------------------------------------------------------------------------
# Security groups (architecture: NLB, ECS, RDS, Lambda)
# ------------------------------------------------------------------------------

# NLB: accept traffic from API Gateway / internet
resource "aws_security_group" "nlb" {
  name        = "${var.app_name}-${var.environment}-nlb"
  description = "Allow traffic to NLB"
  vpc_id      = aws_vpc.main.id

  ingress {
    description = "HTTP from anywhere (API Gateway or direct)"
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  ingress {
    description = "HTTPS"
    from_port   = 443
    to_port     = 443
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.app_name}-${var.environment}-nlb"
  }
}

# ECS: accept from NLB only; egress to RDS, SQS, internet (BACEN, Datadog)
resource "aws_security_group" "ecs" {
  name        = "${var.app_name}-${var.environment}-ecs"
  description = "ECS tasks"
  vpc_id      = aws_vpc.main.id

  ingress {
    description = "From NLB / VPC"
    from_port   = var.app_port
    to_port     = var.app_port
    protocol    = "tcp"
    cidr_blocks = [var.vpc_cidr]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.app_name}-${var.environment}-ecs"
  }
}

# RDS: accept only from ECS
resource "aws_security_group" "rds" {
  name        = "${var.app_name}-${var.environment}-rds"
  description = "RDS MySQL"
  vpc_id      = aws_vpc.main.id

  ingress {
    description     = "MySQL from ECS"
    from_port       = 3306
    to_port         = 3306
    protocol        = "tcp"
    security_groups = [aws_security_group.ecs.id]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.app_name}-${var.environment}-rds"
  }
}
