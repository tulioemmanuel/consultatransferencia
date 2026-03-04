# ------------------------------------------------------------------------------
# Network Load Balancer (architecture: API Gateway -> NLB -> ECS)
# ------------------------------------------------------------------------------

resource "aws_lb" "main" {
  name               = "${var.app_name}-${var.environment}-nlb"
  internal           = false
  load_balancer_type = "network"
  subnets            = aws_subnet.public[*].id
  # NLB does not use security groups; subnet NACLs apply

  tags = {
    Name = "${var.app_name}-${var.environment}-nlb"
  }
}

resource "aws_lb_target_group" "ecs" {
  name        = "${var.app_name}-${var.environment}-ecs"
  port        = var.app_port
  protocol    = "TCP"
  vpc_id      = aws_vpc.main.id
  target_type = "ip"

  health_check {
    enabled             = true
    protocol            = "TCP"
    healthy_threshold   = 2
    unhealthy_threshold = 2
    interval            = 30
  }

  tags = {
    Name = "${var.app_name}-${var.environment}-ecs"
  }
}

resource "aws_lb_listener" "http" {
  load_balancer_arn = aws_lb.main.arn
  port              = "80"
  protocol          = "TCP"

  default_action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.ecs.arn
  }
}

resource "aws_lb_listener" "https" {
  count = var.nlb_https_certificate_arn != "" ? 1 : 0

  load_balancer_arn = aws_lb.main.arn
  port              = "443"
  protocol          = "TLS"
  certificate_arn   = var.nlb_https_certificate_arn

  default_action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.ecs.arn
  }
}
