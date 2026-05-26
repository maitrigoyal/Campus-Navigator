/**
 * CampusQuest Web App Logic - Finalized
 * ------------------------------------
 * High-performance Canvas Map with Pan/Zoom, Auto-Fit,
 * and Backend API Integration.
 */

class CampusNavigator {
    constructor() {
        // UI Elements
        this.canvas = document.getElementById('campusMap');
        this.ctx = this.canvas.getContext('2d');
        this.startNodeSelect = document.getElementById('startNode');
        this.endNodeSelect = document.getElementById('endNode');
        this.statusText = document.getElementById('statusText');
        
        // Data State
        this.locations = [];
        this.edges = [];
        this.path = [];
        this.totalDistance = 0;
        
        // View State (Pan & Zoom)
        this.scale = 1.0;
        this.offsetX = 0;
        this.offsetY = 0;
        
        // Interaction State
        this.isDragging = false;
        this.lastMousePos = { x: 0, y: 0 };
        this.hoveredNode = null;
        this.selectedNode = null;
        
        // Constants & Config
        this.NODE_RADIUS = 10;
        this.COLORS = {
            bg: '#050510',
            grid: 'rgba(255, 255, 255, 0.03)',
            edge: 'rgba(139, 92, 246, 0.15)',
            node: '#8b5cf6',
            nodeHover: '#d946ef',
            path: '#10b981',
            text: '#94a3b8',
            highlight: '#ffffff'
        };

        this.init();
    }

    async init() {
        this.updateStatus('Loading campus data...');
        try {
            await this.loadData();
            this.setupEventListeners();
            this.handleResize();
            this.autoFitMap();
            this.updateStatus('Map ready');
            this.animate();
        } catch (err) {
            console.error(err);
            this.updateStatus('Error: Failed to connect to server');
        }
    }

    async loadData() {
        const [locRes, edgeRes] = await Promise.all([
            fetch('/api/locations'),
            fetch('/api/edges')
        ]);
        
        this.locations = await locRes.json();
        this.edges = await edgeRes.json();
        
        this.populateDropdowns();
    }

    populateDropdowns() {
        this.startNodeSelect.innerHTML = '<option value="">Select origin...</option>';
        this.endNodeSelect.innerHTML = '<option value="">Select destination...</option>';
        
        const sortedLocs = [...this.locations].sort((a, b) => a.name.localeCompare(b.name));
        
        sortedLocs.forEach(loc => {
            const opt1 = new Option(loc.name, loc.id);
            const opt2 = new Option(loc.name, loc.id);
            this.startNodeSelect.add(opt1);
            this.endNodeSelect.add(opt2);
        });
    }

    setupEventListeners() {
        // Resize
        window.addEventListener('resize', () => this.handleResize());

        // Mouse Events for Pan & Hover
        this.canvas.addEventListener('mousedown', (e) => this.handleMouseDown(e));
        window.addEventListener('mousemove', (e) => this.handleMouseMove(e));
        window.addEventListener('mouseup', () => this.handleMouseUp());
        this.canvas.addEventListener('wheel', (e) => this.handleWheel(e), { passive: false });

        // UI Buttons
        document.getElementById('findPathBtn').addEventListener('click', () => this.calculatePath());
        document.getElementById('zoomIn').addEventListener('click', () => this.zoom(1.2));
        document.getElementById('zoomOut').addEventListener('click', () => this.zoom(0.8));
        document.getElementById('resetView').addEventListener('click', () => this.autoFitMap());
        document.getElementById('closeCard').addEventListener('click', () => this.hideInfoCard());

        // Search
        document.getElementById('mapSearch').addEventListener('input', (e) => {
            const query = e.target.value.toLowerCase();
            if (query.length > 1) {
                const found = this.locations.find(l => l.name.toLowerCase().includes(query));
                if (found) {
                    this.focusNode(found);
                    this.showInfoCard(found);
                }
            }
        });
    }

