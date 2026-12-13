
const roomContainer = document.getElementById("roomContainer");
const message = document.getElementById("message");

let allRooms = [];

// Load rooms from database
async function loadRooms() {
    try {
        const response = await fetch("/api/rooms");

        if (!response.ok) {
            throw new Error("Unable to load rooms");
        }

        allRooms = await response.json();
        displayRooms(allRooms);

    } catch (error) {
        roomContainer.innerHTML =
            "<p>Unable to connect to hotel server.</p>";

        console.error(error);
    }
}

// Display room cards
function displayRooms(rooms) {

    roomContainer.innerHTML = "";

    if (rooms.length === 0) {
        roomContainer.innerHTML =
            "<p>No rooms found. Try another category.</p>";
        return;
    }

    rooms.forEach(room => {

        let emoji = "🛏️";

        if (room.category === "Deluxe") {
            emoji = "✨";
        } else if (room.category === "Suite") {
            emoji = "🏨";
        }

        const card = document.createElement("div");
        card.className = "room-card";

        card.innerHTML = `
            <div class="room-image">${emoji}</div>

            <div class="room-info">
                <h3>${room.category} Room</h3>
                <p>Room Number: ${room.room_number}</p>
                <p class="price">₹${room.price} / night</p>

                <p>
                    ${room.available === 1
                        ? "Available"
                        : "Currently Unavailable"}
                </p>

                <button
                    class="book-btn"
                    ${room.available !== 1 ? "disabled" : ""}
                >
                    ${room.available === 1
                        ? "Book Now"
                        : "Unavailable"}
                </button>
            </div>
        `;

        const button = card.querySelector("button");

        if (room.available === 1) {
            button.addEventListener("click", () => {
                selectRoom(room);
            });
        }

        roomContainer.appendChild(card);
    });
}


// Search rooms based on selected dates
async function searchRooms() {

    const category =
        document.getElementById("category").value;

    const checkIn =
        document.getElementById("checkIn").value;

    const checkOut =
        document.getElementById("checkOut").value;

    message.textContent = "";

    if (!checkIn || !checkOut) {
        message.textContent =
            "Please select check-in and check-out dates.";
        return;
    }

    if (checkIn < new Date().toISOString().split("T")[0]) {
        message.textContent =
            "Check-in date cannot be in the past.";
        return;
    }

    if (checkOut <= checkIn) {
        message.textContent =
            "Check-out must be after check-in.";
        return;
    }

    message.textContent = "Checking room availability...";

    try {

        const params = new URLSearchParams({
            check_in: checkIn,
            check_out: checkOut,
            category: category
        });

        const response = await fetch(
            `/api/available-rooms?${params.toString()}`
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(
                data.message || "Unable to search rooms."
            );
        }

        displayRooms(data);

        message.textContent =
            data.length + " available room(s) found.";

    } catch (error) {

        message.textContent = error.message;

        console.error(error);
    }
}


// Select room
function selectRoom(room) {

    document.getElementById("selectedRoomId").value = room.id;

    document.getElementById("bookingSection").style.display =
        "block";

    document.getElementById("bookingResult").innerHTML = "";

    document.getElementById("bookingCheckIn").value =
        document.getElementById("checkIn").value;

    document.getElementById("bookingCheckOut").value =
        document.getElementById("checkOut").value;

    document.getElementById("bookingSection").scrollIntoView({
        behavior: "smooth"
    });
}

