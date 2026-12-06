import { DESTINATIONS } from './data.js';

const CATEGORIES = ["Beaches", "Mountains", "Historical", "Adventure", "Nature", "Spiritual", "City"];

function json(data, status = 200) {
  return new Response(JSON.stringify(data), { status, headers: { 'Content-Type': 'application/json', 'Access-Control-Allow-Origin': '*' } });
}

async function ensureSchema(env) {
  if (!env || !env.DB) return;
  await env.DB.prepare('CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT UNIQUE, created_at TEXT)').run();
  await env.DB.prepare('CREATE TABLE IF NOT EXISTS saved_destinations (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, destination_id INTEGER, saved_at TEXT, UNIQUE(user_id, destination_id))').run();
  await env.DB.prepare('CREATE TABLE IF NOT EXISTS itineraries (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, destination_id INTEGER, travel_days INTEGER, total_cost INTEGER, plan TEXT, created_at TEXT)').run();
  await env.DB.prepare('CREATE TABLE IF NOT EXISTS destinations (id INTEGER PRIMARY KEY, name TEXT, country TEXT, state TEXT, category TEXT, description TEXT, highlights TEXT, attractions TEXT, things_to_do TEXT, local_food TEXT, best_time TEXT, weather TEXT, recommended_days INTEGER, budget_min INTEGER, budget_max INTEGER, accommodation_cost INTEGER, food_cost INTEGER, transport_cost INTEGER, image_url TEXT, latitude REAL, longitude REAL, tips TEXT, created_at TEXT)').run();
  const cnt = await env.DB.prepare('SELECT COUNT(*) as c FROM destinations').first();
  if (!cnt || cnt.c === 0) {
    const stmt = env.DB.prepare('INSERT OR IGNORE INTO destinations (id,name,country,state,category,description,highlights,attractions,things_to_do,local_food,best_time,weather,recommended_days,budget_min,budget_max,accommodation_cost,food_cost,transport_cost,image_url,latitude,longitude,tips,created_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)');
    const batch = DESTINATIONS.map(d => stmt.bind(d.id, d.name, d.country, d.state, d.category, d.description, d.highlights, d.attractions, d.thingsToDo, d.localFood, d.bestTime, d.weather, d.recommendedDays, d.budgetMin, d.budgetMax, d.accommodationCost, d.foodCost, d.transportCost, d.imageUrl, d.latitude, d.longitude, d.tips, new Date().toISOString()));
    await env.DB.batch(batch);
  }
}

async function getDestinations(env) {
  if (!env || !env.DB) return DESTINATIONS;
  await ensureSchema(env);
  const r = await env.DB.prepare('SELECT * FROM destinations').all();
  return (r.results || []).map(rowToDest);
}

function rowToDest(row) {
  return {
    id: row.id, name: row.name, country: row.country, state: row.state, category: row.category,
    description: row.description, highlights: row.highlights, attractions: row.attractions,
    thingsToDo: row.things_to_do, localFood: row.local_food, bestTime: row.best_time, weather: row.weather,
    recommendedDays: row.recommended_days, budgetMin: row.budget_min, budgetMax: row.budget_max,
    accommodationCost: row.accommodation_cost, foodCost: row.food_cost, transportCost: row.transport_cost,
    imageUrl: row.image_url, latitude: row.latitude, longitude: row.longitude, tips: row.tips
  };
}

function getDestById(id) {
  return DESTINATIONS.find(x => x.id === Number(id)) || null;
}

