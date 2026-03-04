# ------------------------------------------------------------------------------
# API Gateway -> VPC Link -> NLB (architecture: public API -> NLB -> ECS)
# ------------------------------------------------------------------------------

# Security group for VPC Link ENIs (allow egress to NLB / VPC)
resource "aws_security_group" "vpc_link" {
  name        = "${var.app_name}-${var.environment}-vpc-link"
  description = "API Gateway VPC Link"
  vpc_id      = aws_vpc.main.id

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = [var.vpc_cidr]
  }

  tags = {
    Name = "${var.app_name}-${var.environment}-vpc-link"
  }
}

# VPC Link to reach NLB from API Gateway (private integration)
resource "aws_apigatewayv2_vpc_link" "nlb" {
  name               = "${var.app_name}-${var.environment}-nlb"
  security_group_ids  = [aws_security_group.vpc_link.id]
  subnet_ids         = aws_subnet.public[*].id
}

# HTTP API (or use aws_api_gateway_rest_api for REST API)
resource "aws_apigatewayv2_api" "main" {
  name          = "${var.app_name}-${var.environment}"
  protocol_type = "HTTP"
  description   = "API Gateway for ${var.app_name}"

  tags = {
    Name = "${var.app_name}-${var.environment}"
  }
}

resource "aws_apigatewayv2_integration" "nlb" {
  api_id             = aws_apigatewayv2_api.main.id
  integration_type   = "HTTP_PROXY"
  integration_uri    = "http://${aws_lb.main.dns_name}"
  integration_method = "ANY"
  connection_type    = "VPC_LINK"
  connection_id      = aws_apigatewayv2_vpc_link.nlb.id
  payload_format_version = "1.0"
}

resource "aws_apigatewayv2_route" "proxy" {
  api_id    = aws_apigatewayv2_api.main.id
  route_key = "ANY /{proxy+}"
  target    = "integrations/${aws_apigatewayv2_integration.nlb.id}"
}

resource "aws_apigatewayv2_route" "root" {
  api_id    = aws_apigatewayv2_api.main.id
  route_key = "ANY /"
  target    = "integrations/${aws_apigatewayv2_integration.nlb.id}"
}

resource "aws_apigatewayv2_stage" "default" {
  api_id      = aws_apigatewayv2_api.main.id
  name        = "$default"
  auto_deploy = true

  tags = {
    Name = "${var.app_name}-${var.environment}"
  }
}
