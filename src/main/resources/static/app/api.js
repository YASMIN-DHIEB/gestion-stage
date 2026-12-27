// The only place where HTTP calls are made
export async function api(path, method = 'GET', body) {
    const response = await fetch('/api/' + path, {
        method,
        headers: body ? { 'Content-Type': 'application/json' } : {},
        body: body ? JSON.stringify(body) : undefined
    });
    if (response.status === 204) return null;
    const data = await response.json().catch(() => null);
    if (!response.ok) {
        const details = Object.values(data?.fields ?? {}).join(', ');
        const message = data?.message ?? 'Erreur HTTP ' + response.status;
        throw new Error(details ? message + ' : ' + details : message);
    }
    return data;
}