async function handleApi(request, env, url) {
  await ensureSchema(env).catch(() => {});
  const path = url.pathname;
  const method = request.method;

  if (method === 'OPTIONS') return new Response(null, { status: 204, headers: { 'Access-Control-Allow-Origin': '*', 'Access-Control-Allow-Methods': 'GET,POST,DELETE,OPTIONS', 'Access-Control-Allow-Headers': 'Content-Type' } });

  if (path === '/api/destinations' && method === 'GET') {
    let list = await getDestinations(env);
    const kw = url.searchParams.get('keyword') || url.searchParams.get('kw');
    const category = url.searchParams.get('category');
    const weather = url.searchParams.get('weather');
    const maxBudget = url.searchParams.get('maxBudget');
    if (kw) { const k = kw.toLowerCase(); list = list.filter(d => (d.name || '').toLowerCase().includes(k) || (d.state || '').toLowerCase().includes(k) || (d.category || '').toLowerCase().includes(k) || (d.description || '').toLowerCase().includes(k)); }
    if (category) list = list.filter(d => (d.category || '').toLowerCase() === category.toLowerCase());
    if (weather) list = list.filter(d => (d.weather || '').toLowerCase() === weather.toLowerCase());
    if (maxBudget) list = list.filter(d => (d.budgetMin || 0) <= Number(maxBudget));
    return json(list);
  }
  const mDest = path.match(/^\/api\/destinations\/(\d+)$/);
  if (mDest && method === 'GET') {
    const d = getDestById(mDest[1]);
    if (!d) return json({ error: 'Not found' }, 404);
    if (env && env.DB) {
      const row = await env.DB.prepare('SELECT * FROM destinations WHERE id=?').bind(Number(mDest[1])).first();
      if (row) return json(rowToDest(row));
    }
    return json(d);
  }
  if (path === '/api/destinations/search' && method === 'GET') {
    let list = await getDestinations(env);
    const kw = url.searchParams.get('keyword');
    const category = url.searchParams.get('category');
    const weather = url.searchParams.get('weather');
    const maxBudget = url.searchParams.get('maxBudget');
    if (kw) { const k = kw.toLowerCase(); list = list.filter(d => (d.name || '').toLowerCase().includes(k) || (d.state || '').toLowerCase().includes(k) || (d.category || '').toLowerCase().includes(k)); }
    if (category) list = list.filter(d => (d.category || '').toLowerCase() === category.toLowerCase());
    if (weather) list = list.filter(d => (d.weather || '').toLowerCase() === weather.toLowerCase());
    if (maxBudget) list = list.filter(d => (d.budgetMin || 0) <= Number(maxBudget));
    return json(list);
  }
  if (path === '/api/destinations/popular' && method === 'GET') {
    const list = await getDestinations(env);
    return json(list.slice(0, 8));
  }
  if (path === '/api/destinations/categories' && method === 'GET') {
    return json(CATEGORIES);
  }
  if (path === '/api/destinations/stats' && method === 'GET') {
    const list = await getDestinations(env);
    const byCat = {};
    list.forEach(d => { byCat[d.category] = (byCat[d.category] || 0) + 1; });
    return json({ total: list.length, byCategory: byCat });
  }
  if (path.startsWith('/api/destinations/category/') && method === 'GET') {
    const cat = decodeURIComponent(path.split('/').pop());
    const list = await getDestinations(env);
    return json(list.filter(d => (d.category || '').toLowerCase() === cat.toLowerCase()));
  }

  if (path === '/api/recommendations/generate' && method === 'POST') {
    const body = await request.json();
    return json(recommend(DESTINATIONS, body));
  }
  if (path === '/api/recommendations/history' && method === 'GET') {
    return json([]);
  }

  if (path === '/api/saved' && method === 'GET') {
    const userId = url.searchParams.get('userId') || 'guest';
    if (!env || !env.DB) return json([]);
    await ensureSchema(env);
    const rows = await env.DB.prepare('SELECT destination_id FROM saved_destinations WHERE user_id=?').bind(userId).all();
    const ids = (rows.results || []).map(r => r.destination_id);
    const list = await getDestinations(env);
    return json(list.filter(d => ids.includes(d.id)));
  }
  const mSave = path.match(/^\/api\/saved\/(\d+)$/);
  if (mSave && method === 'POST') {
    const destId = Number(mSave[1]);
    const userId = url.searchParams.get('userId') || 'guest';
    if (env && env.DB) {
      await ensureSchema(env);
      await env.DB.prepare('INSERT OR IGNORE INTO saved_destinations (user_id, destination_id, saved_at) VALUES (?,?,?)').bind(userId, destId, new Date().toISOString()).run();
    }
    return json({ message: 'Saved' });
  }
  if (mSave && method === 'DELETE') {
    const destId = Number(mSave[1]);
    const userId = url.searchParams.get('userId') || 'guest';
    if (env && env.DB) {
      await ensureSchema(env);
      await env.DB.prepare('DELETE FROM saved_destinations WHERE user_id=? AND destination_id=?').bind(userId, destId).run();
    }
    return json({ message: 'Removed' });
  }
  if (/^\/api\/saved\/check\/\d+$/.test(path) && method === 'GET') {
    const destId = Number(path.split('/').pop());
    const userId = url.searchParams.get('userId') || 'guest';
    let saved = false;
    if (env && env.DB) {
      await ensureSchema(env);
      const row = await env.DB.prepare('SELECT id FROM saved_destinations WHERE user_id=? AND destination_id=?').bind(userId, destId).first();
      saved = !!row;
    }
    return json({ saved });
  }

  if (path === '/api/itineraries/generate' && method === 'POST') {
    const body = await request.json();
    const d = getDestById(body.destinationId);
    if (!d) return json({ error: 'Destination not found' }, 400);
    const days = body.travelDays || 3;
    const plan = buildPlan(d, days);
    const dailyCost = (d.accommodationCost || 0) + (d.foodCost || 0) + (d.transportCost || 0);
    const total = dailyCost * days;
    const it = { id: Date.now(), destinationId: d.id, destinationName: d.name, travelDays: days, totalCost: total, plan: plan, createdAt: new Date().toISOString() };
    if (env && env.DB) {
      await ensureSchema(env);
      await env.DB.prepare('INSERT INTO itineraries (user_id, destination_id, travel_days, total_cost, plan, created_at) VALUES (?,?,?,?,?,?)').bind(body.userId || 'guest', d.id, days, total, plan, new Date().toISOString()).run();
    }
    return json(it);
  }
  if (path === '/api/itineraries' && method === 'GET') {
    if (!env || !env.DB) return json([]);
    await ensureSchema(env);
    const rows = await env.DB.prepare('SELECT * FROM itineraries ORDER BY created_at DESC').all();
    return json((rows.results || []).map(r => ({ id: r.id, destinationId: r.destination_id, travelDays: r.travel_days, totalCost: r.total_cost, plan: r.plan, createdAt: r.created_at })));
  }
  if (path.startsWith('/api/itineraries/destination/') && method === 'GET') {
    const id = Number(path.split('/').pop());
    if (!env || !env.DB) return json([]);
    await ensureSchema(env);
    const rows = await env.DB.prepare('SELECT * FROM itineraries WHERE destination_id=?').bind(id).all();
    return json((rows.results || []).map(r => ({ id: r.id, destinationId: r.destination_id, travelDays: r.travel_days, totalCost: r.total_cost, plan: r.plan, createdAt: r.created_at })));
  }

  return json({ error: 'Not found' }, 404);
}

