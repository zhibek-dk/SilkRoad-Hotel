const editor = $('editor');
let reservations = [];
let today;

function showPanel(rooms) {
    $('roomsPanel').hidden = !rooms;
    $('staysPanel').hidden = rooms;
    $('showStays').setAttribute('aria-pressed', !rooms);
    $('showRooms').setAttribute('aria-pressed', rooms);
}
$('showStays').onclick = () => showPanel(false);
$('showRooms').onclick = () => showPanel(true);

function stayStatus(stay) {
    if (stay.cancelled) return 'Cancelled';
    if (stay.departure <= today) return 'Completed';
    if (stay.arrival > today) return 'Upcoming';
    return 'In house';
}

function arrivals(stay) {
    return !stay.cancelled && stay.arrival === today;
}

function showReservations() {
    const term = $('lookup').value.trim().toLowerCase();
    const filter = $('filter').value;
    const matches = reservations.filter(b => {
        const details = [b.guest.name, b.room.roomNumber, '#'+b.id].join(' ').toLowerCase();
        return details.includes(term) && (filter === 'All reservations' || filter === stayStatus(b)
            || (filter === 'Arrivals today' && arrivals(b)));
    });
    $('history').innerHTML = matches.map(b => {
        const state = stayStatus(b);
        const closed = b.cancelled || state === 'Completed';
        return `<article>
            <div><small>#${b.id} · Room ${b.room.roomNumber}</small>
            <b>${safe(b.guest.name)}</b>${safe(b.guest.phone)}</div>
            <div><small>Arrival → Departure</small><b>${b.arrival} → ${b.departure}</b>
            ${b.party} guest(s)</div>
            <div><small>Stay total</small><b>${money(b.total)}</b>
            ${b.extras.map(e => safe(e.name)).join(', ') || 'No extras'}</div>
            <div><span class="badge ${closed?'muted':''}">${state}</span>
            ${closed?'':'<p><button class="danger" data-id="'+b.id+'">Cancel stay</button></p>'}</div>
        </article>`;
    }).join('') || '<div class="empty">No reservations to display.</div>';
    $('history').querySelectorAll('button').forEach(button => {
        button.onclick = async () => {
            if (confirm('Cancel reservation #'+button.dataset.id+'?')) {
                await api('admin/bookings/'+button.dataset.id+'/cancel','PUT');
                await refresh();
            }
        };
    });
}
$('lookup').oninput = showReservations;
$('filter').onchange = showReservations;

async function refresh() {
    $('status').textContent = '';
    const date = new Date();
    $('today').textContent = date.toLocaleDateString('en-US',{dateStyle:'full'});
    date.setMinutes(date.getMinutes()-date.getTimezoneOffset());
    today = date.toISOString().slice(0,10);
    reservations = await api('admin/bookings');
    const rooms = await api('/rooms');
    $('arrivals').textContent = reservations.filter(arrivals).length;
    $('occupied').textContent = reservations.filter(b => stayStatus(b)==='In house').length;
    $('count').textContent = rooms.length;
    $('dirty').textContent = rooms.filter(r => !r.clean).length;
    showReservations();
    $('inventory').innerHTML = rooms.map(r => {
        const photo = ['DELUXE','SUITE'].includes(r.roomType) ? r.roomType.toLowerCase() : 'standard';
        return `<article>
            <img src="/images/${photo}.jpg" alt="">
            <div class="line"><small>Room ${r.roomNumber} · Floor ${r.floor}</small>
            <span class="badge ${r.clean?'':'muted'}">${r.clean?'Clean':'Needs cleaning'}</span></div>
            <h3>${safe(r.roomType)} · ${money(r.price)} / night</h3>
            <p>Sleeps ${r.capacity} · ${r.availability?'Open':'Closed'}</p>
            <div class="line"><button>Edit</button><button class="danger">Delete</button>
            <button class="secondary">${r.clean?'Mark dirty':'Mark clean'}</button></div>
        </article>`;
    }).join('');
    $('inventory').querySelectorAll('article').forEach((card,i)=>{
        const r = rooms[i];
        const [edit,remove,clean] = card.querySelectorAll('button');
        clean.onclick = async () => {
            await api('/rooms/'+r.roomNumber+'/clean?clean='+!r.clean,'PUT');
            await refresh();
        };
        edit.onclick = () => {
            for (const field of ['roomNumber','floor','roomType','capacity','price']) editor[field].value=r[field];
            editor.roomNumber.readOnly=true;
            editor.availability.checked=r.availability;
            editor.roomType.disabled=true;
            $('save').textContent='Save changes';
            $('editorTitle').textContent='Edit room '+r.roomNumber;
            editor.price.focus();
        };
        remove.onclick = async () => {
            if (confirm('Delete room '+r.roomNumber+'?')) {
                await api('/rooms/'+r.roomNumber,'DELETE');
                editor.reset();
                await refresh();
            }
        };
    });
}
editor.onreset=()=>{
    $('editorTitle').textContent='New room';
    editor.roomNumber.readOnly=false;
    editor.roomType.disabled=false;
    $('save').textContent='Add room';
};
editor.onsubmit=async event=>{
    event.preventDefault();
    const data = Object.fromEntries(new FormData(editor));
    data.availability = editor.availability.checked;
    if (editor.roomNumber.readOnly) await api('/rooms/'+data.roomNumber,'PUT',data);
    else await api('/rooms','POST',data);
    editor.reset();
    await refresh();
};
$('refresh').onclick=refresh;
refresh();

$('logout').onclick = async () => {
    const token = await (await fetch('/api/token')).text();
    const result = await fetch('/logout', {method:'POST',headers:{'X-CSRF-TOKEN':token}});
    if (result.ok) location.replace('/');
    else throw Error('Could not sign out. Refresh and try again.');
};
window.onunhandledrejection = event => {
    event.preventDefault();
    $('status').textContent = event.reason.message;
    $('status').scrollIntoView({block:'center'});
};
