# Guía de Depuración - Cambio de Estado de Pedidos

## Problema
Al intentar cambiar el estado de un pedido desde el panel de administración, el servidor responde con:
```json
{"status":"error","message":"Faltan parámetros"}
```

## Cambios Realizados

### 1. Frontend (`frontend/pages/admin-pedidos.html`)
**Logs añadidos en la función `changeStatus()`:**
```javascript
console.log('[changeStatus] Enviando PUT:', bodyStr);
console.log('[changeStatus] orderId:', orderId, 'selectedStatus:', selectedStatus);
console.log('[changeStatus] Respuesta:', data);
```

### 2. Backend (`backend/src/main/java/com/ponpaper/servlets/AdminOrdersServlet.java`)
**Logs añadidos en `doPut()`:**
- Método y Content-Type recibidos
- Cuerpo completo del request (longitud y contenido)
- Mapa parseado de parámetros
- Valores de fallback desde `getParameter()` y query string

## Pasos para Depurar

### 1. Desplegar el WAR Actualizado
```cmd
REM Detener Tomcat si está corriendo
cd C:\apache-tomcat\bin
catalina.bat stop

REM Copiar el nuevo WAR
copy "C:\Users\jonak\Desktop\ioc\Projecte intermodular\ponpaperconnect\backend\target\ponpaper-backend-1.0-SNAPSHOT.war" "C:\apache-tomcat\webapps\"

REM Iniciar Tomcat
catalina.bat start
```

### 2. Abrir Consolas de Depuración
**En el navegador:**
1. Abre DevTools (F12)
2. Ve a la pestaña "Console"
3. Limpia la consola (icono 🚫 o Ctrl+L)

**En el servidor:**
1. Abre el archivo de logs de Tomcat:
   - Windows: `C:\apache-tomcat\logs\catalina.out` o `catalina.YYYY-MM-DD.log`
   - Usar comando: `tail -f catalina.out` (si tienes tail en Windows) o abrir con editor y auto-refresh

### 3. Ejecutar la Prueba
1. Abre `http://localhost:5501/pages/admin-pedidos.html`
2. Haz clic en el botón "Cambiar" de un pedido
3. Selecciona una opción (ej: "2" para "En proceso")
4. Confirma

### 4. Analizar Logs

**En la consola del navegador deberías ver:**
```
[changeStatus] Enviando PUT: order_id=12&status=processing
[changeStatus] orderId: 12 selectedStatus: processing
[changeStatus] Respuesta: {status: "ok", message: "..."}
```

**En los logs de Tomcat deberías ver:**
```
🔍 [AdminOrdersServlet PUT] Método: PUT, Content-Type: application/x-www-form-urlencoded
🔍 [AdminOrdersServlet PUT] Cuerpo recibido (length=XX): order_id=12&status=processing
🔍 [AdminOrdersServlet PUT] Form parseado: {order_id=12, status=processing}
🔄 [AdminOrdersServlet PUT] Actualizando pedido 12 a estado: processing
✅ [AdminOrdersServlet PUT] Pedido 12 actualizado a: processing
```

## Escenarios Posibles

### ✅ Escenario 1: Funciona Correctamente
- Los logs muestran el cuerpo y el parseo correcto
- El servidor responde con `{"status":"ok"}`
- **Acción:** Eliminar los logs de depuración (opcional)

### ❌ Escenario 2: Cuerpo Vacío
**Logs del servidor:**
```
🔍 [AdminOrdersServlet PUT] Cuerpo recibido (length=0): 
```
**Causa:** El servlet container consume el body antes de que podamos leerlo
**Solución:** Cambiar a usar JSON en lugar de form-urlencoded

### ❌ Escenario 3: Parseo Incorrecto
**Logs del servidor:**
```
🔍 [AdminOrdersServlet PUT] Form parseado: {}
```
**Causa:** El formato del cuerpo no coincide con el esperado
**Solución:** Verificar encoding y formato del body

### ❌ Escenario 4: getParameter() funciona
**Logs del servidor:**
```
🔍 [AdminOrdersServlet PUT] Cuerpo recibido (length=0): 
🔍 [AdminOrdersServlet PUT] Fallback getParameter - orderId: 12, status: processing
```
**Causa:** Tomcat específico está parseando automáticamente
**Solución:** El código ya maneja este caso, debería funcionar

## Solución Alternativa: Usar JSON

Si el problema persiste, cambia a JSON:

**Frontend:**
```javascript
const payload = {
  order_id: orderId,
  status: selectedStatus
};

const response = await fetch(`${basePath}/api/admin/orders`, {
  method: 'PUT',
  credentials: 'include',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify(payload)
});
```

El backend ya soporta JSON, así que esta alternativa debería funcionar inmediatamente.

## Información para Reportar

Si el problema persiste, copia y envía:
1. Los logs de la consola del navegador (completos)
2. Los logs del servidor Tomcat (sección relevante)
3. Headers completos del request (pestaña Network > Headers)
4. El payload/body que se está enviando (pestaña Network > Payload)
