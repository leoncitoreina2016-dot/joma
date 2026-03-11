const https = require('https');
const http = require('http');

const API_BASE = 'http://localhost:8080/ponpaper-backend-1.0-SNAPSHOT';
const ORDER_ID = '1';
const STATUS = 'processing';

console.log('═══════════════════════════════════════════════════');
console.log('TEST 1: Form URL-Encoded (método actual del frontend)');
console.log('═══════════════════════════════════════════════════\n');

const params = new URLSearchParams();
params.append('order_id', ORDER_ID);
params.append('status', STATUS);
const body = params.toString();

console.log('📤 Request Details:');
console.log('   URL:', API_BASE + '/api/admin/orders');
console.log('   Method: PUT');
console.log('   Content-Type: application/x-www-form-urlencoded');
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
    'Content-Length': Buffer.byteLength(body)
  }
};

const req = http.request(options, (res) => {
  console.log('📥 Response:');
  console.log('   Status:', res.statusCode, res.statusMessage);
  console.log('   Headers:', JSON.stringify(res.headers, null, 2));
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
      } else {
        console.log('❌ ERROR:', json.message);
      }
    } catch (e) {
      console.log('❌ PARSE ERROR:', e.message);
    }
    
    console.log('\n═══════════════════════════════════════════════════');
    console.log('TEST 2: JSON (alternativa)');
    console.log('═══════════════════════════════════════════════════\n');
    
    testJSON();
  });
});

req.on('error', (e) => {
  console.error('❌ REQUEST ERROR:', e.message);
});

req.write(body);
req.end();

function testJSON() {
  const payload = {
    order_id: parseInt(ORDER_ID),
    status: STATUS
  };
  const body = JSON.stringify(payload);
  
  console.log('📤 Request Details:');
  console.log('   URL:', API_BASE + '/api/admin/orders');
  console.log('   Method: PUT');
  console.log('   Content-Type: application/json');
  console.log('   Body:', body);
  console.log('');

  const url = new URL(API_BASE + '/api/admin/orders');
  const options = {
    hostname: url.hostname,
    port: url.port || 8080,
    path: url.pathname,
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Content-Length': Buffer.byteLength(body)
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
        } else {
          console.log('❌ ERROR:', json.message);
        }
      } catch (e) {
        console.log('❌ PARSE ERROR:', e.message);
      }
      
      console.log('\n═══════════════════════════════════════════════════');
      console.log('TEST 3: Query String (fallback)');
      console.log('═══════════════════════════════════════════════════\n');
      
      testQueryString();
    });
  });

  req.on('error', (e) => {
    console.error('❌ REQUEST ERROR:', e.message);
  });

  req.write(body);
  req.end();
}

function testQueryString() {
  const url = new URL(API_BASE + '/api/admin/orders?order_id=' + ORDER_ID + '&status=' + STATUS);
  
  console.log('📤 Request Details:');
  console.log('   URL:', url.toString());
  console.log('   Method: PUT');
  console.log('');

  const options = {
    hostname: url.hostname,
    port: url.port || 8080,
    path: url.pathname + url.search,
    method: 'PUT'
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
        } else {
          console.log('❌ ERROR:', json.message);
        }
      } catch (e) {
        console.log('❌ PARSE ERROR:', e.message);
      }
      
      console.log('\n═══════════════════════════════════════════════════');
      console.log('TESTS COMPLETADOS');
      console.log('═══════════════════════════════════════════════════');
    });
  });

  req.on('error', (e) => {
    console.error('❌ REQUEST ERROR:', e.message);
  });

  req.end();
}
