# ------------------------------------------------------------------------------
# Outputs (architecture: API Gateway, NLB, ECS, RDS, SQS, Lambda, SNS)
# ------------------------------------------------------------------------------

output "app_name" {
  description = "Application name"
  value       = var.app_name
}

output "api_gateway_invoke_url" {
  description = "API Gateway default stage invoke URL"
  value       = aws_apigatewayv2_stage.default.invoke_url
}

output "nlb_dns_name" {
  description = "Network Load Balancer DNS name"
  value       = aws_lb.main.dns_name
}

output "ecs_cluster_name" {
  description = "ECS cluster name"
  value       = aws_ecs_cluster.main.name
}

output "ecs_service_name" {
  description = "ECS service name"
  value       = aws_ecs_service.main.name
}

output "rds_endpoint" {
  description = "RDS instance endpoint"
  value      = aws_db_instance.main.endpoint
  sensitive   = true
}

output "sqs_processamento_url" {
  description = "SQS processamento queue URL"
  value       = aws_sqs_queue.processamento.url
}

output "sns_notifications_topic_arn" {
  description = "SNS notifications topic ARN"
  value       = aws_sns_topic.notifications.arn
}

output "ecr_repository_url" {
  description = "ECR repository URL for app image"
  value       = aws_ecr_repository.app.repository_url
}
