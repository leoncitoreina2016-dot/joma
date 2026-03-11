# Panel de Administración de Productos

## 🎯 Nueva Funcionalidad

Se ha implementado un **panel completo de gestión de productos** para administradores, permitiendo realizar operaciones CRUD (Crear, Leer, Actualizar, Eliminar) sobre el catálogo de productos.

## 📁 Archivos Creados

### Frontend
- **`frontend/pages/admin-productos.html`** - Interfaz de gestión de productos
  - Grid de productos con tarjetas visuales
  - Buscador en tiempo real
  - Modal para crear/editar productos
  - Indicadores de stock (alto/medio/bajo)
  - Acciones de edición y eliminación

### Backend
- **`backend/src/main/java/com/ponpaper/servlets/AdminProductsServlet.java`**
  - `POST /api/admin/products` - Crear nuevo producto
  - `PUT /api/admin/products/{id}` - Actualizar producto existente
  - `DELETE /api/admin/products/{id}` - Eliminar producto

- **`backend/src/main/java/com/ponpaper/servlets/MaterialsServlet.java`**
  - `GET /api/materials` - Obtener lista de materiales disponibles

## ✨ Características

### Gestión de Productos
- ✅ **Crear** nuevos productos con todos sus campos
- ✅ **Editar** productos existentes (nombre, descripción, precio, stock, imagen, material)
- ✅ **Eliminar** productos (con validación de productos en pedidos)
- ✅ **Buscar** productos por nombre o descripción
- ✅ **Visualización** con tarjetas que muestran imagen, precio y stock

### Validaciones
- ✅ Campos obligatorios: nombre, precio, stock
- ✅ Validación de tipos de datos (números, decimales)
- ✅ Protección contra eliminación de productos referenciados en pedidos
- ✅ **Solo administradores** pueden acceder a esta funcionalidad

### Interfaz de Usuario
- 🎨 Diseño responsive y moderno
- 🔍 Búsqueda en tiempo real
- 📊 Indicadores visuales de stock:
  - **Verde** (>50 unidades): Stock alto
  - **Amarillo** (11-50 unidades): Stock medio
  - **Rojo** (≤10 unidades): Stock bajo
- 🖼️ Previsualización de imágenes de productos
- ✏️ Modal intuitivo para edición

## 🚀 Cómo Usar

### Acceso
1. Iniciar sesión como **administrador**
2. En el menú de navegación aparecerán dos nuevos enlaces:
   - **📦 Pedidos** - Gestión de pedidos (ya existente)
   - **🛠️ Productos** - Gestión de productos (nuevo)

### Crear Producto
1. Clic en "➕ Nuevo Producto"
2. Rellenar formulario:
   - Nombre del producto *
   - Descripción
   - Precio (€) *
   - Stock *
   - URL de imagen (opcional, usa imagen por defecto)
   - Material (opcional)
3. Clic en "Guardar"

### Editar Producto
1. Clic en "✏️ Editar" en la tarjeta del producto
2. Modificar campos necesarios
3. Clic en "Guardar"

### Eliminar Producto
1. Clic en "🗑️ Eliminar" en la tarjeta del producto
2. Confirmar eliminación
3. **Nota**: No se pueden eliminar productos que están en pedidos

### Buscar Productos
- Escribir en el cuadro de búsqueda
- Filtra automáticamente por nombre o descripción

## 🔒 Seguridad

- ✅ Validación de sesión en todos los endpoints
- ✅ Verificación de rol ADMIN
- ✅ Protección contra eliminación de datos referenciados
- ✅ Validación de tipos de datos en backend
- ✅ Manejo seguro de SQL con PreparedStatements

## 🗄️ Estructura de Datos

### Producto
```json
{
  "id": 1,
  "name": "Expositor para folletos A4",
  "description": "Expositor vertical para folletos tamaño A4",
  "price": 15.50,
  "stock": 50,
  "image_url": "img/producte1.jpg",
  "material_id": 1
}
```

### Material
```json
{
  "id": 1,
  "name": "Cartón reciclado",
  "description": "Material ecológico para expositores"
}
```

## 📡 API Endpoints

### AdminProductsServlet

#### POST /api/admin/products
Crear nuevo producto

**Request:**
```json
{
  "name": "Nuevo producto",
  "description": "Descripción del producto",
  "price": 25.99,
  "stock": 100,
  "image_url": "img/nuevo.jpg",
  "material_id": 1
}
```

**Response:**
```json
{
  "status": "ok",
  "message": "Producto creado correctamente",
  "id": 10
}
```

#### PUT /api/admin/products/{id}
Actualizar producto existente

**Request:** (mismo formato que POST)

**Response:**
```json
{
  "status": "ok",
  "message": "Producto actualizado correctamente"
}
```

#### DELETE /api/admin/products/{id}
Eliminar producto

**Response:**
```json
{
  "status": "ok",
  "message": "Producto eliminado correctamente"
}
```

### MaterialsServlet

#### GET /api/materials
Obtener lista de materiales

**Response:**
```json
{
  "status": "ok",
  "materials": [
    {
      "id": 1,
      "name": "Cartón reciclado",
      "description": "Material ecológico para expositores"
    }
  ]
}
```

## 🔄 Integración con Sistema Existente

- ✅ Reutiliza el sistema de autenticación existente
- ✅ Compatible con el sistema de roles
- ✅ Utiliza la misma base de datos y conexión
- ✅ Integrado con el menú de navegación dinámico
- ✅ Estilo consistente con el resto de la aplicación

## 📝 Próximas Mejoras Sugeridas

- 📷 Upload de imágenes desde el navegador
- 📊 Estadísticas de productos más vendidos
- 🏷️ Gestión de categorías/tags
- 📦 Alertas de stock bajo
- 📈 Historial de cambios de precio
- 🔄 Sincronización con proveedores
- 📱 Versión móvil optimizada

## 🐛 Solución de Problemas

### "Acceso denegado"
- Verificar que el usuario tiene rol ADMIN
- Revisar que la sesión esté activa

### "No se puede eliminar: producto referenciado en pedidos"
- El producto está en pedidos existentes
- Primero eliminar/modificar los pedidos relacionados

### Los cambios no se reflejan
- Limpiar caché del navegador (Ctrl+F5)
- Verificar que Tomcat esté corriendo
- Revisar logs de Tomcat para errores

## ✅ Estado del Despliegue

- ✅ Backend compilado correctamente
- ✅ WAR desplegado en Tomcat
- ✅ Frontend actualizado
- ✅ Menú de navegación con enlaces admin
- ✅ Listo para usar
