const http = require('http');
const fs = require('fs');
const path = require('path');
const url = require('url');

// --- DATA STRUCTURES ---

let locations = new Map();
let adjacencyList = new Map();
let favorites = new Set();
let history = []; // Stack equivalent

const DATA_DIR = path.join(__dirname, 'data');
const PUBLIC_DIR = path.join(__dirname, 'public');
const FAV_FILE = path.join(DATA_DIR, 'favorites.txt');
const HIST_FILE = path.join(DATA_DIR, 'history.txt');
const LOC_FILE = path.join(DATA_DIR, 'locations.txt');
const EDGE_FILE = path.join(DATA_DIR, 'edges.txt');

// --- INIT & LOGIC ---

function init() {
    if (!fs.existsSync(DATA_DIR)) fs.mkdirSync(DATA_DIR);
    
    // Load Locations
    if (fs.existsSync(LOC_FILE)) {
        const lines = fs.readFileSync(LOC_FILE, 'utf-8').split('\n');
        lines.forEach(line => {
            if (line.trim() === '' || line.startsWith('#')) return;
            const parts = line.split('|');
            if (parts.length >= 8) {
                const loc = {
                    id: parts[0],
                    name: parts[1],
                    type: parts[2],
                    timings: parts[3],
                    capacity: parseInt(parts[4]),
                    contact: parts[5],
                    x: parseInt(parts[6]),
                    y: parseInt(parts[7])
                };
                locations.set(loc.id, loc);
                adjacencyList.set(loc.id, []);
            }
        });
    }

    // Load Edges
    if (fs.existsSync(EDGE_FILE)) {
        const lines = fs.readFileSync(EDGE_FILE, 'utf-8').split('\n');
        lines.forEach(line => {
            if (line.trim() === '' || line.startsWith('#')) return;
            const parts = line.split('|');
            if (parts.length >= 3) {
                const src = parts[0];
                const dest = parts[1];
                const dist = parseInt(parts[2]);
                
                if (adjacencyList.has(src)) adjacencyList.get(src).push({ target: dest, distance: dist });
                if (adjacencyList.has(dest)) adjacencyList.get(dest).push({ target: src, distance: dist }); // undirected
            }
        });
    }

    // Load Favs
    if (fs.existsSync(FAV_FILE)) {
        const lines = fs.readFileSync(FAV_FILE, 'utf-8').split('\n');
        lines.forEach(line => {
            if (line.trim()) favorites.add(line.trim());
        });
    }

    // Load History
    if (fs.existsSync(HIST_FILE)) {
        const lines = fs.readFileSync(HIST_FILE, 'utf-8').split('\n');
        lines.forEach(line => {
            if (line.trim()) history.push(line.trim());
        });
    }
}

function saveFavorites() {
    fs.writeFileSync(FAV_FILE, Array.from(favorites).join('\n'));
}

function saveHistory() {
    fs.writeFileSync(HIST_FILE, history.join('\n'));
}

// --- ALGORITHMS ---

// MinHeap for Dijkstra
class PriorityQueue {
    constructor() {
        this.values = [];
    }
    enqueue(val, priority) {
        this.values.push({val, priority});
        this.sort();
    }
    dequeue() {
        return this.values.shift();
    }
    sort() {
        this.values.sort((a, b) => a.priority - b.priority);
    }
    isEmpty() {
        return this.values.length === 0;
    }
}

function findShortestPath(startId, endId) {
    if (!locations.has(startId) || !locations.has(endId)) return null;

    const distances = new Map();
    const previous = new Map();
    const pq = new PriorityQueue();

    for (const id of locations.keys()) {
        distances.set(id, Infinity);
    }

    distances.set(startId, 0);
    pq.enqueue(startId, 0);

    while (!pq.isEmpty()) {
        const {val: currId, priority: dist} = pq.dequeue();

        if (currId === endId) break;
        if (dist > distances.get(currId)) continue; // stale

        const edges = adjacencyList.get(currId) || [];
        for (const edge of edges) {
            const nextId = edge.target;
            const nextDist = distances.get(currId) + edge.distance;

            if (nextDist < distances.get(nextId)) {
                distances.set(nextId, nextDist);
                previous.set(nextId, currId);
                pq.enqueue(nextId, nextDist);
            }
        }
    }

    if (distances.get(endId) === Infinity) return null;

    const path = [];
    let currentId = endId;
    while (currentId) {
        path.unshift(locations.get(currentId));
        currentId = previous.get(currentId);
    }

    return { path, distance: distances.get(endId) };
}