    handleResize() {
        const container = this.canvas.parentElement;
        this.canvas.width = container.clientWidth;
        this.canvas.height = container.clientHeight;
    }

    autoFitMap() {
        if (!this.locations.length) return;

        const xs = this.locations.map(l => l.x);
        const ys = this.locations.map(l => l.y);
        
        const minX = Math.min(...xs);
        const maxX = Math.max(...xs);
        const minY = Math.min(...ys);
        const maxY = Math.max(...ys);
        
        const padding = 60;
        const width = maxX - minX;
        const height = maxY - minY;
        
        const scaleX = (this.canvas.width - padding * 2) / width;
        const scaleY = (this.canvas.height - padding * 2) / height;
        
        this.scale = Math.min(scaleX, scaleY, 1.5);
        this.offsetX = (this.canvas.width - (minX + maxX) * this.scale) / 2;
        this.offsetY = (this.canvas.height - (minY + maxY) * this.scale) / 2;
    }

    // --- Coord Conversion ---
    screenToWorld(sx, sy) {
        return {
            x: (sx - this.offsetX) / this.scale,
            y: (sy - this.offsetY) / this.scale
        };
    }

    worldToScreen(wx, wy) {
        return {
            x: wx * this.scale + this.offsetX,
            y: wy * this.scale + this.offsetY
        };
    }

    // --- Event Handlers ---
    handleMouseDown(e) {
        const rect = this.canvas.getBoundingClientRect();
        const mx = e.clientX - rect.left;
        const my = e.clientY - rect.top;
        
        const node = this.getNodeAt(mx, my);
        if (node) {
            this.selectedNode = node;
            this.showInfoCard(node);
        } else {
            this.isDragging = true;
            this.lastMousePos = { x: e.clientX, y: e.clientY };
        }
    }

    handleMouseMove(e) {
        const rect = this.canvas.getBoundingClientRect();
        const mx = e.clientX - rect.left;
        const my = e.clientY - rect.top;

        if (this.isDragging) {
            const dx = e.clientX - this.lastMousePos.x;
            const dy = e.clientY - this.lastMousePos.y;
            this.offsetX += dx;
            this.offsetY += dy;
            this.lastMousePos = { x: e.clientX, y: e.clientY };
        } else {
            this.hoveredNode = this.getNodeAt(mx, my);
            this.canvas.style.cursor = this.hoveredNode ? 'pointer' : (this.isDragging ? 'grabbing' : 'grab');
            if (this.hoveredNode) {
                this.updateStatus(`📍 ${this.hoveredNode.name}`);
            } else {
                this.updateStatus('System Ready');
            }
        }
    }

    handleMouseUp() {
        this.isDragging = false;
    }

    handleWheel(e) {
        e.preventDefault();
        const zoomDelta = e.deltaY > 0 ? 0.9 : 1.1;
        this.zoom(zoomDelta, e.clientX, e.clientY);
    }

    zoom(delta, clientX, clientY) {
        const rect = this.canvas.getBoundingClientRect();
        const mx = clientX ? clientX - rect.left : this.canvas.width / 2;
        const my = clientY ? clientY - rect.top : this.canvas.height / 2;

        const worldPos = this.screenToWorld(mx, my);
        
        const newScale = Math.max(0.1, Math.min(5, this.scale * delta));
        this.scale = newScale;
        
        this.offsetX = mx - worldPos.x * this.scale;
        this.offsetY = my - worldPos.y * this.scale;
    }

    focusNode(node) {
        this.scale = 1.2;
        this.offsetX = this.canvas.width / 2 - node.x * this.scale;
        this.offsetY = this.canvas.height / 2 - node.y * this.scale;
    }

    getNodeAt(mx, my) {
        const threshold = (this.NODE_RADIUS + 8) * this.scale;
        return this.locations.find(loc => {
            const screenPos = this.worldToScreen(loc.x, loc.y);
            return Math.hypot(mx - screenPos.x, my - screenPos.y) < threshold;
        });
    }

