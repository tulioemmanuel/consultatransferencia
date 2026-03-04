# ------------------------------------------------------------------------------
# Lambda: (1) Process SQS, call BACEN API, publish to SNS
#         (2) Optional second Lambda for SNS-triggered status updates
# Architecture: Scheduler -> Lambda; Lambda reads SQS, calls BACEN, writes SNS
# ------------------------------------------------------------------------------

resource "aws_cloudwatch_log_group" "lambda_processamento" {
  name             = "/aws/lambda/${var.app_name}-${var.environment}-processamento"
  retention_in_days = var.log_retention_days

  tags = {
    Name = "${var.app_name}-${var.environment}-processamento"
  }
}

# Placeholder Lambda (zip with minimal handler); replace with real deployment artifact
data "archive_file" "lambda_processamento" {
  type        = "zip"
  output_path = "${path.module}/lambda_processamento.zip"

  source {
    content  = <<-EOT
      exports.handler = async (event) => {
        console.log(JSON.stringify(event));
        for (const record of event.Records || []) {
          const body = JSON.parse(record.body || '{}');
          // Call BACEN API, then publish to SNS with result
          console.log('Processed', body);
        }
        return { batchItemFailures: [] };
      };
    EOT
    filename = "index.mjs"
  }
}

resource "aws_lambda_function" "processamento" {
  function_name = "${var.app_name}-${var.environment}-processamento"
  role          = aws_iam_role.lambda_processamento.arn
  handler       = "index.handler"
  runtime       = "nodejs20.x"
  filename      = data.archive_file.lambda_processamento.output_path
  source_code_hash = data.archive_file.lambda_processamento.output_base64sha256

  timeout     = 60
  memory_size = 256

  environment {
    variables = {
      BACEN_API_URL   = var.bacen_api_url
      SNS_TOPIC_ARN   = aws_sns_topic.notifications.arn
    }
  }

  tags = {
    Name = "${var.app_name}-${var.environment}-processamento"
  }
}

# SQS -> Lambda event source (architecture: Lambda processes SQS)
resource "aws_lambda_event_source_mapping" "sqs" {
  event_source_arn = aws_sqs_queue.processamento.arn
  function_name    = aws_lambda_function.processamento.function_name
  batch_size       = 10
}
