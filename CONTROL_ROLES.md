# 🔐 Control de Acceso por Roles - Panel de Administración

## ✅ Cambios Implementados

### 1. **LoginServlet** - Guardar rol en sesión
- **Modificación**: Ahora consulta el rol del usuario al hacer login
- **SQL actualizado**: JOIN con tabla `roles` para obtener `role_name`
- **Sesión actualizada**: Guarda `roleId` y `roleName` en la sesión
- **Log mejorado**: Muestra el rol del usuario al iniciar sesión

```java
session.setAttribute("roleId", roleId);
session.setAttribute("roleName", roleName);
```

### 2. **AdminOrdersServlet** - Verificación de roles
- **GET**: Solo usuarios con rol `ADMIN` pueden ver todos los pedidos
- **PUT**: Solo usuarios con rol `ADMIN` pueden cambiar estados de pedidos
- **Respuesta**: Devuelve error 403 si el usuario no es administrador

```java
String roleName = (String) session.getAttribute("roleName");
if (roleName == null || !roleName.equals("ADMIN")) {
    out.println("{\"status\":\"error\",\"message\":\"Acceso denegado: Solo administradores\"}");
    return;
}
```

### 3. **UserServlet** - Devolver rol al frontend
- **Modificación**: Ahora devuelve el rol del usuario en el JSON
- **SQL actualizado**: JOIN con tabla `roles`
- **Respuesta**: Incluye campo `role` en el objeto `user`

```json
{
  "authenticated": true,
  "user": {
    "id": 1,
    "name": "Admin",
    "email": "admin@example.com",
    "role": "ADMIN"
  }
}
```

### 4. **admin-pedidos.html** - Manejo de errores de acceso
- **Detección de error**: Verifica si la respuesta contiene "Acceso denegado"
- **Alerta**: Muestra mensaje al usuario
- **Redirección**: Redirige a la página principal si no es administrador
- **Redirección a login**: Si no está autenticado

```javascript
if (data.message && data.message.includes('Acceso denegado')) {
  alert('⛔ Acceso denegado: Solo los administradores pueden ver esta página.');
  window.location.href = '../index.html';
  return;
}
```

---

## 🔑 Roles del Sistema

Según tu esquema SQL (`schema.sql`), existen 4 roles:

1. **ADMIN** - Administrador (puede ver y gestionar todos los pedidos)
2. **COMMERCIAL** - Comercial
3. **TECHNICIAN** - Técnico
4. **CLIENT** - Cliente

**Actualmente solo `ADMIN` puede acceder al panel de pedidos.**

---

## 📋 Instrucciones de Despliegue

### 1. Desplegar el nuevo WAR
```cmd
copy "c:\Users\jonak\Desktop\ioc\Projecte intermodular\ponpaperconnect\backend\target\ponpaper-backend-1.0-SNAPSHOT.war" "C:\ruta\a\tomcat\webapps\"
```

### 2. Reiniciar Tomcat
- O espera a que Tomcat redespliegue automáticamente

### 3. Verificar usuarios en la base de datos
```sql
-- Ver usuarios y sus roles
SELECT u.id, u.username, u.email, r.name as role
FROM users u
LEFT JOIN roles r ON u.role_id = r.id;
```

### 4. Crear usuario administrador si no existe
```sql
-- Insertar un usuario administrador
INSERT INTO users (role_id, name, username, email, password) 
VALUES (1, 'Administrador', 'admin', 'admin@ponpaper.com', 'admin123');
```

**IMPORTANTE**: La contraseña se migrará automáticamente a BCrypt en el primer login.

### 5. Probar el acceso
1. Logout de cualquier sesión actual
2. Login con usuario ADMIN
3. Acceder a `admin-pedidos.html`
4. ✅ Debería funcionar

**Intentar con usuario CLIENT:**
1. Login con usuario normal (role_id = 4)
2. Intentar acceder a `admin-pedidos.html`
3. ⛔ Debería mostrar "Acceso denegado" y redirigir

---

## 🐛 Solución de Problemas

### Problema: "Acceso denegado" incluso siendo admin
**Causa**: La sesión anterior no tiene el rol guardado

**Solución**:
1. Hacer logout completo
2. Cerrar el navegador (para limpiar cookies)
3. Volver a hacer login
4. Ahora la sesión tendrá el rol actualizado

### Problema: Todos los usuarios pueden acceder
**Causa**: WAR antiguo todavía desplegado

**Solución**:
1. Detener Tomcat
2. Borrar carpeta `webapps/ponpaper-backend-1.0-SNAPSHOT/`
3. Copiar el nuevo WAR
4. Iniciar Tomcat

### Verificar en logs de Tomcat
Buscar estas líneas al hacer login:
```
🔑 [LoginServlet] Role set: ADMIN (ID: 1)
```

Al intentar acceder a pedidos:
```
📋 [AdminOrdersServlet GET] Obteniendo todos los pedidos
```

O si es denegado:
```
⛔ [AdminOrdersServlet GET] Acceso denegado - Rol: CLIENT
```

---

## 🚀 Próximas Mejoras (Opcional)

### Permitir también a COMMERCIAL y TECHNICIAN
Si quieres que otros roles también puedan ver pedidos, modifica `AdminOrdersServlet.java`:

```java
String roleName = (String) session.getAttribute("roleName");
if (roleName == null || 
    (!roleName.equals("ADMIN") && !roleName.equals("COMMERCIAL") && !roleName.equals("TECHNICIAN"))) {
    out.println("{\"status\":\"error\",\"message\":\"Acceso denegado\"}");
    return;
}
```

### Ocultar el enlace en el menú para no-admins
En el frontend, puedes mostrar/ocultar el enlace según el rol del usuario.

---

## 📊 Resumen de Archivos Modificados

- ✅ `LoginServlet.java` - Guardar rol en sesión
- ✅ `AdminOrdersServlet.java` - Verificar rol ADMIN
- ✅ `UserServlet.java` - Devolver rol al frontend
- ✅ `admin-pedidos.html` - Manejo de acceso denegado
- ✅ **WAR recompilado** (28/10/2025 17:15)

---

## ✨ Conclusión

Ahora tu sistema tiene **control de acceso por roles**. Solo los usuarios con rol `ADMIN` pueden:
- Ver la lista de todos los pedidos
- Cambiar el estado de los pedidos
- Acceder al panel `admin-pedidos.html`

Los clientes normales (role `CLIENT`) **NO** podrán acceder a esta funcionalidad.
