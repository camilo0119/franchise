# 🏗️ Infraestructura como Código - Terraform

Este directorio contiene la infraestructura como código para aprovisionar la persistencia de datos de la **Franchise API** usando **Terraform** y **AWS**.

## 📋 Tabla de Contenidos

- [Prerrequisitos](#prerrequisitos)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Configuración Inicial](#configuración-inicial)
- [Despliegue](#despliegue)
- [Gestión de la Infraestructura](#gestión-de-la-infraestructura)
- [Configuración de la Aplicación](#configuración-de-la-aplicación)
- [Monitoreo y Alertas](#monitoreo-y-alertas)
- [Costos](#costos)
- [Troubleshooting](#troubleshooting)

## 🔧 Prerrequisitos

### 1. Software Requerido

- **Terraform** >= 1.0
- **AWS CLI** >= 2.0
- **jq** (para procesamiento JSON)
- **Git**

### 2. Instalación

#### Terraform
```bash
# macOS
brew install terraform

# Ubuntu/Debian
wget -O- https://apt.releases.hashicorp.com/gpg | gpg --dearmor | sudo tee /usr/share/keyrings/hashicorp-archive-keyring.gpg
echo "deb [signed-by=/usr/share/keyrings/hashicorp-archive-keyring.gpg] https://apt.releases.hashicorp.com $(lsb_release -cs) main" | sudo tee /etc/apt/sources.list.d/hashicorp.list
sudo apt update && sudo apt install terraform

# Windows
choco install terraform
```

#### AWS CLI
```bash
# macOS
brew install awscli

# Ubuntu/Debian
sudo apt install awscli

# Windows
choco install awscli
```

#### jq
```bash
# macOS
brew install jq

# Ubuntu/Debian
sudo apt install jq

# Windows
choco install jq
```

### 3. Configuración de AWS

```bash
# Configurar credenciales de AWS
aws configure

# Verificar configuración
aws sts get-caller-identity
```

## 📁 Estructura del Proyecto

```
terraform/
├── main.tf                    # Configuración principal de infraestructura
├── variables.tf               # Variables de entrada
├── outputs.tf                 # Outputs de la infraestructura
├── terraform.tfvars.example   # Archivo de ejemplo de variables
├── .gitignore                 # Archivos a ignorar en Git
├── deploy.sh                  # Script de despliegue
├── destroy.sh                 # Script de destrucción
├── info.sh                    # Script de información
└── README.md                  # Este archivo
```

## ⚙️ Configuración Inicial

### 1. Copiar Archivo de Variables

```bash
cd terraform
cp terraform.tfvars.example terraform.tfvars
```

### 2. Personalizar Variables

Edita `terraform.tfvars` con tus valores:

```hcl
# Configuración básica
aws_region = "us-east-1"
project_name = "franchise-api"
environment = "dev"

# Base de datos
db_instance_class = "db.t3.micro"
db_allocated_storage = 20
db_max_allocated_storage = 100
db_password = "tu-contraseña-segura-aqui"

# Alertas (opcional)
alert_email = "tu-email@ejemplo.com"
```

### 3. Inicializar Terraform

```bash
terraform init
```

## 🚀 Despliegue

### Opción 1: Script Automatizado (Recomendado)

```bash
# Despliegue completo con confirmación
./deploy.sh

# Solo planificar (no aplicar)
./deploy.sh --plan-only

# Despliegue sin confirmación
./deploy.sh --force
```

### Opción 2: Comandos Manuales

```bash
# 1. Formatear código
terraform fmt -recursive

# 2. Validar configuración
terraform validate

# 3. Planificar cambios
terraform plan

# 4. Aplicar cambios
terraform apply

# 5. Ver outputs
terraform output
```

## 🔍 Gestión de la Infraestructura

### Ver Información

```bash
# Información completa
./info.sh

# Solo información de base de datos
./info.sh --database

# Solo variables de entorno
./info.sh --env

# Solo string de conexión
./info.sh --connection

# Solo estimación de costos
./info.sh --costs
```

### Comandos Útiles

```bash
# Ver estado actual
terraform show

# Ver recursos
terraform state list

# Ver plan de destrucción
terraform plan -destroy

# Importar recurso existente
terraform import aws_db_instance.main your-db-instance-id

# Formatear código
terraform fmt -recursive

# Validar configuración
terraform validate
```

### Destruir Infraestructura

```bash
# Con confirmación
./destroy.sh

# Sin confirmación
./destroy.sh --force
```

## 🔧 Configuración de la Aplicación

### 1. Obtener Variables de Entorno

```bash
# Ejecutar script de información
./info.sh --env
```

### 2. Configurar Variables de Entorno

```bash
# Copiar archivo de ejemplo
cp ../env.example ../.env

# Editar con los valores de Terraform
nano ../.env
```

### 3. Ejecutar Aplicación

```bash
# Con variables de entorno
export $(cat ../.env | xargs) && java -jar ../target/franchise-api-0.0.1-SNAPSHOT.jar

# O usar el perfil de producción
java -jar ../target/franchise-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## 📊 Monitoreo y Alertas

### CloudWatch

La infraestructura incluye:

- **Logs de MySQL** en CloudWatch
- **Métricas de RDS** (CPU, conexiones, etc.)
- **Alertas automáticas** para:
  - CPU > 80%
  - Conexiones > 800

### Acceder a Logs

```bash
# Ver logs de MySQL
aws logs describe-log-groups --log-group-name-prefix "/aws/rds/instance/franchise-api-mysql"

# Ver logs específicos
aws logs get-log-events --log-group-name "/aws/rds/instance/franchise-api-mysql/mysql" --log-stream-name "mysql.log"
```

### Configurar Alertas por Email

1. Edita `terraform.tfvars`:
```hcl
alert_email = "tu-email@ejemplo.com"
```

2. Aplica cambios:
```bash
terraform apply
```

3. Confirma suscripción en tu email

## 💰 Costos

### Estimación Mensual (us-east-1)

| Recurso | Costo Estimado |
|---------|----------------|
| RDS db.t3.micro | $15-20 |
| VPC NAT Gateway | $45 |
| Storage (20GB) | $2 |
| CloudWatch Logs | $1-3 |
| SNS | $0.50 |
| **Total** | **~$65-70** |

### Optimizaciones de Costo

1. **Desarrollo**: Usar `db.t3.micro` y eliminar NAT Gateway
2. **Producción**: Usar instancias reservadas para ahorrar hasta 60%
3. **Storage**: Ajustar `db_max_allocated_storage` según necesidades

## 🔧 Troubleshooting

### Problemas Comunes

#### 1. Error de Credenciales AWS
```bash
# Verificar configuración
aws sts get-caller-identity

# Reconfigurar si es necesario
aws configure
```

#### 2. Error de Permisos
```bash
# Verificar políticas IAM
aws iam list-attached-user-policies --user-name tu-usuario
```

#### 3. Error de Región
```bash
# Verificar región disponible
aws ec2 describe-regions

# Cambiar región en terraform.tfvars
aws_region = "us-west-2"
```

#### 4. Error de Contraseña de Base de Datos
```bash
# Verificar que la contraseña cumple requisitos
# - Mínimo 8 caracteres
# - No usar caracteres especiales problemáticos
```

### Comandos de Diagnóstico

```bash
# Ver estado de Terraform
terraform show

# Ver logs de Terraform
export TF_LOG=DEBUG
terraform apply

# Verificar conectividad a RDS
aws rds describe-db-instances --db-instance-identifier franchise-api-mysql
```

### Limpiar Estado Corrupto

```bash
# Eliminar archivos de estado
rm -rf .terraform/
rm -f .terraform.lock.hcl

# Re-inicializar
terraform init
```

## 📚 Recursos Adicionales

- [Documentación de Terraform](https://www.terraform.io/docs)
- [Documentación de AWS Provider](https://registry.terraform.io/providers/hashicorp/aws/latest/docs)
- [Mejores Prácticas de Terraform](https://www.terraform.io/docs/cloud/guides/recommended-practices/index.html)
- [AWS RDS Documentation](https://docs.aws.amazon.com/rds/)

## 🤝 Contribución

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -am 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Ver el archivo `LICENSE` para más detalles.

## 👨‍💻 Autor

**Camilo Castro E.**
- Email: camilo0119@gmail.com
- GitHub: [@camilocastro](https://github.com/camilocastro)

---

## 🚨 Notas Importantes

1. **Nunca** commitees `terraform.tfvars` con contraseñas reales
2. **Siempre** haz backup antes de destruir infraestructura de producción
3. **Verifica** los costos antes de desplegar en producción
4. **Monitorea** el uso de recursos regularmente
5. **Actualiza** las versiones de Terraform y providers regularmente
