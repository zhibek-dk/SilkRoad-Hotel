window.onunhandledrejection = event => {
    event.preventDefault();

    const notice = document.getElementById('notice');
    notice.textContent = 'Reservation error. ' + event.reason.message;
    notice.scrollIntoView({block: 'center'});
};

const search = $('search');
const reserve = $('reserve');

const date = new Date();

date.setMinutes(date.getMinutes() - date.getTimezoneOffset());

search.arrival.min = search.arrival.value =
    date.toISOString().slice(0, 10);

date.setUTCDate(date.getUTCDate() + 1);

search.departure.min = search.departure.value =
    date.toISOString().slice(0, 10);

const typeField = search.elements.namedItem('type');

typeField.value = new URLSearchParams(location.search).get('type') || '';

if (typeField.selectedIndex < 0) {
    typeField.value = '';
}

let selection;
let nights;
let options = [];
let query;

function category(room) {
    const name = room.roomType.trim().toUpperCase();

    return name === 'STANDART' ? 'STANDARD' : name;
}

function photo(room) {
    if (category(room) === 'SUITE') {
        return 'suite';
    }

    if (category(room) === 'DELUXE') {
        return 'deluxe';
    }

    return 'standard';
}

search.oninput = () => {
    $('notice').className = '';

    if (search.arrival.value) {
        const next = new Date(search.arrival.value);

        next.setUTCDate(next.getUTCDate() + 1);

        search.departure.min = next.toISOString().slice(0, 10);

        if (search.departure.value < search.departure.min) {
            search.departure.value = search.departure.min;
        }
    }

    reserve.hidden = true;

    $('results').replaceChildren();

    $('notice').textContent =
        'Check availability for your new dates and party size.';
};

async function findRooms() {
    $('notice').className = '';

    reserve.hidden = true;

    const params = new URLSearchParams(
        new FormData(search)
    ).toString();

    const allRooms = await api('rooms?' + params);

    const rooms = allRooms.filter(room =>
        !typeField.value || category(room) === typeField.value
    );

    if (params !== new URLSearchParams(new FormData(search)).toString()) {
        return;
    }

    query = Object.fromEntries(new FormData(search));

    delete query.type;

    nights = (
        Date.parse(query.departure) - Date.parse(query.arrival)
    ) / 86400000;

    if (rooms.length === 0) {
        $('notice').textContent =
            'No available rooms. Try different dates or fewer guests.';
    } else {
        $('notice').textContent =
            rooms.length + ' available · ' +
            nights + (nights === 1 ? ' night' : ' nights');
    }

    $('results').innerHTML = rooms.map(room => `
        <article>
            <img src="/images/${photo(room)}.jpg" alt="Hotel room">

            <small>
                Room ${room.roomNumber} · sleeps ${room.capacity}
            </small>

            <h2>
                ${safe(
                    category(room).slice(0, 1) +
                    category(room).slice(1).toLowerCase()
                )}
            </h2>

            <p>${money(room.price)} / night</p>

            <div class="line">
                <b>${money(room.price * nights)} per stay</b>
                <button>Choose</button>
            </div>
        </article>
    `).join('');

    const buttons = $('results').querySelectorAll('button');

    buttons.forEach((button, i) => {
        button.onclick = () => {
            selection = rooms[i];

            const cards = $('results').querySelectorAll('article');

            cards.forEach((card, j) => {
                card.classList.toggle('selected', i === j);
            });

            reserve.hidden = false;

            $('summary').textContent =
                'Room ' + selection.roomNumber +
                ' · Optional extras per stay';

            updateTotal();

            reserve.scrollIntoView({
                behavior: 'smooth'
            });
        };
    });
}

function updateTotal() {
    let total = selection.price * nights;

    options.forEach(extra => {
        if ($('extra' + extra.id).checked) {
            total += Number(extra.price);
        }
    });

    $('total').textContent = 'Due at hotel · ' + money(total);
}

search.onsubmit = event => {
    event.preventDefault();
    findRooms();
};

reserve.onchange = updateTotal;

reserve.onsubmit = async event => {
    event.preventDefault();

    const button = reserve.querySelector('button');

    button.disabled = true;

    try {
        const name = reserve.elements.namedItem('name').value.trim();

        const phone = reserve.phone.value.trim().replace(/\s+/g, ' ');

        if (!name || name.length > 80) {
            throw new Error('Please enter your full name.');
        }

        if (!/^[+0-9 ()-]{7,25}$/.test(phone) ||
            phone.replace(/\D/g, '').length < 7) {

            throw new Error(
                'Please enter a valid phone number, for example +77001234567.'
            );
        }

        const selectedExtras = options
            .filter(extra => $('extra' + extra.id).checked)
            .map(extra => extra.id);

        const booking = {
            name: name,
            phone: phone,
            number: Number(selection.roomNumber),
            arrival: query.arrival,
            departure: query.departure,
            party: Number(query.party),
            extras: selectedExtras
        };

        const receipt = await api('bookings', 'POST', booking);

        reserve.reset();

        reserve.hidden = true;

        $('results').replaceChildren();

        $('notice').className = 'confirmed';

        $('notice').textContent =
            'Reservation confirmed! #' + receipt.reference +
            ' · Room ' + selection.roomNumber +
            ' · ' + query.arrival +
            ' to ' + query.departure +
            ' · Pay ' + money(receipt.total) +
            ' at reception.';

        $('notice').scrollIntoView({
            block: 'center'
        });

    } catch (error) {
        console.error(error);

        $('notice').className = '';

        $('notice').textContent =
            'Reservation error. ' + error.message;

        $('notice').scrollIntoView({
            block: 'center'
        });

    } finally {
        button.disabled = false;
    }
};

api('extras').then(data => {
    options = data;

    $('extras').innerHTML = data.map(extra => `
        <label>
            <input type="checkbox" id="extra${extra.id}">
            ${safe(extra.name)} +${money(extra.price)}
        </label>
    `).join('');

    return findRooms();
});