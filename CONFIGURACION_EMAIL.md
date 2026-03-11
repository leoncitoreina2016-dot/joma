# 📧 Configuración del Sistema de Notificaciones por Email

## ✅ Sistema Implementado

Se ha implementado un sistema completo de notificaciones por email que envía:
1. **Email al cliente** - Confirmación de pedido
2. **Email a trabajadores** - Notificación de nuevo pedido

---

## 🔧 Configuración Requerida

### 1. Configurar Gmail para enviar emails

Si vas a usar **Gmail** como servidor SMTP, necesitas:

#### Paso 1: Habilitar verificación en 2 pasos
1. Ve a tu cuenta de Google: https://myaccount.google.com
2. Seguridad → Verificación en 2 pasos
3. Actívala si no la tienes

#### Paso 2: Generar contraseña de aplicación
1. Ve a: https://myaccount.google.com/apppasswords
2. Selecciona "Correo" y "Otro (nombre personalizado)"
3. Escribe "PONPAPERConnect"
4. Copia la contraseña de 16 caracteres (ej: `abcd efgh ijkl mnop`)

### 2. Editar el archivo de configuración

Abre: `backend/src/main/resources/email.properties`

```properties
# Servidor SMTP (Gmail)
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true

# CAMBIA ESTOS VALORES:
mail.smtp.user=tu-email@gmail.com
mail.smtp.password=abcd efgh ijkl mnop

# Email del remitente
mail.from=tu-email@gmail.com
mail.from.name=PONPAPERConnect

# Emails de trabajadores que recibirán notificaciones
# Separados por coma (puedes poner varios)
mail.notification.recipients=trabajador1@empresa.com,trabajador2@empresa.com
```

### 3. Recompilar el proyecto

Después de editar `email.properties`:

```cmd
cd backend
mvn clean package
```

### 4. Desplegar el WAR

Copia el nuevo WAR a Tomcat:

```cmd
copy target\ponpaper-backend-1.0-SNAPSHOT.war C:\ruta\a\tomcat\webapps\
```

---

## 📨 Cómo funcionan las notificaciones

### Cuando un cliente realiza un pedido:

1. **Inmediatamente**: Se crea el pedido en la BD
2. **Email al cliente** (asíncrono):
   - ✅ Confirmación del pedido
   - Número de pedido
   - Resumen de productos
   - Total
   
3. **Email a trabajadores** (asíncrono):
   - 🛒 Notificación de nuevo pedido
   - Datos del cliente
   - Productos solicitados
   - Enlace al panel de administración

### Emails que se envían:

```
Cliente: juan@example.com
→ Recibe: "✅ Confirmación de Pedido #123 - PONPAPERConnect"

Trabajadores: trabajador1@empresa.com, trabajador2@empresa.com
→ Reciben: "🛒 Nuevo Pedido #123 - PONPAPERConnect"
```

---

## 🧪 Probar el sistema

### 1. Configurar emails de prueba

En `email.properties`:
```properties
mail.smtp.user=tucuenta@gmail.com
mail.smtp.password=tu-contraseña-de-app
mail.from=tucuenta@gmail.com
mail.notification.recipients=tucuenta@gmail.com
```

### 2. Hacer un pedido de prueba

1. Iniciar sesión en la app
2. Añadir productos al carrito
3. Ir a checkout
4. Completar el formulario
5. Confirmar pedido

### 3. Verificar emails

- Revisa la bandeja de entrada del email configurado
- Deberías recibir 2 emails:
  - Confirmación de pedido (como cliente)
  - Notificación de nuevo pedido (como trabajador)

---

## 🎨 Personalización de Emails

Los templates HTML están en:
`backend/src/main/java/com/ponpaper/util/EmailUtil.java`

Puedes modificar:
- Colores (CSS inline)
- Estructura del contenido
- Textos
- Enlaces

---

## ⚠️ Solución de Problemas

### Error: "No se encontró email.properties"
- Verifica que el archivo esté en `src/main/resources/`
- Recompila con `mvn clean package`

### Error: "Authentication failed"
- Verifica que la contraseña de aplicación sea correcta
- Asegúrate de que la verificación en 2 pasos esté activa

### No llegan los emails
- Revisa los logs de Tomcat: `catalina.out` o `localhost.log`
- Busca líneas con `[EmailUtil]`
- Verifica que los emails de destinatarios sean correctos

### Emails van a spam
- Añade el remitente a contactos
- Configura SPF/DKIM en tu dominio (para producción)

---

## 🚀 Producción

Para usar en producción:

### Opción 1: Gmail Business (Google Workspace)
- Más confiable para envíos masivos
- Límite: 2000 emails/día

### Opción 2: Servidor SMTP dedicado
Proveedores recomendados:
- **SendGrid** - 100 emails/día gratis
- **Mailgun** - Primer mes gratis
- **Amazon SES** - Muy económico

Cambia en `email.properties`:
```properties
mail.smtp.host=smtp.sendgrid.net
mail.smtp.port=587
mail.smtp.user=apikey
mail.smtp.password=TU_API_KEY_DE_SENDGRID
```

---

## 📊 Logs del Sistema

El sistema registra en consola:

```
📧 [EmailUtil] Configuración de email cargada
✅ [EmailUtil] Email enviado a: cliente@example.com
✅ [EmailUtil] Email enviado a: trabajador@empresa.com
📧 [CheckoutServlet] Emails enviados para pedido #123
```

Si hay errores:
```
❌ [EmailUtil] Error al enviar email a cliente@example.com: ...
⚠️ [EmailUtil] No hay destinatarios configurados para notificaciones
```

---

## 🎯 Checklist de Configuración

- [ ] Verificación en 2 pasos activada en Gmail
- [ ] Contraseña de aplicación generada
- [ ] `email.properties` editado con tus datos
- [ ] Emails de trabajadores configurados
- [ ] Proyecto recompilado con `mvn clean package`
- [ ] WAR desplegado en Tomcat
- [ ] Prueba realizada enviando un pedido
- [ ] Emails recibidos correctamente

---

## 💡 Consejos

✅ **Usa emails reales** para las pruebas
✅ **Revisa spam** la primera vez
✅ **Copia y pega** la contraseña de aplicación (sin espacios)
✅ **Reinicia Tomcat** después de cambiar la configuración
✅ **Consulta logs** si algo no funciona

---

¡El sistema está listo para usar! 🎉
