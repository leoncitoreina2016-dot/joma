// Simple logger wrapper for frontend. Controla la salida por clave `APP_DEBUG` en localStorage.
(function(global){
  const defaultLevel = localStorage.getItem('APP_DEBUG') === '1' ? 'debug' : 'error';
  const levels = { debug: 0, info: 1, warn: 2, error: 3 };
  let current = defaultLevel;

  function setLevel(l){ if (levels[l] !== undefined) { current = l; } }
  function isEnabled(level){ return levels[level] >= levels[current]; }

  function debug(...args){ if (isEnabled('debug')) console.log(...args); }
  function info(...args){ if (isEnabled('info')) console.info(...args); }
  function warn(...args){ if (isEnabled('warn')) console.warn(...args); }
  function error(...args){ if (isEnabled('error')) console.error(...args); }

  function enableDebug(){ localStorage.setItem('APP_DEBUG','1'); setLevel('debug'); }
  function disableDebug(){ localStorage.removeItem('APP_DEBUG'); setLevel('error'); }

    global.__APP_LOGGER__ = { debug, info, warn, error, setLevel, enableDebug, disableDebug };
  })(window);

