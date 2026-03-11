# 🎯 Sistema Completo de Notificaciones de Pedidos - PONPAPERConnect

## 📦 ¿Qué se ha implementado?

### 1. **Panel de Administración de Pedidos** (`admin-pedidos.html`)
✅ Vista completa de todos los pedidos  
✅ Estadísticas en tiempo real  
✅ Filtros por estado y ordenación  
✅ Cambio de estado de pedidos  
✅ Vista detallada de cada pedido  
✅ Auto-actualización cada 30 segundos  
✅ Notificaciones visuales y sonoras  

### 2. **Sistema de Notificaciones por Email**
✅ Email automático al cliente (confirmación)  
✅ Email automático a trabajadores (nuevo pedido)  
✅ Templates HTML profesionales  
✅ Envío asíncrono (no bloquea la respuesta)  
✅ Configurable por archivo properties  

### 3. **Actualización de Base de Datos**
✅ Campos de envío en tabla `orders`  
✅ Tabla `order_items` para productos del pedido  
✅ Tabla `order_notifications` para futuras mejoras  

---

## 🚀 Instrucciones de Despliegue

### Paso 1: Actualizar la Base de Datos

```sql
-- Ejecutar en MySQL:
mysql -u root -p ponpaperconnect < sql/update_orders.sql
```

O manualmente:
```sql
USE ponpaperconnect;

-- Añadir campos de envío
ALTER TABLE orders 
  ADD COLUMN IF NOT EXISTS shipping_name VARCHAR(150),
  ADD COLUMN IF NOT EXISTS shipping_address VARCHAR(255),
  ADD COLUMN IF NOT EXISTS shipping_city VARCHAR(100),
  ADD COLUMN IF NOT EXISTS shipping_postal_code VARCHAR(20),
  ADD COLUMN IF NOT EXISTS shipping_phone VARCHAR(50);

-- Crear tabla order_items
CREATE TABLE IF NOT EXISTS order_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  product_id INT NOT NULL,
  product_name VARCHAR(200) NOT NULL,
  quantity INT DEFAULT 1,
  price DECIMAL(10,2) DEFAULT 0.00,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL
) ENGINE=InnoDB;
```

### Paso 2: Configurar Email (Opcional pero Recomendado)

Edita `backend/src/main/resources/email.properties`:

```properties
# Configuración Gmail
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true

# TUS CREDENCIALES (ver CONFIGURACION_EMAIL.md)
mail.smtp.user=tu-email@gmail.com
mail.smtp.password=tu-password-de-aplicacion

# Remitente
mail.from=tu-email@gmail.com
mail.from.name=PONPAPERConnect

# Trabajadores que recibirán notificaciones
mail.notification.recipients=trabajador1@empresa.com,trabajador2@empresa.com
```

📖 **Guía completa**: Ver `CONFIGURACION_EMAIL.md`

### Paso 3: Compilar el Backend

```cmd
cd backend
mvn clean package
```

Verifica que se generó:
```
target/ponpaper-backend-1.0-SNAPSHOT.war (≈5.2 MB)
```

### Paso 4: Desplegar en Tomcat

```cmd
# Copiar WAR
copy target\ponpaper-backend-1.0-SNAPSHOT.war C:\ruta\a\tomcat\webapps\

# Limpiar cache de Tomcat
rmdir /s /q C:\ruta\a\tomcat\work
rmdir /s /q C:\ruta\a\tomcat\temp
rmdir /s /q C:\ruta\a\tomcat\webapps\ponpaper-backend-1.0-SNAPSHOT

# Reiniciar Tomcat
C:\ruta\a\tomcat\bin\shutdown.bat
C:\ruta\a\tomcat\bin\startup.bat
```

---

## 📋 Endpoints del Backend

### Nuevos endpoints:

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/admin/orders` | Obtiene todos los pedidos (para trabajadores) |
| `PUT` | `/api/admin/orders` | Actualiza el estado de un pedido |
| `GET` | `/api/orders` | Obtiene pedidos del usuario autenticado |
| `POST` | `/api/logout` | Cierra sesión (invalida cookies) |

### Endpoints actualizados:

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/api/checkout` | ✨ Ahora envía emails automáticamente |
| `GET` | `/api/cart` | Obtiene carrito con validación de stock |
| `POST` | `/api/cart` | Añade productos con límite de stock |
| `PUT` | `/api/cart` | Actualiza cantidades (validación de stock) |

---

## 🌐 Páginas Frontend

### Nuevas páginas:

