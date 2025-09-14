#!/bin/bash
# terraform/destroy.sh - Script para destruir infraestructura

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
        error "Terraform no está instalado"
        exit 1
    fi
    
    # Verificar que AWS CLI esté configurado
    if ! aws sts get-caller-identity &> /dev/null; then
        error "AWS CLI no está configurado"
        exit 1
    fi
    
    success "Prerrequisitos verificados"
}

# Función para mostrar recursos que serán destruidos
show_resources() {
    log "Mostrando recursos que serán destruidos..."
    
    echo ""
    echo "=========================================="
    echo "  RECURSOS QUE SERÁN DESTRUIDOS"
    echo "=========================================="
    echo ""
    
    terraform plan -destroy -out=destroy-plan
    
    if [ $? -eq 0 ]; then
        success "Plan de destrucción generado"
    else
        error "Error al generar plan de destrucción"
        exit 1
    fi
}

# Función para destruir infraestructura
destroy_infrastructure() {
    log "Destruyendo infraestructura..."
    
    terraform destroy -auto-approve
    
    if [ $? -eq 0 ]; then
        success "Infraestructura destruida correctamente"
    else
        error "Error al destruir infraestructura"
        exit 1
    fi
}

# Función para limpiar archivos
cleanup() {
    log "Limpiando archivos..."
    
    rm -f destroy-plan
    rm -f tfplan
    rm -f .terraform.lock.hcl
    rm -rf .terraform/
    
    success "Limpieza completada"
}

# Función principal
main() {
    echo "=========================================="
    echo "  DESTRUCCIÓN DE INFRAESTRUCTURA TERRAFORM"
    echo "=========================================="
    echo ""
    
    # Verificar argumentos
    if [ "$1" = "--help" ] || [ "$1" = "-h" ]; then
        echo "Uso: $0 [opciones]"
        echo ""
        echo "Opciones:"
        echo "  --help, -h     Mostrar esta ayuda"
        echo "  --force        Destruir sin confirmación"
        echo ""
        exit 0
    fi
    
    # Verificar prerrequisitos
    check_prerequisites
    
    # Mostrar recursos
    show_resources
    
    # Confirmar destrucción
    if [ "$1" = "--force" ]; then
        destroy_infrastructure
    else
        echo ""
        warning "¡ATENCIÓN! Esta acción destruirá TODA la infraestructura."
        warning "Esto incluye la base de datos y TODOS los datos almacenados."
        echo ""
        read -p "¿Estás seguro de que deseas continuar? Escribe 'DESTROY' para confirmar: " -r
        echo ""
        if [ "$REPLY" = "DESTROY" ]; then
            destroy_infrastructure
        else
            warning "Destrucción cancelada por el usuario"
            exit 0
        fi
    fi
    
    # Limpiar archivos
    cleanup
    
    success "Destrucción completada exitosamente!"
}

# Ejecutar función principal
main "$@"