    // --- Pathfinding ---
    async calculatePath() {
        const src = this.startNodeSelect.value;
        const dest = this.endNodeSelect.value;
        
        if (!src || !dest) {
            this.updateStatus('⚠️ Please select both points');
            return;
        }

        this.updateStatus('⚡ Calculating optimal route...');
        try {
            const res = await fetch(`/api/path?src=${src}&dest=${dest}`);
            const data = await res.json();
            
            if (data.error) {
                alert(data.error);
                this.updateStatus('System Ready');
                return;
            }

            this.path = data.path;
            this.totalDistance = data.distance;
            this.displayPathResult();
            this.autoFitPath();
        } catch (err) {
            console.error(err);
            this.updateStatus('❌ Connection error');
        }
    }

    displayPathResult() {
        const resEl = document.getElementById('routeResult');
        const distEl = document.getElementById('totalDistance');
        const stepsEl = document.getElementById('pathSteps');
        
        resEl.style.display = 'block';
        distEl.textContent = this.totalDistance;
        
        stepsEl.innerHTML = this.path.map((node, i) => `
            <li>
                <div class="step-num">${i + 1}</div>
                <span>${node.name}</span>
            </li>
        `).join('');
    }

    autoFitPath() {
        if (!this.path.length) return;
        
        const xs = this.path.map(l => l.x);
        const ys = this.path.map(l => l.y);
        
        const minX = Math.min(...xs);
        const maxX = Math.max(...xs);
        const minY = Math.min(...ys);
        const maxY = Math.max(...ys);
        
        const width = maxX - minX || 100;
        const height = maxY - minY || 100;
        const padding = 150;
        
        const scaleX = (this.canvas.width - padding) / width;
        const scaleY = (this.canvas.height - padding) / height;
        
        this.scale = Math.min(scaleX, scaleY, 1.2);
        this.offsetX = (this.canvas.width - (minX + maxX) * this.scale) / 2;
        this.offsetY = (this.canvas.height - (minY + maxY) * this.scale) / 2;
    }

    // --- Rendering ---
    animate() {
        this.draw();
        requestAnimationFrame(() => this.animate());
    }

    draw() {
        const { ctx, canvas } = this;
        ctx.clearRect(0, 0, canvas.width, canvas.height);
        
        this.drawGrid();

        // Draw Edges (Connections)
        ctx.strokeStyle = this.COLORS.edge;
        ctx.lineWidth = 1.5 * this.scale;
        ctx.lineCap = 'round';
        this.edges.forEach(edge => {
            const s = this.locations.find(l => l.id === edge.source);
            const t = this.locations.find(l => l.id === edge.target);
            if (s && t) {
                const sPos = this.worldToScreen(s.x, s.y);
                const tPos = this.worldToScreen(t.x, t.y);
                ctx.beginPath();
                ctx.moveTo(sPos.x, sPos.y);
                ctx.lineTo(tPos.x, tPos.y);
                ctx.stroke();
            }
        });

        // Draw Active Path
        if (this.path.length > 1) {
            ctx.strokeStyle = this.COLORS.path;
            ctx.lineWidth = 6 * this.scale;
            ctx.shadowBlur = 15;
            ctx.shadowColor = this.COLORS.path;
            
            ctx.beginPath();
            const startPos = this.worldToScreen(this.path[0].x, this.path[0].y);
            ctx.moveTo(startPos.x, startPos.y);
            for (let i = 1; i < this.path.length; i++) {
                const pPos = this.worldToScreen(this.path[i].x, this.path[i].y);
                ctx.lineTo(pPos.x, pPos.y);
            }
            ctx.stroke();
            
            ctx.shadowBlur = 0;
        }

        // Draw Nodes
        this.locations.forEach(loc => {
            this.drawNode(loc);
        });
    }

