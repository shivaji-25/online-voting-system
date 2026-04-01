/**
 * SecureVote API client - connects to Spring Boot backend
 */
const API_BASE = 'http://localhost:8080/api';

function getToken() {
    return localStorage.getItem('securevote_token');
}

function setToken(token) {
    localStorage.setItem('securevote_token', token);
}

function clearAuth() {
    localStorage.removeItem('securevote_token');
    localStorage.removeItem('securevote_user');
}

function setUser(user) {
    localStorage.setItem('securevote_user', JSON.stringify(user));
}

function getUser() {
    const u = localStorage.getItem('securevote_user');
    return u ? JSON.parse(u) : null;
}

function isAuthenticated() {
    return !!getToken();
}

async function apiFetch(path, options = {}) {
    const url = `${API_BASE}${path}`;
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };
    const token = getToken();
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const res = await fetch(url, { ...options, headers });
    if (res.status === 401) {
        clearAuth();
        if (!window.location.pathname.includes('index.html') && !window.location.pathname.includes('register.html')) {
            window.location.href = 'index.html';
        }
        throw new Error('Session expired');
    }

    const contentType = res.headers.get('content-type');
    if (!contentType || !contentType.includes('application/json')) {
        if (!res.ok) throw new Error(`${res.status} ${res.statusText}`);
        return res;
    }
    
    return res;
}

const api = {
    auth: {
        async login(voterId, password) {
            const res = await fetch(`${API_BASE}/auth/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ voterId, password })
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.error || 'Login failed');
            setToken(data.token);
            setUser({ voterId: data.voterId, fullName: data.fullName, walletAddress: data.walletAddress });
            return data;
        },
        async register(body) {
            const res = await fetch(`${API_BASE}/auth/register`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.error || data.details?.password || 'Registration failed');
            setToken(data.token);
            setUser({ voterId: data.voterId, fullName: data.fullName, walletAddress: data.walletAddress });
            return data;
        },
        logout() { clearAuth(); }
    },
    polls: {
        async list() {
            const res = await fetch(`${API_BASE}/polls/public/active`);
            if (!res.ok) throw new Error('Failed to fetch polls');
            return res.json();
        },
        async getByCode(code) {
            const res = await apiFetch(`/polls/code/${code}`);
            if (!res.ok) throw new Error('Poll not found');
            return res.json();
        },
        async get(id) {
            const res = await apiFetch(`/polls/${id}`);
            if (!res.ok) throw new Error('Poll not found');
            return res.json();
        }
    },
    votes: {
        async cast(pollId, optionId) {
            const res = await apiFetch('/votes', {
                method: 'POST',
                body: JSON.stringify({ pollId, optionId })
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.error || 'Vote failed');
            return data;
        },
        async getResults(pollId) {
            const res = await apiFetch(`/votes/results/${pollId}`);
            if (!res.ok) throw new Error('Failed to fetch results');
            return res.json();
        },
        async getReceipt(voteId) {
            const res = await apiFetch(`/votes/verify/${voteId}`);
            if (!res.ok) throw new Error('Failed to fetch receipt');
            return res.json();
        }
    },
    admin: {
        async createPoll(body) {
            const res = await apiFetch('/admin/polls', {
                method: 'POST',
                body: JSON.stringify(body)
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.error || 'Failed to create poll');
            return data;
        },
        async startPoll(pollId) {
            const res = await apiFetch(`/admin/polls/${pollId}/start`, { method: 'POST' });
            if (!res.ok) throw new Error('Failed to start poll');
            return res.json();
        },
        async endPoll(pollId) {
            const res = await apiFetch(`/admin/polls/${pollId}/end`, { method: 'POST' });
            if (!res.ok) throw new Error('Failed to end poll');
            return res.json();
        }
    },
    audit: {
        async getLogs() {
            const res = await apiFetch('/audit/logs');
            if (!res.ok) throw new Error('Failed to fetch audit logs');
            return res.json();
        }
    },
    blockchain: {
        async verify() {
            const res = await apiFetch('/blockchain/verify');
            if (!res.ok) throw new Error('Failed to verify blockchain');
            return res.json();
        }
    }
};
