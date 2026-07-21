const API_BASE_URL = '';

// Global Fetch wrapper with error handling
async function fetchAPI(endpoint, options = {}) {
    const defaultHeaders = {
        'Content-Type': 'application/json',
        'Accept': 'application/json'
    };

    // If body is FormData, let browser set Content-Type (with boundary)
    if (options.body instanceof FormData) {
        delete options.headers;
    }

    const config = {
        ...options,
        headers: options.body instanceof FormData
            ? {}
            : { ...defaultHeaders, ...options.headers }
    };

    const response = await fetch(`${API_BASE_URL}${endpoint}`, config);

    // Spring Security redirects to login on 302 – detect that
    if (response.redirected && response.url.includes('login')) {
        window.location.href = '/login.html';
        return;
    }

    if (!response.ok) {
        let errorMessage = `Error ${response.status}`;
        try {
            const errorData = await response.json();
            errorMessage = errorData.message || Object.values(errorData).join(', ');
        } catch (_) {}
        throw new Error(errorMessage);
    }

    if (response.status === 204) return null;
    return response.json();
}

// Utility: show transient alert
function showAlert(message, type = 'success') {
    const container = document.getElementById('alert-container');
    if (!container) return;
    const div = document.createElement('div');
    div.className = `alert alert-${type}`;
    div.textContent = message;
    container.appendChild(div);
    setTimeout(() => div.remove(), 3500);
}

// Logout helper
function logout() {
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '/perform_logout';
    document.body.appendChild(form);
    form.submit();
}