// ---- Recommendation engine (ported from Java) ----
const W_CATEGORY = 25, W_BUDGET = 20, W_WEATHER = 15, W_DURATION = 10, W_COMPANION = 10, W_EXPERIENCE = 10, W_DISTANCE = 10;
function recommend(destinations, pref) {
  const scored = destinations.map(d => {
    let score = 0;
    const reasons = [];
    if (eq(d.category, pref.destinationType)) { score += W_CATEGORY; reasons.push('matches your ' + d.category + ' preference'); }
    else if (isRelated(d.category, pref.destinationType)) { score += Math.floor(W_CATEGORY / 2); reasons.push('is related to your ' + pref.destinationType + ' interest'); }
    const bs = budgetScore(d, pref.budget);
    score += bs;
    if (bs >= W_BUDGET) reasons.push('fits your estimated budget');
    else if (bs >= Math.floor(W_BUDGET / 2)) reasons.push('is close to your budget range');
    if (eq(d.weather, pref.weather)) { score += W_WEATHER; reasons.push('offers ' + String(d.weather).toLowerCase() + ' weather you prefer'); }
    const ds = durationScore(d, pref.travelDays);
    score += ds;
    if (ds >= W_DURATION) reasons.push('suits a ' + pref.travelDays + '-day trip');
    const cs = companionScore(d, pref.travelCompanion);
    score += cs;
    if (cs >= W_COMPANION) reasons.push('is great for ' + String(pref.travelCompanion).toLowerCase() + ' travel');
    const es = experienceScore(d, pref.experience);
    score += es;
    if (es >= W_EXPERIENCE) reasons.push('supports ' + String(pref.experience).toLowerCase() + ' experiences');
    const dists = distanceScore(d, pref.origin, pref.distance);
    score += dists;
    if (dists >= W_DISTANCE) reasons.push('is at a convenient travel distance');
    score = Math.min(100, Math.max(0, score));
    const explanation = buildExplanation(d, reasons, score);
    return { d, score, explanation };
  });
  scored.sort((a, b) => {
    const c = b.score - a.score;
    if (c !== 0) return c;
    return String(a.d.name).localeCompare(String(b.d.name));
  });
  const limit = Math.min(5, scored.length);
  return scored.slice(0, limit).map(s => {
    const d = s.d;
    return {
      destinationId: d.id, name: d.name, country: d.country, state: d.state, category: d.category,
      description: d.description, imageUrl: d.imageUrl, weather: d.weather, bestTime: d.bestTime,
      recommendedDays: d.recommendedDays, budgetMin: d.budgetMin, budgetMax: d.budgetMax,
      accommodationCost: d.accommodationCost, foodCost: d.foodCost, transportCost: d.transportCost,
      latitude: d.latitude, longitude: d.longitude, score: s.score, explanation: s.explanation
    };
  });
}