1. **`admin-pedidos.html`** - Panel de administración
   - URL: `http://localhost:5501/pages/admin-pedidos.html`
   - Requiere: Usuario autenticado
   - Funciones:
     - Ver todos los pedidos
     - Filtrar por estado
     - Cambiar estado de pedidos
     - Ver detalles completos
     - Auto-actualización cada 30s
     - Notificaciones sonoras (activables)
     - Notificaciones del navegador

2. **`pedidos.html`** - Mis pedidos (cliente)
   - URL: `http://localhost:5501/pages/pedidos.html`
   - Requiere: Usuario autenticado
   - Funciones:
     - Ver tus propios pedidos
     - Estado de cada pedido
     - Historial completo

### Páginas actualizadas:

- **`index.html`** - Añadido enlace "Mis Pedidos"
- **`productes.html`** - Control de stock en carrito
- Todas las páginas - Logout mejorado con limpieza de cookies

---

## 🔔 Sistema de Notificaciones

### Notificaciones en el Panel de Administración

Cuando entra un **nuevo pedido**:

1. 🔴 **Badge "¡Nuevo!"** - Parpadea durante 10 segundos
2. 🔊 **Sonido** - Tono de notificación (se puede desactivar)
3. 📱 **Notificación del navegador** - Popup del sistema operativo
4. 📊 **Actualización automática** - Estadísticas y tabla

### Notificaciones por Email

**Email al Cliente** (`sendOrderConfirmation`):
```
Para: cliente@example.com
Asunto: ✅ Confirmación de Pedido #123
Contenido:
- Agradecimiento
- Número de pedido
- Resumen de productos
- Total
- Próximos pasos
```

**Email a Trabajadores** (`sendNewOrderNotification`):
```
Para: trabajador1@empresa.com, trabajador2@empresa.com
Asunto: 🛒 Nuevo Pedido #123
Contenido:
- Datos del cliente
- Email del cliente
- Lista de productos
- Total
- Enlace al panel de admin
```

---

## 🎨 Interfaz del Panel de Admin

### Estadísticas en Tiempo Real

```
┌─────────────┬─────────────┬─────────────┬─────────────┐
│ Total       │ Pendientes  │ Ingresos    │ Hoy         │
│ Pedidos     │             │ Totales     │             │
│    150      │     12      │  €2,345.50  │     3       │
└─────────────┴─────────────┴─────────────┴─────────────┘
```

### Filtros y Ordenación

- **Por estado**: Recibidos, En proceso, Enviados, Entregados, Cancelados
- **Ordenar**: Fecha (↓↑), Importe (↓↑)
- **Botón actualizar**: Refresca manualmente

### Tabla de Pedidos

| ID | Cliente | Fecha | Total | Estado | Acciones |
|----|---------|-------|-------|--------|----------|
| #123 | Juan Pérez<br>juan@example.com | 28/10/2025 16:30 | €125.50 | 🟡 Recibido | [Cambiar] [Ver detalles] |

### Modal de Detalles

```
Pedido #123
━━━━━━━━━━━━━━━━━━
Cliente: Juan Pérez
Email: juan@example.com
Fecha: 28 oct 2025, 16:30

Datos de Envío
━━━━━━━━━━━━━━━━━━
Nombre: Juan Pérez
Dirección: Calle Example 123
Ciudad: Barcelona
Código Postal: 08001
Teléfono: 600 123 456

Productos
━━━━━━━━━━━━━━━━━━
• Expositor A4
  Cantidad: 2 × €15.50 = €31.00

• Marco 40x60
  Cantidad: 1 × €35.00 = €35.00

━━━━━━━━━━━━━━━━━━
Total: €66.00
```

---

## 🔐 Seguridad y Sesiones

### Mejoras Implementadas:

✅ **Cookies de sesión** - Expiran al cerrar navegador  
✅ **Timeout de 30 minutos** - Por inactividad  
✅ **Logout completo** - Invalida sesión + limpia cookies  
✅ **Sin localStorage** - No se persiste sesión offline  
✅ **Verificación en cada petición** - Middleware de autenticación  

### Configuración (web.xml):

```xml
<session-config>
  <session-timeout>30</session-timeout>
  <cookie-config>
    <name>JSESSIONID</name>
    <secure>false</secure>
    <max-age>-1</max-age> <!-- Expira al cerrar navegador -->
  </cookie-config>
</session-config>
```

---

## 📊 Logs del Sistema

### Logs de Pedidos:

```
✅ Pedido creado - ID: 123, Usuario: 5, Total: €125.50
📧 [CheckoutServlet] Emails enviados para pedido #123
✅ [EmailUtil] Email enviado a: cliente@example.com
✅ [EmailUtil] Email enviado a: trabajador@empresa.com
```

### Logs de Administración:

```
📋 [AdminOrdersServlet GET] Obteniendo todos los pedidos
✅ [AdminOrdersServlet GET] Pedidos obtenidos: 15
🔄 [AdminOrdersServlet PUT] Actualizando pedido 123 a estado: processing
✅ [AdminOrdersServlet PUT] Pedido 123 actualizado a: processing
```

---

## 🧪 Probar el Sistema

### 1. Hacer un Pedido

1. Abrir `http://localhost:5501`
2. Iniciar sesión
3. Ir a "Productos"
4. Añadir productos al carrito
5. Hacer clic en el carrito (🛒)
6. "Finalizar compra"
7. Completar formulario de envío
8. Confirmar pedido

### 2. Ver en Panel de Admin

1. Abrir `http://localhost:5501/pages/admin-pedidos.html`
2. Iniciar sesión
3. Ver el nuevo pedido en la tabla
4. Debería aparecer el badge "¡Nuevo!" (si se actualizó automáticamente)
5. Hacer clic en "Ver detalles"

### 3. Verificar Emails

1. Revisar bandeja de entrada del cliente
2. Revisar bandeja de entrada de trabajadores
3. Verificar que los emails tengan el formato correcto

---

## 🎯 Flujo Completo del Sistema

```mermaid
Cliente → Hace Pedido
    ↓
CheckoutServlet
    ↓
Crea orden en BD → Actualiza stock → Vacía carrito
    ↓
Envía emails (asíncrono)
    ├─→ Email Cliente (confirmación)
    └─→ Email Trabajadores (notificación)
    ↓
Panel Admin (auto-actualiza)
    ├─→ Badge "¡Nuevo!"
    ├─→ Sonido 🔊
    └─→ Notificación navegador 📱
    ↓
Trabajador ve pedido
    ↓
Cambia estado → Email al cliente (opcional)
```

---

## 📁 Archivos Modificados/Creados

### Backend (Java):
- ✨ `AdminOrdersServlet.java` - Panel de admin
- ✨ `OrdersServlet.java` - Pedidos del cliente
- ✨ `LogoutServlet.java` - Cerrar sesión
- ✨ `EmailUtil.java` - Envío de emails
- ✨ `email.properties` - Configuración email
- ✏️ `CheckoutServlet.java` - Envío de emails
- ✏️ `LoginServlet.java` - Cookies de sesión
- ✏️ `CartServlet.java` - Validación stock
- ✏️ `web.xml` - Configuración sesiones
- ✏️ `pom.xml` - Dependencias JavaMail

### Frontend (HTML/JS):
- ✨ `admin-pedidos.html` - Panel admin
- ✨ `pedidos.html` - Mis pedidos
- ✏️ `index.html` - Logout + link pedidos
- ✏️ `productes.html` - Control stock carrito

### SQL:
- ✨ `update_orders.sql` - Schema actualizado

### Documentación:
- ✨ `CONFIGURACION_EMAIL.md` - Guía emails
- ✨ `RESUMEN_SISTEMA.md` - Este archivo

---

## ✅ Checklist de Verificación

- [ ] Base de datos actualizada (update_orders.sql)
- [ ] Email configurado (email.properties)
- [ ] Backend compilado (mvn clean package)
- [ ] WAR desplegado en Tomcat
- [ ] Tomcat reiniciado
- [ ] Prueba de pedido realizada
- [ ] Panel admin accesible
- [ ] Emails recibidos correctamente
- [ ] Notificaciones funcionando
- [ ] Cambio de estado operativo

---

## 🆘 Solución de Problemas

| Problema | Solución |
|----------|----------|
| "Usuario no autenticado" | Borrar cookies del navegador, volver a iniciar sesión |
| No aparecen pedidos en admin | Verificar que hay pedidos en BD: `SELECT * FROM orders` |
| No llegan emails | Ver logs de Tomcat, verificar `email.properties` |
| Error 405 en /api/cart | Recompilar y redesplegar WAR |
| Stock no se actualiza | Verificar tabla `order_items` existe |
| Panel no auto-actualiza | Abrir consola del navegador, ver errores JS |

---

## 🚀 Próximas Mejoras (Opcionales)

- [ ] Roles de usuario (ADMIN, COMMERCIAL, TECHNICIAN)
- [ ] Email cuando cambia estado del pedido
- [ ] Exportar pedidos a PDF/Excel
- [ ] Gráficas de ventas
- [ ] Chat en tiempo real (WebSockets)
- [ ] Historial de cambios de estado
- [ ] Notificaciones push móviles
- [ ] API REST documentada (Swagger)

---

¡El sistema está completo y listo para usar! 🎉

**Versión**: 1.0  
**Fecha**: 28 de octubre de 2025  
**Autor**: Asistente de GitHub Copilot