// --- SERVER HTTP LOGIC ---

const PORT = process.env.PORT || 9000;

const server = http.createServer((req, res) => {
    // CORS headers
    res.setHeader('Access-Control-Allow-Origin', '*');
    res.setHeader('Access-Control-Allow-Methods', 'GET, POST, DELETE, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', 'Content-Type');

    if (req.method === 'OPTIONS') {
        res.writeHead(204);
        res.end();
        return;
    }

    const parsedUrl = url.parse(req.url, true);
    const pathname = parsedUrl.pathname;
    const query = parsedUrl.query;

    const sendJson = (statusCode, data) => {
        res.writeHead(statusCode, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify(data));
    };

    // --- API ROUTES ---
    if (pathname.startsWith('/api/')) {
        if (pathname === '/api/locations' && req.method === 'GET') {
            return sendJson(200, Array.from(locations.values()));
        }

        if (pathname === '/api/edges' && req.method === 'GET') {
            const edges = [];
            const seen = new Set();
            for (const [src, adjEdges] of adjacencyList.entries()) {
                for (const edge of adjEdges) {
                    const ids = [src, edge.target].sort();
                    const key = `${ids[0]}-${ids[1]}`;
                    if (!seen.has(key)) {
                        seen.add(key);
                        edges.push({ source: src, target: edge.target, distance: edge.distance });
                    }
                }
            }
            return sendJson(200, edges);
        }

        if (pathname === '/api/search' && req.method === 'GET') {
            const q = (query.q || '').toLowerCase();
            const results = [];
            if (q) {
                for (const loc of locations.values()) {
                    if (loc.name.toLowerCase().includes(q) || loc.type.toLowerCase().includes(q)) {
                        results.push(loc);
                    }
                }
            }
            return sendJson(200, results);
        }

        if (pathname === '/api/path' && req.method === 'GET') {
            const src = query.src;
            const dest = query.dest;
            if (!src || !dest) return sendJson(400, { error: 'Missing src or dest' });
            
            const result = findShortestPath(src, dest);
            if (!result) return sendJson(404, { error: 'Path not found' });
            return sendJson(200, result);
        }

        if (pathname === '/api/favorites') {
            if (req.method === 'GET') {
                return sendJson(200, Array.from(favorites));
            }
            if (req.method === 'POST') {
                if (query.id) {
                    favorites.add(query.id);
                    saveFavorites();
                    return sendJson(200, { status: 'success' });
                }
            }
            if (req.method === 'DELETE') {
                if (query.id) {
                    favorites.delete(query.id);
                    saveFavorites();
                    return sendJson(200, { status: 'success' });
                }
            }
            return sendJson(400, { error: 'Invalid favorites request' });
        }

        if (pathname === '/api/history') {
            if (req.method === 'GET') {
                const histList = [...history].reverse(); // LIFO Stack
                return sendJson(200, histList);
            }
            if (req.method === 'POST') {
                if (query.id) {
                    history.push(query.id);
                    saveHistory();
                    return sendJson(200, { status: 'success' });
                }
            }
            return sendJson(400, { error: 'Invalid history request' });
        }

        return sendJson(404, { error: 'API Endpoint not found' });
    }

    // --- STATIC FILES ---
    let staticPath = pathname;
    if (pathname === '/') {
        staticPath = '/landing.html';
    } else if (pathname === '/map') {
        staticPath = '/index.html';
    }
    const filePath = path.join(PUBLIC_DIR, staticPath);
    
    fs.readFile(filePath, (err, data) => {
        if (err) {
            res.writeHead(404);
            res.end('404 Not Found');
            return;
        }

        let contentType = 'text/plain';
        if (filePath.endsWith('.html')) contentType = 'text/html';
        if (filePath.endsWith('.css')) contentType = 'text/css';
        if (filePath.endsWith('.js')) contentType = 'application/javascript';

        res.writeHead(200, { 'Content-Type': contentType });
        res.end(data);
    });
});

init();
server.listen(PORT, () => {
    console.log(`Node.js CampusQuest Server running beautifully on port ${PORT}...`);
    console.log(`Open http://localhost:${PORT} in your browser to view the map!`);
});
