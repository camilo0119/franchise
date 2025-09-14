#!/bin/bash
# terraform/info.sh - Script para obtener información de la infraestructura

set -e

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Función para logging
log() {
    echo -e "${BLUE}[$(date +'%Y-%m-%d %H:%M:%S')]${NC} $1"
}

error() {
    echo -e "${RED}[ERROR]${NC} $1" >&2
}

success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

# Función para verificar prerrequisitos
check_prerequisites() {
    # Verificar que Terraform esté instalado
    if ! command -v terraform &> /dev/null; then
        error "Terraform no está instalado"
        exit 1
    fi
    
    # Verificar que jq esté instalado
    if ! command -v jq &> /dev/null; then
        error "jq no está instalado"
        exit 1
    fi
}

# Función para mostrar información general
show_general_info() {
    echo "=========================================="
    echo "  INFORMACIÓN GENERAL"
    echo "=========================================="
    echo ""
    
    terraform output -json | jq -r '
        "Proyecto: " + .project_name.value,
        "Ambiente: " + .environment.value,
        "Región AWS: " + .aws_region.value,
        "Workspace: " + .terraform_workspace.value
    '
    echo ""
}

# Función para mostrar información de la base de datos
show_database_info() {
    echo "=========================================="
    echo "  INFORMACIÓN DE LA BASE DE DATOS"
    echo "=========================================="
    echo ""
    
    terraform output -json | jq -r '
        "Endpoint: " + .rds_endpoint.value,
        "Puerto: " + (.rds_port.value | tostring),
        "Base de Datos: " + .rds_database_name.value,
        "Usuario: " + .rds_username.value,
        "Clase de Instancia: " + .rds_instance_class.value,
        "Versión MySQL: " + .rds_engine_version.value,
        "Almacenamiento: " + (.rds_allocated_storage.value | tostring) + " GB",
        "Almacenamiento Máximo: " + (.rds_max_allocated_storage.value | tostring) + " GB",
        "Retención de Backups: " + (.rds_backup_retention_period.value | tostring) + " días",
        "Ventana de Backup: " + .rds_backup_window.value,
        "Ventana de Mantenimiento: " + .rds_maintenance_window.value,
        "Performance Insights: " + (.rds_performance_insights_enabled.value | if . then "Habilitado" else "Deshabilitado" end),
        "Protección de Eliminación: " + (.rds_deletion_protection.value | if . then "Habilitada" else "Deshabilitada" end)
    '
    echo ""
}

# Función para mostrar información de red
show_network_info() {
    echo "=========================================="
    echo "  INFORMACIÓN DE RED"
    echo "=========================================="
    echo ""
    
    terraform output -json | jq -r '
        "VPC ID: " + .vpc_id.value,
        "CIDR Block: " + .vpc_cidr_block.value,
        "Zonas de Disponibilidad: " + (.availability_zones.value | join(", ")),
        "Subnets Privadas: " + (.private_subnets.value | join(", ")),
        "Subnets Públicas: " + (.public_subnets.value | join(", ")),
        "Internet Gateway: " + .internet_gateway_id.value,
        "NAT Gateways: " + (.nat_gateway_ids.value | join(", "))
    '
    echo ""
}

# Función para mostrar información de seguridad
show_security_info() {
    echo "=========================================="
    echo "  INFORMACIÓN DE SEGURIDAD"
    echo "=========================================="
    echo ""
    
    terraform output -json | jq -r '
        "Security Group RDS: " + .rds_security_group_id.value,
        "Subnet Group: " + .rds_subnet_group_name.value,
        "Parameter Group: " + .rds_parameter_group_name.value
    '
    echo ""
}

