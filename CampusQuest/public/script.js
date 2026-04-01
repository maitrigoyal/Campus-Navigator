document.addEventListener('DOMContentLoaded', () => {
    // DOM Elements
    const sourceSelect = document.getElementById('sourceSelect');
    const destSelect = document.getElementById('destSelect');
    const findPathBtn = document.getElementById('findPathBtn');
    const pathResult = document.getElementById('pathResult');
    const favoritesList = document.getElementById('favoritesList');
    const historyList = document.getElementById('historyList');
    
    // Map Elements
    const nodesContainer = document.getElementById('nodesContainer');
    const edgesSvg = document.getElementById('edgesSvg');
    
    // Details Card
    const detailsCard = document.getElementById('locationDetails');
    const closeDetails = document.getElementById('closeDetails');
    const detailName = document.getElementById('detailName');
    const detailType = document.getElementById('detailType');
    const detailTimings = document.getElementById('detailTimings');
    const detailCapacity = document.getElementById('detailCapacity');
    const detailContact = document.getElementById('detailContact');
    
    // Action Buttons
    const setAsStartBtn = document.getElementById('setAsStartBtn');
    const setAsDestBtn = document.getElementById('setAsDestBtn');
    const toggleFavBtn = document.getElementById('toggleFavBtn');

    // State
    let locations = {}; // map of id -> location
    let favorites = new Set();
    let currentLocationId = null;
    const API_BASE = 'http://localhost:9000/api';

    // Initialization
    async function init() {
        await fetchLocations();
        await fetchEdges();
        fetchFavorites();
        fetchHistory();
        setupEventListeners();
    }

    // --- API Calls ---

    async function fetchLocations() {
        try {
            const res = await fetch(`${API_BASE}/locations`);
            const data = await res.json();
            
            // Populate locations map and DOM
            data.forEach(loc => {
                locations[loc.id] = loc;
                
                // Add to dropdowns
                sourceSelect.add(new Option(loc.name, loc.id));
                destSelect.add(new Option(loc.name, loc.id));
                
                // Draw node
                drawNode(loc);
            });
        } catch (error) {
            console.error('Error fetching locations:', error);
        }
    }

    async function fetchEdges() {
        try {
            const res = await fetch(`${API_BASE}/edges`);
            const data = await res.json();
            
            data.forEach(edge => {
                const src = locations[edge.source];
                const dest = locations[edge.target];
                if (src && dest) {
                    drawEdge(src, dest, false);
                }
            });
        } catch (error) {
            console.error('Error fetching edges:', error);
        }
    }

    async function fetchFavorites() {
        try {
            const res = await fetch(`${API_BASE}/favorites`);
            const data = await res.json();
            favorites = new Set(data);
            renderFavorites();
        } catch (error) {
            console.error('Error fetching favorites:', error);
        }
    }

    async function fetchHistory() {
        try {
            const res = await fetch(`${API_BASE}/history`);
            const data = await res.json();
            renderHistory(data);
        } catch (error) {
            console.error('Error fetching history:', error);
        }
    }

    // --- Rendering Map ---

    function drawNode(loc) {
        const el = document.createElement('div');
        el.className = 'map-node';
        el.id = `node-${loc.id}`;
        el.style.left = `${loc.x}px`;
        el.style.top = `${loc.y}px`;
        
        const tooltip = document.createElement('div');
        tooltip.className = 'node-label';
        tooltip.textContent = loc.name;
        el.appendChild(tooltip);

        el.addEventListener('click', () => {
            showDetails(loc.id);
            // Also log to history
            addToHistory(loc.id);
        });

        nodesContainer.appendChild(el);
    }

    function drawEdge(src, dest, isActive, idSuffix = '') {
        const line = document.createElementNS('http://www.w3.org/2000/svg', 'line');
        line.setAttribute('x1', src.x);
        line.setAttribute('y1', src.y);
        line.setAttribute('x2', dest.x);
        line.setAttribute('y2', dest.y);
        line.setAttribute('class', `map-edge ${isActive ? 'active-path' : ''}`);
        
        if (isActive) {
            line.id = `path-edge-${idSuffix}`;
        }
        
        edgesSvg.appendChild(line);
    }

    function clearActivePath() {
        // Remove active class from all nodes
        document.querySelectorAll('.map-node').forEach(node => {
            node.classList.remove('active-path', 'endpoint');
        });
        
        // Remove active path lines
        const activeLines = edgesSvg.querySelectorAll('.active-path');
        activeLines.forEach(line => line.remove());
        
        pathResult.classList.add('hidden');
    }

    // --- Details Card ---

    function showDetails(id) {
        const loc = locations[id];
        if (!loc) return;
        
        currentLocationId = id;
        
        detailName.textContent = loc.name;
        detailType.textContent = loc.type;
        detailTimings.textContent = loc.timings;
        detailCapacity.textContent = loc.capacity > 0 ? loc.capacity : 'N/A';
        detailContact.textContent = loc.contact;
        
        updateFavoriteButton();
        detailsCard.classList.remove('hidden');
        highlightNode(id);
    }

    closeDetails.addEventListener('click', () => {
        detailsCard.classList.add('hidden');
        if (!pathResult.classList.contains('hidden')) return; // keep highlight if path active
        clearActivePath();
    });

    function highlightNode(id) {
        clearActivePath();
        const node = document.getElementById(`node-${id}`);
        if (node) node.classList.add('endpoint');
    }

    // --- Pathfinding ---
    
    findPathBtn.addEventListener('click', async () => {
        const src = sourceSelect.value;
        const dest = destSelect.value;
        
        if (!src || !dest) {
            alert('Please select both starting point and destination.');
            return;
        }
        
        if (src === dest) {
            alert('Start and destination cannot be the same.');
            return;
        }

        try {
            const res = await fetch(`${API_BASE}/path?src=${src}&dest=${dest}`);
            if (!res.ok) {
                const err = await res.json();
                alert(err.error || 'Path not found');
                return;
            }
            
            const data = await res.json();
            drawPath(data.path, data.distance);
        } catch (error) {
            console.error('Path error:', error);
            alert('Failed to find path. Is the server running?');
        }
    });

    function drawPath(pathNodes, distance) {
        clearActivePath();
        
        if (pathNodes.length < 2) return;

        // Highlight endpoints
        document.getElementById(`node-${pathNodes[0].id}`).classList.add('endpoint');
        document.getElementById(`node-${pathNodes[pathNodes.length - 1].id}`).classList.add('endpoint');

        // Draw active lines and highlight intermediate nodes
        for (let i = 0; i < pathNodes.length - 1; i++) {
            const current = pathNodes[i];
            const next = pathNodes[i+1];
            
            if (i > 0) {
                document.getElementById(`node-${current.id}`).classList.add('active-path');
            }
            
            drawEdge(locations[current.id], locations[next.id], true, i);
        }

        pathResult.textContent = `Shortest Path: ${distance} meters. Route: ${pathNodes.map(n => n.name).join(' ➔ ')}`;
        pathResult.classList.remove('hidden');
        detailsCard.classList.add('hidden');
    }

    // --- Actions ---

    setAsStartBtn.addEventListener('click', () => {
        if (currentLocationId) {
            sourceSelect.value = currentLocationId;
            detailsCard.classList.add('hidden');
        }
    });

    setAsDestBtn.addEventListener('click', () => {
        if (currentLocationId) {
            destSelect.value = currentLocationId;
            detailsCard.classList.add('hidden');
        }
    });

    // --- Favorites & History ---

    function renderFavorites() {
        favoritesList.innerHTML = '';
        if (favorites.size === 0) {
            favoritesList.innerHTML = '<li style="justify-content:center; color:#64748b; border:none;">No favorites yet</li>';
            return;
        }
        
        favorites.forEach(id => {
            const loc = locations[id];
            if (!loc) return;
            
            const li = document.createElement('li');
            li.innerHTML = `<span>⭐ ${loc.name}</span>`;
            li.addEventListener('click', () => showDetails(id));
            favoritesList.appendChild(li);
        });
    }

    function renderHistory(historyIds) {
        historyList.innerHTML = '';
        if (historyIds.length === 0) {
            historyList.innerHTML = '<li style="justify-content:center; color:#64748b; border:none;">No recent history</li>';
            return;
        }

        // Limit to 8 recent unique ones
        const uniqueHistory = [...new Set(historyIds)].slice(0, 8);
        
        uniqueHistory.forEach(id => {
            const loc = locations[id];
            if (!loc) return;
            
            const li = document.createElement('li');
            li.innerHTML = `<span>⏱️ ${loc.name}</span>`;
            li.addEventListener('click', () => showDetails(id));
            historyList.appendChild(li);
        });
    }

    async function toggleFavorite() {
        if (!currentLocationId) return;
        
        const isFav = favorites.has(currentLocationId);
        const method = isFav ? 'DELETE' : 'POST';
        
        try {
            await fetch(`${API_BASE}/favorites?id=${currentLocationId}`, { method });
            if (isFav) {
                favorites.delete(currentLocationId);
            } else {
                favorites.add(currentLocationId);
            }
            updateFavoriteButton();
            renderFavorites();
        } catch (error) {
            console.error('Fav error:', error);
        }
    }

    async function addToHistory(id) {
        try {
            await fetch(`${API_BASE}/history?id=${id}`, { method: 'POST' });
            fetchHistory(); // refresh history list
        } catch (error) {
            console.error('History error:', error);
        }
    }

    function updateFavoriteButton() {
        if (currentLocationId && favorites.has(currentLocationId)) {
            toggleFavBtn.textContent = '★ Favorited';
            toggleFavBtn.style.color = '#f59e0b';
            toggleFavBtn.style.borderColor = '#f59e0b';
        } else {
            toggleFavBtn.textContent = '☆ Add Fav';
            toggleFavBtn.style.color = 'var(--text-primary)';
            toggleFavBtn.style.borderColor = 'var(--border-color)';
        }
    }

    function setupEventListeners() {
        toggleFavBtn.addEventListener('click', toggleFavorite);
    }

    // Run
    init();
});