// Submit booking form
document.getElementById("bookingForm")
    .addEventListener("submit", async function(event) {

    event.preventDefault();

    const bookingData = {
        customer_name:
            document.getElementById("customerName").value,

        email:
            document.getElementById("customerEmail").value,

        room_id:
            Number(document.getElementById("selectedRoomId").value),

        check_in:
            document.getElementById("bookingCheckIn").value,

        check_out:
            document.getElementById("bookingCheckOut").value
    };

    const result =
        document.getElementById("bookingResult");

    result.textContent = "Processing reservation...";

    try {

        const response = await fetch("/api/bookings", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(bookingData)
        });

        const text = await response.text();

        let data;

        try {
            data = JSON.parse(text);
        } catch (error) {
            console.log("Server response:", text);
            throw new Error(
                "Server returned HTML instead of JSON. Check the VS Code terminal."
            );
        }

        if (!response.ok) {
            throw new Error(data.message || "Booking failed.");
        }

        result.innerHTML = `
            <h3>Reservation Created!</h3>
            <p>Booking ID: ${data.booking_id}</p>
            <p>Room: ${data.category}</p>
            <p>Room Number: ${data.room_number}</p>
            <p>Number of Nights: ${data.nights}</p>
            <p>Total Amount: ₹${data.total_amount}</p>
            <p>Payment Status: ${data.payment_status}</p>
            <p>Booking Status: ${data.booking_status}</p>

            <button onclick="payForBooking(${data.booking_id})">
                Pay Now (Demo)
            </button>
        `;

        this.reset();

    } catch (error) {
        result.textContent = error.message;
    }
});

// Process demo payment
async function payForBooking(bookingId) {

    const result = document.getElementById("bookingResult");

    result.innerHTML = "Processing demo payment...";

    try {

        const response = await fetch(
            `/api/bookings/${bookingId}/pay`,
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                }
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Payment failed.");
        }

        result.innerHTML += `
            <h3>Payment Successful!</h3>
            <p>Booking ID: ${data.booking_id}</p>
            <p>Payment Status: ${data.payment_status} (Demo)</p>
            <p>Booking Status: ${data.booking_status}</p>
            <p>Your reservation is confirmed!</p>
        `;

    } catch (error) {
        result.textContent = error.message;
    }
}

// View booking details
async function viewBookingDetails() {

    const bookingId =
        document.getElementById("searchBookingId").value;

    const result =
        document.getElementById("bookingDetailsResult");

    if (!bookingId || Number(bookingId) < 1) {
        result.textContent = "Please enter a valid Booking ID.";
        return;
    }

    result.textContent = "Searching for booking...";

    try {

        const response = await fetch(
            `/api/bookings/${bookingId}`
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Booking not found.");
        }

        result.innerHTML = `
            <h3>Booking Details</h3>

            <p><strong>Booking ID:</strong> ${data.id}</p>
            <p><strong>Customer Name:</strong> ${data.customer_name}</p>
            <p><strong>Email:</strong> ${data.email}</p>
            <p><strong>Room Category:</strong> ${data.category}</p>
            <p><strong>Room Number:</strong> ${data.room_number}</p>
            <p><strong>Check-in:</strong> ${data.check_in}</p>
            <p><strong>Check-out:</strong> ${data.check_out}</p>
            <p><strong>Total Amount:</strong> ₹${data.total_amount}</p>
            <p><strong>Payment Status:</strong> ${data.payment_status}</p>
            <p><strong>Booking Status:</strong> ${data.booking_status}</p>

            ${data.booking_status !== "Cancelled" ? `
                <button onclick="cancelBooking(${data.id})">
                    Cancel Booking
                </button>
            ` : "<p>This reservation is cancelled.</p>"}
        `;

    } catch (error) {
        result.textContent = error.message;
    }
}

// Cancel a reservation
async function cancelBooking(bookingId) {

    const result =
        document.getElementById("bookingDetailsResult");

    if (!confirm("Are you sure you want to cancel this reservation?")) {
        return;
    }

    try {

        const response = await fetch(
            `/api/bookings/${bookingId}/cancel`,
            {
                method: "PATCH"
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Cancellation failed.");
        }

        result.innerHTML = `
            <h3>Reservation Cancelled!</h3>
            <p>Booking ID: ${data.booking_id}</p>
            <p>Booking Status: ${data.booking_status}</p>
        `;

    } catch (error) {
        result.textContent = error.message;
    }
}

// Load rooms when page opens
loadRooms();
