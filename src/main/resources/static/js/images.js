(function () {
  'use strict';

  const COMMONS = 'https://commons.wikimedia.org/w/api.php';

  function buildSearchQuery(dest) {
    return encodeURIComponent((dest.name || '') + ' ' + (dest.state || '') + ' India');
  }

  // Fetch up to `limit` real image URLs for a destination from Wikimedia Commons.
  // Returns array of { thumb, full }.
  async function fetchDestinationImages(dest, limit) {
    limit = limit || 6;
    const q = buildSearchQuery(dest);
    const url = COMMONS + '?action=query&generator=search&gsrsearch=' + q +
      '&gsrnamespace=6&gsrlimit=' + limit + '&prop=imageinfo&iiprop=url|mime&iiurlwidth=1200&format=json&origin=*';
    try {
      const res = await fetch(url);
      if (!res.ok) throw new Error('commons ' + res.status);
      const data = await res.json();
      const pages = (data.query && data.query.pages) || {};
      const out = [];
      Object.keys(pages).forEach(k => {
        const p = pages[k];
        const ii = p.imageinfo && p.imageinfo[0];
        if (!ii) return;
        const mime = ii.mime || '';
        if (!mime.startsWith('image/')) return;
        if (mime.indexOf('svg') !== -1) return;
        const thumb = ii.thumburl || ii.url;
        if (!thumb) return;
        out.push({ thumb: thumb, full: ii.url || thumb, title: p.title });
      });
      return out;
    } catch (e) {
      return [];
    }
  }

  // Set a single image element to a real photo for a destination, with fallback.
  async function applyDestinationImage(imgEl, dest) {
    if (!imgEl || !dest) return;
    try {
      const imgs = await fetchDestinationImages(dest, 1);
      if (imgs.length) {
        imgEl.src = imgs[0].thumb;
        imgEl.dataset.real = '1';
      } else {
        imgEl.src = dest.imageUrl || ('https://picsum.photos/seed/' + dest.id + '/800/600');
      }
    } catch (e) {
      imgEl.src = dest.imageUrl || ('https://picsum.photos/seed/' + dest.id + '/800/600');
    }
    imgEl.onerror = function () {
      this.onerror = null;
      this.src = 'https://picsum.photos/seed/' + (dest.id || Math.random()) + '/800/600';
    };
  }

  // Fill all destination cards' images lazily.
  function enhanceCards() {
    document.querySelectorAll('.dest-card img[data-dest-id]').forEach(async (img) => {
      // noop placeholder hook; cards set data-dest via attribute
    });
  }

  window.TMImages = {
    fetchDestinationImages: fetchDestinationImages,
    applyDestinationImage: applyDestinationImage
  };
})();