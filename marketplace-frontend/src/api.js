const base = (
    import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
).replace(/\/$/, '');

const username = import.meta.env.VITE_API_USERNAME;
const password = import.meta.env.VITE_API_PASSWORD;

export async function request(path, method = 'GET', data) {
    const headers = {
        Accept: 'application/json'
    };

    if (username && password) {
        headers.Authorization =
            'Basic ' + btoa(username + ':' + password);
    }

    if (data !== undefined) {
        headers['Content-Type'] = 'application/json';
    }

    const response = await fetch(base + path, {
        method,
        headers,
        ...(data !== undefined
            ? { body: JSON.stringify(data) }
            : {})
    });

    const raw = await response.text();

    let result;

    try {
        result = JSON.parse(raw);
    } catch {
        result = raw;
    }

    if (!response.ok) {
        throw Error(
            result?.message ||
            result?.detail ||
            `Request failed (${response.status})`
        );
    }

    return result;
}

export const api = {
    list: r =>
        request('/' + r),

    create: (r, d) =>
        request('/' + r, 'POST', d),

    update: (r, id, d) =>
        request(
            '/' + r + '/' + encodeURIComponent(id),
            'PUT',
            d
        ),

    remove: (r, id) =>
        request(
            '/' + r + '/' + encodeURIComponent(id),
            'DELETE'
        ),

    status: (id, status) =>
        request(
            '/orders/' + encodeURIComponent(id) + '/status',
            'PATCH',
            { status }
        ),

    cancel: id =>
        request(
            '/orders/' + encodeURIComponent(id) + '/cancel',
            'PATCH'
        )
};