function eq(a, b) { if (a == null || b == null) return false; return String(a).trim().toLowerCase() === String(b).trim().toLowerCase(); }
function budgetScore(d, budget) {
  if (budget == null) return Math.floor(W_BUDGET / 2);
  const est = (d.budgetMin != null ? d.budgetMin : 5000);
  if (est <= budget) {
    const ratio = est / Math.max(1, budget);
    if (ratio <= 0.5) return W_BUDGET;
    if (ratio <= 0.8) return Math.floor(W_BUDGET * 0.9);
    return Math.floor(W_BUDGET * 0.75);
  } else {
    const over = (est - budget) / budget;
    if (over <= 0.15) return Math.floor(W_BUDGET * 0.6);
    if (over <= 0.35) return Math.floor(W_BUDGET * 0.3);
    return 0;
  }
}
function durationScore(d, days) {
  if (days == null || d.recommendedDays == null) return Math.floor(W_DURATION / 2);
  const diff = Math.abs(d.recommendedDays - days);
  if (diff === 0) return W_DURATION;
  if (diff === 1) return Math.floor(W_DURATION * 0.8);
  if (diff <= 2) return Math.floor(W_DURATION * 0.5);
  return Math.floor(W_DURATION * 0.2);
}
function companionScore(d, companion) {
  if (companion == null) return Math.floor(W_COMPANION / 2);
  const cat = String(d.category || '').toLowerCase();
  const comp = String(companion).toLowerCase();
  const familyFriendly = cat.includes('nature') || cat.includes('spiritual') || cat.includes('historical') || cat.includes('beach');
  const adventure = cat.includes('adventure') || cat.includes('mountain');
  const city = cat.includes('city');
  switch (comp) {
    case 'family': return familyFriendly ? W_COMPANION : Math.floor(W_COMPANION / 2);
    case 'couple': return (cat.includes('beach') || cat.includes('mountain') || cat.includes('nature')) ? W_COMPANION : Math.floor(W_COMPANION / 2);
    case 'friends': return (adventure || city) ? W_COMPANION : Math.floor(W_COMPANION / 2);
    case 'solo': return W_COMPANION;
    default: return Math.floor(W_COMPANION / 2);
  }
}
function experienceScore(d, experience) {
  if (experience == null) return Math.floor(W_EXPERIENCE / 2);
  const cat = String(d.category || '').toLowerCase();
  const exp = String(experience).toLowerCase();
  const desc = (String(d.description || '') + ' ' + String(d.thingsToDo || '') + ' ' + String(d.localFood || '')).toLowerCase();
  let match = false;
  switch (exp) {
    case 'relaxation': match = cat.includes('beach') || cat.includes('nature') || cat.includes('spiritual') || desc.includes('relax'); break;
    case 'adventure': match = cat.includes('adventure') || cat.includes('mountain') || desc.includes('trek') || desc.includes('adventure'); break;
    case 'culture': match = cat.includes('historical') || cat.includes('city') || desc.includes('culture') || desc.includes('heritage'); break;
    case 'food': match = desc.includes('food') || desc.includes('cuisine') || desc.includes('street food'); break;
    case 'shopping': match = cat.includes('city') || desc.includes('market') || desc.includes('shopping'); break;
  }
  return match ? W_EXPERIENCE : Math.floor(W_EXPERIENCE / 3);
}
function distanceScore(d, origin, distance) {
  if (distance == null) return Math.floor(W_DISTANCE / 2);
  const dist = String(distance).toLowerCase();
  const sameRegion = origin && d.state && String(origin).toLowerCase().includes(String(d.state).toLowerCase());
  if (dist.includes('short')) return sameRegion ? W_DISTANCE : Math.floor(W_DISTANCE / 3);
  if (dist.includes('medium')) return Math.floor(W_DISTANCE / 2) + (sameRegion ? Math.floor(W_DISTANCE / 4) : 0);
  return W_DISTANCE;
}
function isRelated(cat, pref) {
  if (!cat || !pref) return false;
  const c = String(cat).toLowerCase();
  const p = String(pref).toLowerCase();
  if (p.includes('beach') && (c.includes('nature') || c.includes('city'))) return true;
  if (p.includes('mountain') && (c.includes('adventure') || c.includes('nature'))) return true;
  if (p.includes('historical') && (c.includes('spiritual') || c.includes('city'))) return true;
  if (p.includes('adventure') && (c.includes('mountain') || c.includes('nature'))) return true;
  if (p.includes('nature') && (c.includes('mountain') || c.includes('beach'))) return true;
  if (p.includes('spiritual') && (c.includes('historical') || c.includes('nature'))) return true;
  if (p.includes('city') && (c.includes('historical') || c.includes('adventure'))) return true;
  return false;
}
function buildExplanation(d, reasons, score) {
  let sb = d.name + ' scored ' + score + '/100. ';
  if (reasons.length === 0) sb += 'This destination is a general match for your travel interests.';
  else { sb += 'It ' + reasons.join(', ') + '.'; }
  if (d.budgetMin != null && d.budgetMax != null) sb += ' Estimated budget range: Rs. ' + d.budgetMin + ' - ' + d.budgetMax + '.';
  return sb;
}

