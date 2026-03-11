const http = require('http');

const API_BASE = 'http://localhost:8080/ponpaper-backend-1.0-SNAPSHOT';
let sessionCookie = '';

console.log('═══════════════════════════════════════════════════');
console.log('FLUJO COMPLETO: Login + Cambio de Estado');
console.log('═══════════════════════════════════════════════════\n');

// Paso 1: Login
console.log('PASO 1: Login como admin...\n');

const loginBody = new URLSearchParams();
loginBody.append('username', 'Admin');
loginBody.append('password', 'changeme');

const loginUrl = new URL(API_BASE + '/api/login');
const loginOptions = {
  hostname: loginUrl.hostname,
  port: loginUrl.port || 8080,
  path: loginUrl.pathname,
  method: 'POST',
  headers: {
    'Content-Type': 'application/x-www-form-urlencoded',
    'Content-Length': Buffer.byteLength(loginBody.toString())
  }
};

const loginReq = http.request(loginOptions, (res) => {
  console.log('📥 Login Response:');
  console.log('   Status:', res.statusCode);
  
  // Capturar cookie de sesión
  const setCookie = res.headers['set-cookie'];
  if (setCookie) {
    sessionCookie = setCookie[0].split(';')[0];
    console.log('   Session Cookie:', sessionCookie);
  }
  console.log('');

  let data = '';
  res.on('data', (chunk) => {
    data += chunk;
  });

  res.on('end', () => {
    console.log('   Body:', data);
    console.log('');
    
    try {
      const json = JSON.parse(data);
      if (json.status === 'ok') {
        console.log('✅ Login exitoso\n');
        
        // Paso 2: Cambiar estado con sesión
        testPutWithSession();
      } else {
        console.log('❌ Login falló:', json.message);
      }
    } catch (e) {
      console.log('❌ PARSE ERROR:', e.message);
    }
  });
});

loginReq.on('error', (e) => {
  console.error('❌ LOGIN ERROR:', e.message);
});

loginReq.write(loginBody.toString());
loginReq.end();

function testPutWithSession() {
  console.log('═══════════════════════════════════════════════════');
  console.log('PASO 2: Cambiar estado del pedido #1 (con sesión)');
  console.log('═══════════════════════════════════════════════════\n');
  
  const params = new URLSearchParams();
  params.append('order_id', '1');
  params.append('status', 'processing');
  const body = params.toString();
  
  console.log('📤 Request Details:');
  console.log('   URL:', API_BASE + '/api/admin/orders');
  console.log('   Method: PUT');
  console.log('   Content-Type: application/x-www-form-urlencoded');
  console.log('   Cookie:', sessionCookie);
  console.log('   Body:', body);
  console.log('   Body Length:', body.length);
  console.log('');

  const url = new URL(API_BASE + '/api/admin/orders');
  const options = {
    hostname: url.hostname,
    port: url.port || 8080,
    path: url.pathname,
    method: 'PUT',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      'Content-Length': Buffer.byteLength(body),
      'Cookie': sessionCookie
    }
  };

  const req = http.request(options, (res) => {
    console.log('📥 Response:');
    console.log('   Status:', res.statusCode, res.statusMessage);
    console.log('');

    let data = '';
    res.on('data', (chunk) => {
      data += chunk;
    });

    res.on('end', () => {
      console.log('   Body:', data);
      console.log('');
      
      try {
        const json = JSON.parse(data);
        if (json.status === 'ok') {
          console.log('✅ SUCCESS:', json.message);
          console.log('\n🎉 ¡CAMBIO DE ESTADO FUNCIONÓ CORRECTAMENTE!');
        } else {
          console.log('❌ ERROR:', json.message);
          console.log('\n⚠️  El parseo funcionó pero hay otro problema');
        }
      } catch (e) {
        console.log('❌ PARSE ERROR:', e.message);
      }
      
      console.log('\n═══════════════════════════════════════════════════');
      console.log('TEST COMPLETADO');
      console.log('═══════════════════════════════════════════════════');
      
      // Verificar resultado
      setTimeout(() => {
        checkOrderStatus();
      }, 1000);
    });
  });

  req.on('error', (e) => {
    console.error('❌ REQUEST ERROR:', e.message);
  });

  req.write(body);
  req.end();
}

function checkOrderStatus() {
  console.log('\n═══════════════════════════════════════════════════');
  console.log('VERIFICACIÓN: Consultar pedido #1 para ver el estado');
  console.log('═══════════════════════════════════════════════════\n');
  
  const url = new URL(API_BASE + '/api/admin/orders');
  const options = {
    hostname: url.hostname,
    port: url.port || 8080,
    path: url.pathname,
    method: 'GET',
    headers: {
      'Cookie': sessionCookie
    }
  };

  const req = http.request(options, (res) => {
    let data = '';
    res.on('data', (chunk) => {
      data += chunk;
    });

    res.on('end', () => {
      try {
        const json = JSON.parse(data);
        if (json.status === 'ok' && json.orders) {
          const order1 = json.orders.find(o => o.id === 1);
          if (order1) {
            console.log('📦 Pedido #1:');
            console.log('   Estado actual:', order1.status);
            console.log('   Total:', order1.total);
            console.log('   Cliente:', order1.user_name);
            
            if (order1.status === 'processing') {
              console.log('\n✅ ¡CONFIRMADO! El estado cambió a "processing"');
            } else {
              console.log('\n⚠️  El estado es:', order1.status, '(esperábamos "processing")');
            }
          } else {
            console.log('⚠️  No se encontró el pedido #1');
          }
        }
      } catch (e) {
        console.log('❌ Error al verificar:', e.message);
      }
    });
  });

  req.on('error', (e) => {
    console.error('❌ ERROR:', e.message);
  });

  req.end();
}
