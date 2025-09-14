# terraform/outputs.tf

output "rds_endpoint" {
  description = "RDS instance endpoint"
  value       = aws_db_instance.main.endpoint
  sensitive   = false
}

output "rds_port" {
  description = "RDS instance port"
  value       = aws_db_instance.main.port
}

output "rds_username" {
  description = "RDS instance username"
  value       = aws_db_instance.main.username
  sensitive   = false
}

output "rds_database_name" {
  description = "RDS database name"
  value       = aws_db_instance.main.db_name
}

output "rds_instance_id" {
  description = "RDS instance identifier"
  value       = aws_db_instance.main.identifier
}

output "rds_engine_version" {
  description = "RDS MySQL engine version"
  value       = aws_db_instance.main.engine_version
}

output "rds_instance_class" {
  description = "RDS instance class"
  value       = aws_db_instance.main.instance_class
}

output "rds_allocated_storage" {
  description = "RDS allocated storage in GB"
  value       = aws_db_instance.main.allocated_storage
}

output "rds_max_allocated_storage" {
  description = "RDS maximum allocated storage in GB"
  value       = aws_db_instance.main.max_allocated_storage
}

output "rds_backup_retention_period" {
  description = "RDS backup retention period in days"
  value       = aws_db_instance.main.backup_retention_period
}

output "rds_backup_window" {
  description = "RDS backup window"
  value       = aws_db_instance.main.backup_window
}

output "rds_maintenance_window" {
  description = "RDS maintenance window"
  value       = aws_db_instance.main.maintenance_window
}

output "rds_performance_insights_enabled" {
  description = "Whether Performance Insights is enabled"
  value       = aws_db_instance.main.performance_insights_enabled
}

output "rds_monitoring_interval" {
  description = "RDS monitoring interval in seconds"
  value       = aws_db_instance.main.monitoring_interval
}

output "rds_deletion_protection" {
  description = "Whether deletion protection is enabled"
  value       = aws_db_instance.main.deletion_protection
}

output "rds_skip_final_snapshot" {
  description = "Whether to skip final snapshot on deletion"
  value       = aws_db_instance.main.skip_final_snapshot
}

output "vpc_id" {
  description = "VPC ID"
  value       = module.vpc.vpc_id
}

output "vpc_cidr_block" {
  description = "VPC CIDR block"
  value       = module.vpc.vpc_cidr_block
}

output "private_subnets" {
  description = "Private subnet IDs"
  value       = module.vpc.private_subnets
}

output "public_subnets" {
  description = "Public subnet IDs"
  value       = module.vpc.public_subnets
}

output "availability_zones" {
  description = "Availability zones used"
  value       = module.vpc.azs
}

output "nat_gateway_ids" {
  description = "NAT Gateway IDs"
  value       = module.vpc.natgw_ids
}

output "internet_gateway_id" {
  description = "Internet Gateway ID"
  value       = module.vpc.igw_id
}

output "rds_security_group_id" {
  description = "RDS security group ID"
  value       = aws_security_group.rds_sg.id
}

output "rds_subnet_group_name" {
  description = "RDS subnet group name"
  value       = aws_db_subnet_group.main.name
}

output "rds_parameter_group_name" {
  description = "RDS parameter group name"
  value       = aws_db_parameter_group.main.name
}

output "cloudwatch_log_group_name" {
  description = "CloudWatch log group name for MySQL logs"
  value       = aws_cloudwatch_log_group.mysql_logs.name
}

output "cloudwatch_log_group_arn" {
  description = "CloudWatch log group ARN for MySQL logs"
  value       = aws_cloudwatch_log_group.mysql_logs.arn
}

output "sns_topic_arn" {
  description = "SNS topic ARN for alerts"
  value       = aws_sns_topic.alerts.arn
}

output "cloudwatch_alarm_cpu_arn" {
  description = "CloudWatch CPU alarm ARN"
  value       = aws_cloudwatch_metric_alarm.database_cpu.arn
}

output "cloudwatch_alarm_connections_arn" {
  description = "CloudWatch connections alarm ARN"
  value       = aws_cloudwatch_metric_alarm.database_connections.arn
}

output "connection_string" {
  description = "JDBC connection string for the application"
  value       = "jdbc:mysql://${aws_db_instance.main.endpoint}:${aws_db_instance.main.port}/${aws_db_instance.main.db_name}?useSSL=true&serverTimezone=UTC"
  sensitive   = false
}

output "environment_variables" {
  description = "Environment variables for the application"
  value = {
    DB_ENDPOINT = aws_db_instance.main.endpoint
    DB_PORT     = aws_db_instance.main.port
    DB_NAME     = aws_db_instance.main.db_name
    DB_USERNAME = aws_db_instance.main.username
    # DB_PASSWORD should be set separately for security
  }
  sensitive = false
}

output "terraform_workspace" {
  description = "Current Terraform workspace"
  value       = terraform.workspace
}

output "aws_region" {
  description = "AWS region where resources are deployed"
  value       = var.aws_region
}

output "project_name" {
  description = "Project name"
  value       = var.project_name
}

output "environment" {
  description = "Environment name"
  value       = var.environment
}
