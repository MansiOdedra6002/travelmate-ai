(function () {
  'use strict';

  // Scroll progress bar
  const bar = document.createElement('div');
  bar.className = 'scroll-progress';
  document.body.prepend(bar);
  function updateProgress() {
    const h = document.documentElement;
    const scrolled = (h.scrollTop) / (h.scrollHeight - h.clientHeight || 1);
    bar.style.width = Math.min(100, Math.max(0, scrolled * 100)) + '%';
  }
  window.addEventListener('scroll', updateProgress, { passive: true });
  updateProgress();

  // Navbar shrink
  const nav = document.querySelector('.navbar');
  function onScroll() {
    if (nav) nav.classList.toggle('scrolled', window.scrollY > 40);
  }
  window.addEventListener('scroll', onScroll, { passive: true });
  onScroll();

  // Reveal on scroll
  const revealEls = document.querySelectorAll('.reveal, .reveal-left, .reveal-right, .reveal-scale, .stagger, .section-title');
  if ('IntersectionObserver' in window) {
    const io = new IntersectionObserver((entries) => {
      entries.forEach(e => {
        if (e.isIntersecting) {
          e.target.classList.add('in', 'revealed');
          io.unobserve(e.target);
        }
      });
    }, { threshold: 0.12, rootMargin: '0px 0px -40px 0px' });
    revealEls.forEach(el => io.observe(el));
  } else {
    revealEls.forEach(el => el.classList.add('in', 'revealed'));
  }

  // Animated counters
  function animateCounter(el) {
    const target = parseFloat(el.dataset.target);
    if (isNaN(target)) return;
    const dur = 1600;
    const start = performance.now();
    const decimals = (el.dataset.decimals || '0') | 0;
    function step(t) {
      const p = Math.min(1, (t - start) / dur);
      const eased = 1 - Math.pow(1 - p, 3);
      const val = target * eased;
      el.textContent = decimals > 0 ? val.toFixed(decimals) : Math.floor(val).toLocaleString('en-IN');
      if (p < 1) requestAnimationFrame(step);
      else el.textContent = decimals > 0 ? target.toFixed(decimals) : Math.floor(target).toLocaleString('en-IN');
    }
    requestAnimationFrame(step);
  }
  const counters = document.querySelectorAll('[data-counter]');
  if ('IntersectionObserver' in window) {
    const cio = new IntersectionObserver((entries) => {
      entries.forEach(e => {
        if (e.isIntersecting) { animateCounter(e.target); cio.unobserve(e.target); }
      });
    }, { threshold: 0.5 });
    counters.forEach(c => cio.observe(c));
  } else {
    counters.forEach(animateCounter);
  }

  // 3D tilt on cards
  document.querySelectorAll('.dest-card').forEach(card => {
    card.addEventListener('mousemove', (e) => {
      const r = card.getBoundingClientRect();
      const x = (e.clientX - r.left) / r.width - 0.5;
      const y = (e.clientY - r.top) / r.height - 0.5;
      card.style.transform = `translateY(-10px) rotateX(${(-y * 6).toFixed(2)}deg) rotateY(${(x * 6).toFixed(2)}deg)`;
    });
    card.addEventListener('mouseleave', () => {
      card.style.transform = '';
    });
  });

  // Toast helper
  window.showToast = function (msg, ms) {
    let t = document.querySelector('.tm-toast');
    if (!t) { t = document.createElement('div'); t.className = 'tm-toast'; document.body.appendChild(t); }
    t.textContent = msg;
    requestAnimationFrame(() => t.classList.add('show'));
    clearTimeout(t._timer);
    t._timer = setTimeout(() => t.classList.remove('show'), ms || 2600);
  };

  // Override alert? keep native but also toast for success-ish; leave alert as is.

  // Smooth anchor scrolling (already css)
  document.querySelectorAll('a[href^="#"]').forEach(a => {
    a.addEventListener('click', (e) => {
      const id = a.getAttribute('href');
      if (id.length > 1) {
        const el = document.querySelector(id);
        if (el) { e.preventDefault(); el.scrollIntoView({ behavior: 'smooth', block: 'start' }); }
      }
    });
  });

  // Page enter animation already via body; add stagger to grids when populated
  const gridObserver = new MutationObserver(() => {
    document.querySelectorAll('.row.g-4, .row.g-2').forEach(g => {
      if (!g.classList.contains('stagger')) g.classList.add('stagger');
      requestAnimationFrame(() => g.classList.add('in'));
    });
  });
  gridObserver.observe(document.body, { childList: true, subtree: true });

  // Re-apply reveal to dynamically added cards
  const cardObserver = new MutationObserver(() => {
    document.querySelectorAll('.dest-card').forEach(c => {
      if (!c.dataset.tiltBound) {
        c.dataset.tiltBound = '1';
        c.addEventListener('mousemove', (e) => {
          const r = c.getBoundingClientRect();
          const x = (e.clientX - r.left) / r.width - 0.5;
          const y = (e.clientY - r.top) / r.height - 0.5;
          c.style.transform = `translateY(-10px) rotateX(${(-y * 6).toFixed(2)}deg) rotateY(${(x * 6).toFixed(2)}deg)`;
        });
        c.addEventListener('mouseleave', () => { c.style.transform = ''; });
      }
    });
  });
  cardObserver.observe(document.body, { childList: true, subtree: true });
})();