import { getApiUrl } from '../config';

function obtenerHeadersAuth() {
    const headers = { 'Content-Type': 'application/json' };
    try {
        const token = localStorage.getItem('dd_token');
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
            return headers;
        }
        const rawUser = localStorage.getItem('dd_user');
        if (rawUser) {
            const parsed = JSON.parse(rawUser);
            if (parsed?.token) {
                headers['Authorization'] = `Bearer ${parsed.token}`;
            }
        }
    } catch {
        // Sin token almacenado
    }
    return headers;
}

export async function apiFetch(path, options = {}) {
    const res = await fetch(getApiUrl(path), {
        headers: { ...obtenerHeadersAuth(), ...(options.headers || {}) },
        ...options
    });
    if (!res.ok) {
        let mensaje = `HTTP ${res.status}`;
        try {
            const errJson = await res.json();
            if (errJson?.error) mensaje = errJson.error;
        } catch {
            // Cuerpo no es JSON
        }
        throw new Error(mensaje);
    }
    return res.json();
}

export default apiFetch;
