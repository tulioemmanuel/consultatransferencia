# ------------------------------------------------------------------------------
# EventBridge Scheduler (architecture: periodic trigger for Lambda / processing)
# ------------------------------------------------------------------------------

resource "aws_cloudwatch_event_rule" "processamento_schedule" {
  name                = "${var.app_name}-${var.environment}-processamento-schedule"
  description         = "Trigger processamento Lambda periodically"
  schedule_expression = var.scheduler_cron_expression

  tags = {
    Name = "${var.app_name}-${var.environment}-processamento-schedule"
  }
}

# Optional: invoke Lambda on schedule (in addition to SQS event source)
# Uncomment if you want both SQS-driven and schedule-driven processing
# resource "aws_cloudwatch_event_target" "lambda" {
#   rule      = aws_cloudwatch_event_rule.processamento_schedule.name
#   target_id = "ProcessamentoLambda"
#   arn       = aws_lambda_function.processamento.arn
# }
#
# resource "aws_lambda_permission" "eventbridge" {
#   statement_id  = "AllowExecutionFromEventBridge"
#   action        = "lambda:InvokeFunction"
#   function_name = aws_lambda_function.processamento.function_name
#   principal     = "events.amazonaws.com"
#   source_arn    = aws_cloudwatch_event_rule.processamento_schedule.arn
# }
