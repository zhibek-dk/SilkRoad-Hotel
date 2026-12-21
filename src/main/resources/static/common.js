const $ = id => document.getElementById(id);
const money = value => '$' + Number(value).toFixed(2);
const safe = value => String(value).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;');
async function api(path, method='GET', body) {
    const headers = {'Content-Type':'application/json'};
    if (method !== 'GET') headers['X-CSRF-TOKEN'] = await (await fetch('/api/token')).text();
    const response = await fetch(path.startsWith('/') ? path : '/api/' + path, {method, headers, body:JSON.stringify(body)});
    if (response.redirected) { location.href='/login.html'; return; }
    const text = await response.text();
    if (!response.ok) {
        const fallback = {
            400: 'Check the dates and guest details.',
            403: 'Refresh the page to renew your session.',
            404: 'The server could not find this endpoint.',
            409: 'Check availability again.'
        };
        let message = fallback[response.status] || response.statusText || 'Request failed';
        if (response.status >= 500) {
            message = 'Server error. Check the IntelliJ console before trying again.';
        } else if (response.headers.get('content-type')?.includes('text/plain') && text) {
            message = text;
        }
        throw Error(method + ' ' + path.split('?')[0] + ' (HTTP ' + response.status + ') — ' + message);
    }
    return text && JSON.parse(text);
}
window.onunhandledrejection = event => alert(event.reason.message)