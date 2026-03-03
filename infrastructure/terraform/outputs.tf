# Add outputs as you define resources.
# Example: ECR repository URL, load balancer URL, etc.

output "app_name" {
  description = "Application name"
  value       = var.app_name
}
