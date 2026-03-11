// Sistema de internacionalización para PONPAPERConnect
class I18n {
    constructor() {
        this.currentLang = localStorage.getItem('language') || 'es';
        this.translations = {};
        this.init();
    }

    async init() {
        await this.loadTranslations();
        this.applyTranslations();
        this.setupLanguageSelector();
    }

    async loadTranslations() {
        try {
            // Detectar ruta base para traducciones según la ubicación del HTML
            let base = '';
            if (window.location.pathname.includes('/pages/')) {
                base = '../js/translations/';
            } else {
                base = 'js/translations/';
            }
            const response = await fetch(`${base}${this.currentLang}.json`);
            this.translations = await response.json();
        } catch (error) {
            __APP_LOGGER__ && __APP_LOGGER__.error && __APP_LOGGER__.error('Error cargando traducciones:', error);
            // Fallback a español si falla la carga
            this.translations = await this.getFallbackTranslations();
        }
    }

    async getFallbackTranslations() {
        return {
            "nav": {
                "home": "Inicio",
                "products": "Productos", 
                "budget": "Presupuesto",
                "contact": "Contacto",
                "login": "Acceder / Registrarse"
            },
            "hero": {
                "title": "Soluciones sostenibles para rotulación y soportes publicitarios",
                "subtitle": "Diseñamos, producimos y suministramos con materiales ecológicos y tecnológicamente avanzados.",
                "cta": "Ver productos"
            },
            "products": {
                "title": "Productos destacados"
            },
            "about": {
                "title": "Quiénes somos",
                "text1": "Somos CIPEPONPAPER, una empresa dedicada al diseño y fabricación de materiales de impresión y soporte publicitario, centrados en la innovación y la sostenibilidad.",
                "text2": "Ofrecemos asesoramiento personalizado y un servicio integral para hacer realidad tus ideas, desde el concepto hasta el producto final."
            },
            "footer": {
                "copyright": "© 2025 CIPEPONPAPER | Diseñado por Jonathan Reina"
            },
            "auth": {
                "title": "Acceder o registrarse",
                "register": "Registrarse",
                "login": "Iniciar sesión",
                "username": "Usuario",
                "email": "Correo electrónico",
                "password": "Contraseña",
                "createAccount": "Crear cuenta",
                "enter": "Entrar"
            },
            "errors": {
                "connection": "Error de conexión",
                "requiredData": "Faltan datos obligatorios",
                "invalidCredentials": "Usuario o contraseña incorrectos",
                "emailExists": "El correo ya está registrado",
                "registerSuccess": "Usuario registrado correctamente",
                "loginSuccess": "Login correcto"
            }
        };
    }

    t(key, params = undefined) {
        const keys = key.split('.');
        let value = this.translations;

        for (const k of keys) {
            if (value && typeof value === 'object' && k in value) {
                value = value[k];
            } else {
                return key; // Fallback a la clave si no se encuentra
            }
        }

        if (typeof value !== 'string') return key;

        // Interpolación simple de parámetros {param}
        if (params && typeof params === 'object') {
            Object.entries(params).forEach(([pKey, pVal]) => {
                value = value.replace(new RegExp(`\\{${pKey}\\}`, 'g'), String(pVal));
            });
        }

        return value;
    }

    applyTranslations() {
        // Aplicar traducciones a elementos con data-i18n
        document.querySelectorAll('[data-i18n]').forEach(element => {
            const key = element.getAttribute('data-i18n');
            let params;
            const rawParams = element.getAttribute('data-i18n-params');
            if (rawParams) {
                try { params = JSON.parse(rawParams); } catch(_) { params = undefined; }
            }
            const translation = this.t(key, params);
            
            if (element.tagName === 'INPUT' && element.type !== 'submit') {
                element.placeholder = translation;
            } else if (element.tagName === 'BUTTON') {
                element.textContent = translation;
            } else {
                element.textContent = translation;
            }
        });

        // Aplicar traducciones a atributos específicos: data-i18n-attr="attr1:key1;attr2:key2"
        document.querySelectorAll('[data-i18n-attr]').forEach(element => {
            const mappings = element.getAttribute('data-i18n-attr');
            if (!mappings) return;
            mappings.split(/[;,]/).forEach(pair => {
                const [attr, key] = pair.split(':').map(s => s && s.trim());
                if (!attr || !key) return;
                const translation = this.t(key);
                if (translation) {
                    if (attr === 'text') {
                        element.textContent = translation;
                    } else if (attr === 'html') {
                        element.innerHTML = translation;
                    } else if (attr === 'placeholder' && element.tagName === 'INPUT') {
                        element.placeholder = translation;
                    } else {
                        element.setAttribute(attr, translation);
                    }
                }
            });
        });

        // Actualizar atributos lang
        document.documentElement.lang = this.currentLang;
    }

    async changeLanguage(lang) {
        this.currentLang = lang;
        localStorage.setItem('language', lang);
        await this.loadTranslations();
        this.applyTranslations();
    }

    setupLanguageSelector() {
        // Crear selector de idioma si no existe
        let selector = document.getElementById('language-selector');
        if (!selector) {
            selector = document.createElement('div');
            selector.id = 'language-selector';
            selector.innerHTML = `
                <select id="lang-select" style="border: none; background: rgba(255, 255, 255, 0.1); color: white; font-size: 0.9rem; cursor: pointer; outline: none; font-weight: 500; border-radius: 6px; padding: 8px 12px;">
                    <option value="es">🇪🇸 ES</option>
                    <option value="ca">🇪🇸 CA</option>
                    <option value="en">🇬🇧 EN</option>
                </select>
            `;
            
            // Insertar en el header después del nav
            const header = document.querySelector('.site-header');
            if (header) {
                header.appendChild(selector);
            } else {
                document.body.appendChild(selector);
            }
        }

        // Configurar evento de cambio
        const select = document.getElementById('lang-select');
        if (select) {
            select.value = this.currentLang;
            select.addEventListener('change', (e) => {
                this.changeLanguage(e.target.value);
            });
        }
    }
}

// Inicializar cuando el DOM esté listo
document.addEventListener('DOMContentLoaded', () => {
    window.i18n = new I18n();
});