    drawGrid() {
        const spacing = 50 * this.scale;
        this.ctx.strokeStyle = this.COLORS.grid;
        this.ctx.lineWidth = 1;
        this.ctx.beginPath();
        
        for (let x = this.offsetX % spacing; x < this.canvas.width; x += spacing) {
            this.ctx.moveTo(x, 0);
            this.ctx.lineTo(x, this.canvas.height);
        }
        for (let y = this.offsetY % spacing; y < this.canvas.height; y += spacing) {
            this.ctx.moveTo(0, y);
            this.ctx.lineTo(this.canvas.width, y);
        }
        this.ctx.stroke();
    }

    drawNode(loc) {
        const isHovered = this.hoveredNode?.id === loc.id;
        const isSelected = this.selectedNode?.id === loc.id;
        const isOnPath = this.path.some(p => p.id === loc.id);
        
        const pos = this.worldToScreen(loc.x, loc.y);
        const r = (isHovered || isSelected ? this.NODE_RADIUS * 1.4 : this.NODE_RADIUS) * this.scale;
        
        let color = this.COLORS.node;
        if (isOnPath) color = this.COLORS.path;
        if (isHovered || isSelected) color = this.COLORS.nodeHover;

        // Node Glow
        const grad = this.ctx.createRadialGradient(pos.x, pos.y, 0, pos.x, pos.y, r * 2.5);
        grad.addColorStop(0, color + '44');
        grad.addColorStop(1, 'transparent');
        this.ctx.fillStyle = grad;
        this.ctx.beginPath();
        this.ctx.arc(pos.x, pos.y, r * 2.5, 0, Math.PI * 2);
        this.ctx.fill();

        // Node Body
        this.ctx.fillStyle = color;
        this.ctx.beginPath();
        this.ctx.arc(pos.x, pos.y, r, 0, Math.PI * 2);
        this.ctx.fill();
        
        // Node Ring
        this.ctx.strokeStyle = '#fff';
        this.ctx.lineWidth = 2 * this.scale;
        this.ctx.setLineDash([]);
        this.ctx.stroke();

        // Label
        if (this.scale > 0.4) {
            this.ctx.fillStyle = isHovered || isSelected ? this.COLORS.highlight : this.COLORS.text;
            this.ctx.font = `600 ${Math.max(10, 12 * this.scale)}px Inter`;
            this.ctx.textAlign = 'center';
            this.ctx.fillText(loc.name, pos.x, pos.y + r + 20);
        }
    }

    // --- Info Card ---
    showInfoCard(node) {
        const card = document.getElementById('infoCard');
        document.getElementById('cardName').textContent = node.name;
        document.getElementById('cardType').textContent = node.type;
        document.getElementById('cardTimings').textContent = node.timings;
        document.getElementById('cardCapacity').textContent = node.capacity;
        document.getElementById('cardContact').textContent = node.contact;
        document.getElementById('cardIcon').textContent = this.getTypeIcon(node.type);
        card.style.display = 'block';
        
        // Save to backend history
        fetch(`/api/history?id=${node.id}`, { method: 'POST' });
        this.updateHistory();
    }

    hideInfoCard() {
        document.getElementById('infoCard').style.display = 'none';
        this.selectedNode = null;
    }

    getTypeIcon(type) {
        const icons = {
            'Entrance': '🚪',
            'Admin': '🏢',
            'Academic': '📚',
            'Food': '🍽',
            'Event': '🎭',
            'Recreation': '⚽',
            'Accommodation': '🏠'
        };
        return icons[type] || '📍';
    }

    async updateHistory() {
        const res = await fetch('/api/history');
        const history = await res.json();
        const list = document.getElementById('historyList');
        
        if (!history.length) {
            list.innerHTML = '<li class="empty-msg">No recent activity</li>';
            return;
        }

        list.innerHTML = history.slice(0, 5).map(id => {
            const loc = this.locations.find(l => l.id === id);
            return loc ? `<li>📍 ${loc.name}</li>` : '';
        }).join('');
    }

    updateStatus(msg) {
        this.statusText.textContent = msg;
    }
}

window.onload = () => new CampusNavigator();
