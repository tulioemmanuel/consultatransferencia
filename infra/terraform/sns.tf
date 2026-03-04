# ------------------------------------------------------------------------------
# SNS (architecture: Lambda -> SNS for notifications / status updates)
# ------------------------------------------------------------------------------

resource "aws_sns_topic" "notifications" {
  name = "${var.app_name}-${var.environment}-notifications"

  tags = {
    Name = "${var.app_name}-${var.environment}-notifications"
  }
}

resource "aws_sns_topic_subscription" "notifications_email" {
  count     = var.sns_notification_email != "" ? 1 : 0
  topic_arn = aws_sns_topic.notifications.arn
  protocol  = "email"
  endpoint  = var.sns_notification_email
}
