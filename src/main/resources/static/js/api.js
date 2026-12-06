const API_BASE = '';

async function apiGet(path) {
    const res = await fetch(API_BASE + path);
    if (!res.ok) throw new Error('Request failed: ' + res.status);
    return res.json();
}

async function apiPost(path, body) {
    const res = await fetch(API_BASE + path, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });
    if (!res.ok) {
        let msg = 'Request failed: ' + res.status;
        try { const j = await res.json(); msg = j.error || JSON.stringify(j); } catch (e) {}
        throw new Error(msg);
    }
    return res.json();
}

async function apiDelete(path) {
    const res = await fetch(API_BASE + path, { method: 'DELETE' });
    if (!res.ok) throw new Error('Request failed: ' + res.status);
    return res.json();
}

function showLoading(msg) {
    let el = document.getElementById('loadingOverlay');
    if (!el) {
        el = document.createElement('div');
        el.id = 'loadingOverlay';
        el.className = 'loading-overlay';
        el.innerHTML = '<div class="spinner"></div><div>' + (msg || 'Loading...') + '</div>';
        document.body.appendChild(el);
    }
}

function hideLoading() {
    const el = document.getElementById('loadingOverlay');
    if (el) el.remove();
}

function formatMoney(n) {
    if (n == null) return 'N/A';
    return 'Rs. ' + Number(n).toLocaleString('en-IN');
}