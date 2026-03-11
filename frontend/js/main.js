document.addEventListener('DOMContentLoaded', () => {
  // Menú hamburguesa
  const menuToggle = document.getElementById('menuToggle');
  const nav = document.querySelector('.site-nav');
  const navUl = document.querySelector('.site-nav ul');
  
  if (menuToggle && navUl) {
    menuToggle.addEventListener('click', (e) => {
      e.stopPropagation();
      navUl.classList.toggle('open');
      menuToggle.classList.toggle('active');
      
      // Cambiar icono
      if (navUl.classList.contains('open')) {
        menuToggle.innerHTML = '✕';
      } else {
        menuToggle.innerHTML = '☰';
      }
    });

    // Cerrar menú al hacer clic fuera
    document.addEventListener('click', (e) => {
      if (!nav.contains(e.target) && !menuToggle.contains(e.target)) {
        navUl.classList.remove('open');
        menuToggle.classList.remove('active');
        menuToggle.innerHTML = '☰';
      }
    });

    // Cerrar menú al hacer clic en un enlace
    const navLinks = navUl.querySelectorAll('a');
    navLinks.forEach(link => {
      link.addEventListener('click', () => {
        navUl.classList.remove('open');
        menuToggle.classList.remove('active');
        menuToggle.innerHTML = '☰';
      });
    });
  }

  // ...existing code...

  // Forzar apiBase para el backend correcto
  localStorage.setItem('apiBase', 'http://localhost:8080/ponpaper-backend-1.0-SNAPSHOT');

  // Renderizado de productos destacados (solo en index.html)
  const container = document.querySelector('.cards-container');
  if (container) {
    container.innerHTML = '';
    for (let i = 1; i <= 9; i++) {
      const index = i - 1;
      const card = document.createElement('div');
      card.className = 'card';
      // Crear estructura con atributos data-i18n para permitir reaplicar traducciones
      const titleKey = `home.cards.card${i}.title`;
      const altKey = `home.cards.card${i}.alt`;

      card.innerHTML = `
        <div style="position:relative">
          <span class="card-badge">Nuevo</span>
          <img src="img/producte${i}.jpg" data-i18n-attr="alt:${altKey}" alt="">
        </div>
        <div class="card-content">
          <h3 data-i18n="${titleKey}"></h3>
          <p data-i18n="hero.subtitle"></p>
        </div>
      `;
      container.appendChild(card);
    }
    // Reaplicar traducciones para los elementos dinámicos una vez creados
    if (window.i18n && typeof window.i18n.applyTranslations === 'function') {
      window.i18n.applyTranslations();
    }
  }
});
