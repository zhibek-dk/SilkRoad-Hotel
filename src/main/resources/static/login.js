const message = document.getElementById('message');
if (new URLSearchParams(location.search).has('error')) {
    message.textContent = 'Incorrect username or password. Please try again.';
}

async function prepareLogin() {
    try {
        const response = await fetch('/api/token', {cache: 'no-store'});
        if (!response.ok || response.redirected) throw new Error();
        document.getElementById('csrf').value = await response.text();
        document.querySelector('button').disabled = false;
    } catch {
        message.textContent = 'Could not load the login form. Refresh this page.';
    }
}
prepareLogin();
