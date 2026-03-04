# ------------------------------------------------------------------------------
# SQS queue for processamento/reprocessamento (architecture: ECS -> SQS -> Lambda)
# ------------------------------------------------------------------------------

resource "aws_sqs_queue" "processamento" {
  name                       = "${var.app_name}-${var.environment}-processamento"
  visibility_timeout_seconds  = 300
  message_retention_seconds  = 1209600 # 14 days
  receive_wait_time_seconds  = 20
  delay_seconds              = 0

  tags = {
    Name = "${var.app_name}-${var.environment}-processamento"
  }
}

resource "aws_sqs_queue" "processamento_dlq" {
  name = "${var.app_name}-${var.environment}-processamento-dlq"

  tags = {
    Name = "${var.app_name}-${var.environment}-processamento-dlq"
  }
}

resource "aws_sqs_queue_redrive_policy" "processamento" {
  queue_url = aws_sqs_queue.processamento.id
  redrive_policy = jsonencode({
    deadLetterTargetArn = aws_sqs_queue.processamento_dlq.arn
    maxReceiveCount     = 3
  })
}