# Función para mostrar información de monitoreo
show_monitoring_info() {
    echo "=========================================="
    echo "  INFORMACIÓN DE MONITOREO"
    echo "=========================================="
    echo ""
    
    terraform output -json | jq -r '
        "Log Group: " + .cloudwatch_log_group_name.value,
        "Retención de Logs: 30 días",
        "SNS Topic: " + .sns_topic_arn.value,
        "Alarma CPU: " + .cloudwatch_alarm_cpu_arn.value,
        "Alarma Conexiones: " + .cloudwatch_alarm_connections_arn.value
    '
    echo ""
}

# Función para mostrar variables de entorno
show_environment_variables() {
    echo "=========================================="
    echo "  VARIABLES DE ENTORNO PARA LA APLICACIÓN"
    echo "=========================================="
    echo ""
    
    terraform output -json | jq -r '
        "DB_ENDPOINT=" + .rds_endpoint.value,
        "DB_PORT=" + (.rds_port.value | tostring),
        "DB_NAME=" + .rds_database_name.value,
        "DB_USERNAME=" + .rds_username.value,
        "DB_PASSWORD=<CONFIGURAR_MANUALLY>"
    '
    echo ""
}

# Función para mostrar string de conexión
show_connection_string() {
    echo "=========================================="
    echo "  STRING DE CONEXIÓN JDBC"
    echo "=========================================="
    echo ""
    
    terraform output -json | jq -r '.connection_string.value'
    echo ""
}

# Función para mostrar estado de recursos
show_resource_status() {
    echo "=========================================="
    echo "  ESTADO DE RECURSOS"
    echo "=========================================="
    echo ""
    
    terraform show -json | jq -r '
        .values.root_module.resources[] | 
        select(.type != null) | 
        "\(.type): \(.name) - \(.values.id // "N/A")"
    ' | sort
    echo ""
}

# Función para mostrar costos estimados
show_cost_estimate() {
    echo "=========================================="
    echo "  ESTIMACIÓN DE COSTOS (MENSUAL)"
    echo "=========================================="
    echo ""
    
    echo "RDS db.t3.micro: ~$15-20"
    echo "VPC NAT Gateway: ~$45"
    echo "Storage (20GB): ~$2"
    echo "CloudWatch Logs: ~$1-3"
    echo "SNS: ~$0.50"
    echo ""
    echo "Total estimado: ~$65-70/mes"
    echo ""
    echo "Nota: Los costos pueden variar según el uso real"
    echo ""
}

# Función principal
main() {
    echo "=========================================="
    echo "  INFORMACIÓN DE INFRAESTRUCTURA TERRAFORM"
    echo "=========================================="
    echo ""
    
    # Verificar argumentos
    if [ "$1" = "--help" ] || [ "$1" = "-h" ]; then
        echo "Uso: $0 [opciones]"
        echo ""
        echo "Opciones:"
        echo "  --help, -h     Mostrar esta ayuda"
        echo "  --database     Solo información de base de datos"
        echo "  --network      Solo información de red"
        echo "  --security     Solo información de seguridad"
        echo "  --monitoring   Solo información de monitoreo"
        echo "  --env          Solo variables de entorno"
        echo "  --connection   Solo string de conexión"
        echo "  --status       Solo estado de recursos"
        echo "  --costs        Solo estimación de costos"
        echo ""
        exit 0
    fi
    
    # Verificar prerrequisitos
    check_prerequisites
    
    # Mostrar información según el argumento
    case "$1" in
        "--database")
            show_database_info
            ;;
        "--network")
            show_network_info
            ;;
        "--security")
            show_security_info
            ;;
        "--monitoring")
            show_monitoring_info
            ;;
        "--env")
            show_environment_variables
            ;;
        "--connection")
            show_connection_string
            ;;
        "--status")
            show_resource_status
            ;;
        "--costs")
            show_cost_estimate
            ;;
        *)
            show_general_info
            show_database_info
            show_network_info
            show_security_info
            show_monitoring_info
            show_environment_variables
            show_connection_string
            show_cost_estimate
            ;;
    esac
    
    success "Información mostrada correctamente"
}

# Ejecutar función principal
main "$@"