function buildPlan(d, days) {
  const activities = [
    "Arrival, check-in and local sightseeing around " + d.name + ".",
    "Visit famous attractions: " + (d.attractions ? d.attractions.split(',')[0].trim() : "top spots") + ".",
    "Explore local culture, try " + (d.localFood ? d.localFood.split(',')[0].trim() : "local cuisine") + ".",
    "Adventure day: " + (d.thingsToDo ? d.thingsToDo.split(',')[0].trim() : "outdoor activities") + ".",
    "Shopping and leisure, visit local markets.",
    "Nature and wildlife exploration.",
    "Relaxation and spa, enjoy scenic views.",
    "Day trip to nearby attractions.",
    "Photography and cultural immersion.",
    "Departure and farewell."
  ];
  const esc = (s) => s == null ? '' : String(s).replace(/\\/g, '\\\\').replace(/"/g, '\\"').replace(/\n/g, ' ');
  let sb = '{ "destination": "' + esc(d.name) + '", "days": [';
  const dailyCost = (d.accommodationCost || 0) + (d.foodCost || 0) + (d.transportCost || 0);
  for (let i = 1; i <= days; i++) {
    const act = activities[(i - 1) % activities.length];
    if (i > 1) sb += ',';
    sb += '{"day":' + i + ',"title":"Day ' + i + '","activity":"' + esc(act) + '","estimatedCost":' + dailyCost + '}';
  }
  sb += ']}';
  return sb;
}

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);
    if (request.method === 'OPTIONS') {
      return new Response(null, { status: 204, headers: { 'Access-Control-Allow-Origin': '*', 'Access-Control-Allow-Methods': 'GET,POST,DELETE,OPTIONS', 'Access-Control-Allow-Headers': 'Content-Type' } });
    }
    if (url.pathname.startsWith('/api/')) {
      try {
        return await handleApi(request, env, url);
      } catch (e) {
        return json({ error: String(e && e.message || e) }, 500);
      }
    }
    if (env && env.ASSETS) return env.ASSETS.fetch(request);
    return new Response('Not found', { status: 404 });
  }
};
