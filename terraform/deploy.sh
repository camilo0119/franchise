#!/bin/bash
# terraform/deploy.sh - Script de despliegue de infraestructura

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

warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

# Función para verificar prerrequisitos
check_prerequisites() {
    log "Verificando prerrequisitos..."
    
    # Verificar que Terraform esté instalado
    if ! command -v terraform &> /dev/null; then
        error "Terraform no está instalado. Por favor instala Terraform >= 1.0"
        exit 1
    fi
    
    # Verificar versión de Terraform
    terraform_version=$(terraform version -json | jq -r '.terraform_version')
    log "Terraform versión: $terraform_version"
    
    # Verificar que AWS CLI esté instalado
    if ! command -v aws &> /dev/null; then
        error "AWS CLI no está instalado. Por favor instala AWS CLI"
        exit 1
    fi
    
    # Verificar que AWS CLI esté configurado
    if ! aws sts get-caller-identity &> /dev/null; then
        error "AWS CLI no está configurado. Por favor ejecuta 'aws configure'"
        exit 1
    fi
    
    # Verificar que jq esté instalado
    if ! command -v jq &> /dev/null; then
        error "jq no está instalado. Por favor instala jq"
        exit 1
    fi
    
    success "Todos los prerrequisitos están satisfechos"
}

# Función para verificar archivos de configuración
check_config() {
    log "Verificando configuración..."
    
    # Verificar que terraform.tfvars existe
    if [ ! -f "terraform.tfvars" ]; then
        error "terraform.tfvars no existe. Por favor copia terraform.tfvars.example y personaliza los valores"
        exit 1
    fi
    
    # Verificar que la contraseña de la base de datos esté configurada
    if grep -q "your-secure-password-here" terraform.tfvars; then
        error "Por favor cambia la contraseña de la base de datos en terraform.tfvars"
        exit 1
    fi
    
    success "Configuración verificada"
}

# Función para inicializar Terraform
init_terraform() {
    log "Inicializando Terraform..."
    
    terraform init -upgrade
    
    if [ $? -eq 0 ]; then
        success "Terraform inicializado correctamente"
    else
        error "Error al inicializar Terraform"
        exit 1
    fi
}

# Función para validar configuración
validate_terraform() {
    log "Validando configuración de Terraform..."
    
    terraform validate
    
    if [ $? -eq 0 ]; then
        success "Configuración de Terraform válida"
    else
        error "Error en la configuración de Terraform"
        exit 1
    fi
}

# Función para formatear código
format_terraform() {
    log "Formateando código de Terraform..."
    
    terraform fmt -recursive
    
    success "Código formateado"
}

# Función para planificar cambios
plan_terraform() {
    log "Planificando cambios..."
    
    terraform plan -out=tfplan
    
    if [ $? -eq 0 ]; then
        success "Planificación completada"
    else
        error "Error en la planificación"
        exit 1
    fi
}

# Función para aplicar cambios
apply_terraform() {
    log "Aplicando cambios..."
    
    terraform apply tfplan
    
    if [ $? -eq 0 ]; then
        success "Cambios aplicados correctamente"
    else
        error "Error al aplicar cambios"
        exit 1
    fi
}

# Función para mostrar outputs
show_outputs() {
    log "Mostrando información de la infraestructura..."
    
    echo ""
    echo "=========================================="
    echo "  INFORMACIÓN DE LA INFRAESTRUCTURA"
    echo "=========================================="
    echo ""
    
    terraform output -json | jq -r '
        "RDS Endpoint: " + .rds_endpoint.value,
        "RDS Port: " + (.rds_port.value | tostring),
        "Database Name: " + .rds_database_name.value,
        "Username: " + .rds_username.value,
        "Instance Class: " + .rds_instance_class.value,
        "Engine Version: " + .rds_engine_version.value,
        "VPC ID: " + .vpc_id.value,
        "Environment: " + .environment.value,
        "AWS Region: " + .aws_region.value
    '
    
    echo ""
    echo "=========================================="
    echo "  VARIABLES DE ENTORNO PARA LA APLICACIÓN"
    echo "=========================================="
    echo ""
    
    terraform output -json | jq -r '
        "DB_ENDPOINT=" + .rds_endpoint.value,
        "DB_PORT=" + (.rds_port.value | tostring),
        "DB_NAME=" + .rds_database_name.value,
        "DB_USERNAME=" + .rds_username.value
    '
    
    echo ""
    echo "=========================================="
    echo "  STRING DE CONEXIÓN JDBC"
    echo "=========================================="
    echo ""
    
    terraform output -json | jq -r '.connection_string.value'
    
    echo ""
    warning "IMPORTANTE: Configura la variable DB_PASSWORD en tu aplicación con la contraseña de terraform.tfvars"
}

# Función para limpiar archivos temporales
cleanup() {
    log "Limpiando archivos temporales..."
    
    rm -f tfplan
    rm -f .terraform.lock.hcl
    
    success "Limpieza completada"
}

# Función principal
main() {
    echo "=========================================="
    echo "  DESPLIEGUE DE INFRAESTRUCTURA TERRAFORM"
    echo "=========================================="
    echo ""
    
    # Verificar argumentos
    if [ "$1" = "--help" ] || [ "$1" = "-h" ]; then
        echo "Uso: $0 [opciones]"
        echo ""
        echo "Opciones:"
        echo "  --help, -h     Mostrar esta ayuda"
        echo "  --plan-only    Solo planificar, no aplicar"
        echo "  --force        Aplicar sin confirmación"
        echo ""
        exit 0
    fi
    
    # Verificar prerrequisitos
    check_prerequisites
    
    # Verificar configuración
    check_config
    
    # Formatear código
    format_terraform
    
    # Inicializar Terraform
    init_terraform
    
    # Validar configuración
    validate_terraform
    
    # Planificar cambios
    plan_terraform
    
    # Aplicar cambios si no es solo planificación
    if [ "$1" != "--plan-only" ]; then
        if [ "$1" = "--force" ]; then
            apply_terraform
        else
            echo ""
            read -p "¿Deseas aplicar estos cambios? (y/N): " -n 1 -r
            echo ""
            if [[ $REPLY =~ ^[Yy]$ ]]; then
                apply_terraform
            else
                warning "Despliegue cancelado por el usuario"
                exit 0
            fi
        fi
        
        # Mostrar outputs
        show_outputs
    fi
    
    # Limpiar archivos temporales
    cleanup
    
    success "Despliegue completado exitosamente!"
}

# Ejecutar función principal
main "$@"
