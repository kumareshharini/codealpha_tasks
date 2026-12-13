
const express = require("express");
const path = require("path");
const db = require("./database");

const Room = require("./models/Room");
const Booking = require("./models/Booking");

const app = express();
const PORT = 3000;

// Middleware
app.use(express.json());

// Connect frontend
app.use(express.static(path.join(__dirname, "../frontend")));

// Test backend
app.get("/api", (req, res) => {
    res.json({
        message: "Hotel Reservation System API is running!"
    });
});

// Get all hotel rooms using Room class
app.get("/api/rooms", (req, res) => {
    try {
        const rooms = db.prepare(
            "SELECT * FROM rooms"
        ).all();

        const roomObjects = rooms.map(room =>
            new Room(
                room.id,
                room.room_number,
                room.category,
                room.price,
                room.available
            ).getRoomDetails()
        );

        res.json(roomObjects);

    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// Get rooms available for selected dates
app.get("/api/available-rooms", (req, res) => {
    try {
        const { check_in, check_out, category } = req.query;

        if (!check_in || !check_out) {
            return res.status(400).json({
                message: "Please provide check-in and check-out dates."
            });
        }

        const start = new Date(check_in + "T00:00:00Z");
        const end = new Date(check_out + "T00:00:00Z");

        if (
            !Number.isFinite(start.getTime()) ||
            !Number.isFinite(end.getTime()) ||
            start.toISOString().slice(0, 10) !== check_in ||
            end.toISOString().slice(0, 10) !== check_out ||
            check_out <= check_in
        ) {
            return res.status(400).json({
                message: "Please provide valid booking dates."
            });
        }

        let query = `
            SELECT * FROM rooms
            WHERE available = 1
            AND id NOT IN (
                SELECT room_id FROM bookings
                WHERE booking_status != 'Cancelled'
                AND check_in < ?
                AND check_out > ?
            )
        `;

        const params = [check_out, check_in];

        if (category && category !== "All") {
            query += " AND category = ?";
            params.push(category);
        }

        const rooms = db.prepare(query).all(...params);

        const roomObjects = rooms.map(room =>
            new Room(
                room.id,
                room.room_number,
                room.category,
                room.price,
                room.available
            ).getRoomDetails()
        );

        res.json(roomObjects);

    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: "Unable to check room availability."
        });
    }
});

// Get all bookings using Booking class
app.get("/api/bookings", (req, res) => {
    try {
        const bookings = db.prepare(`
            SELECT *
            FROM bookings
            ORDER BY id DESC
        `).all();

        const bookingObjects = bookings.map(booking =>
            new Booking(
                booking.id,
                booking.customer_name,
                booking.email,
                booking.room_id,
                booking.check_in,
                booking.check_out,
                booking.total_amount,
                booking.payment_status,
                booking.booking_status
            ).getBookingDetails()
        );

        res.json(bookingObjects);

    } catch (error) {
        console.error(error);
        res.status(500).json({ error: error.message });
    }
});

// Create a new room reservation
app.post("/api/bookings", (req, res) => {
    try {
        const {
            customer_name,
            email,
            room_id,
            check_in,
            check_out
        } = req.body;

        if (!customer_name || !email || !room_id ||
            !check_in || !check_out) {
            return res.status(400).json({
                message: "Please fill in all booking details."
            });
        }

        // Validate dates
        const start = new Date(check_in);
        const end = new Date(check_out);

        if (
            !Number.isFinite(start.getTime()) ||
            !Number.isFinite(end.getTime()) ||
            start.toISOString().slice(0, 10) !== check_in ||
            end.toISOString().slice(0, 10) !== check_out ||
            check_in < new Date().toISOString().slice(0, 10) ||
            check_out <= check_in
        ) {
            return res.status(400).json({
                message: "Please select valid booking dates."
            });
        }

        // Find selected room
        const roomData = db.prepare(
            "SELECT * FROM rooms WHERE id = ?"
        ).get(room_id);

        if (!roomData) {
            return res.status(404).json({
                message: "Room not found."
            });
        }

        const room = new Room(
            roomData.id,
            roomData.room_number,
            roomData.category,
            roomData.price,
            roomData.available
        );

        // Check overlapping reservations
        const existingBooking = db.prepare(`
            SELECT id FROM bookings
            WHERE room_id = ?
            AND booking_status != 'Cancelled'
            AND check_in < ?
            AND check_out > ?
        `).get(room_id, check_out, check_in);

        if (existingBooking) {
            return res.status(409).json({
                message: "This room is already booked for those dates."
            });
        }

        // Calculate total amount
        const startDate = new Date(check_in + "T00:00:00Z");
        const endDate = new Date(check_out + "T00:00:00Z");

        const nights = (endDate - startDate) /
            (1000 * 60 * 60 * 24);

        const total_amount = nights * room.price;

        // Create Booking object
        const newBooking = new Booking(
            null,
            customer_name.trim(),
            email.trim(),
            room_id,
            check_in,
            check_out,
            total_amount,
            "Pending",
            "Pending Payment"
        );

        // Save reservation in database
        const result = db.prepare(`
            INSERT INTO bookings (
                customer_name,
                email,
                room_id,
                check_in,
                check_out,
                total_amount,
                payment_status,
                booking_status
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        `).run(
            newBooking.customer_name,
            newBooking.email,
            newBooking.room_id,
            newBooking.check_in,
            newBooking.check_out,
            newBooking.total_amount,
            newBooking.payment_status,
            newBooking.booking_status
        );

        res.status(201).json({
            message: "Reservation created successfully!",
            booking_id: result.lastInsertRowid,
            room_number: room.room_number,
            category: room.category,
            nights: nights,
            total_amount: total_amount,
            payment_status: newBooking.payment_status,
            booking_status: newBooking.booking_status
        });

    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: "Unable to create reservation."
        });
    }
});

// Simulate payment for a reservation
app.post("/api/bookings/:id/pay", (req, res) => {
    try {
        const bookingId = Number(req.params.id);

        const booking = db.prepare(
            "SELECT * FROM bookings WHERE id = ?"
        ).get(bookingId);

        if (!booking) {
            return res.status(404).json({
                message: "Booking not found."
            });
        }

        if (booking.booking_status === "Cancelled") {
            return res.status(400).json({
                message: "This booking has been cancelled."
            });
        }

        if (booking.payment_status === "Paid") {
            return res.status(400).json({
                message: "Payment has already been completed."
            });
        }

        db.prepare(`
            UPDATE bookings
            SET payment_status = 'Paid',
                booking_status = 'Confirmed'
            WHERE id = ?
        `).run(bookingId);

        res.json({
            message: "Demo payment successful!",
            booking_id: bookingId,
            payment_status: "Paid",
            booking_status: "Confirmed"
        });

    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: "Payment processing failed."
        });
    }
});

// Get booking details using Booking ID
app.get("/api/bookings/:id", (req, res) => {
    try {
        const bookingId = Number(req.params.id);

        const bookingData = db.prepare(`
            SELECT
                bookings.*,
                rooms.room_number,
                rooms.category,
                rooms.price
            FROM bookings
            JOIN rooms ON bookings.room_id = rooms.id
            WHERE bookings.id = ?
        `).get(bookingId);

        if (!bookingData) {
            return res.status(404).json({
                message: "Booking not found."
            });
        }

        const booking = new Booking(
            bookingData.id,
            bookingData.customer_name,
            bookingData.email,
            bookingData.room_id,
            bookingData.check_in,
            bookingData.check_out,
            bookingData.total_amount,
            bookingData.payment_status,
            bookingData.booking_status
        );

        res.json({
            ...booking.getBookingDetails(),
            room_number: bookingData.room_number,
            category: bookingData.category,
            price: bookingData.price
        });

    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: "Unable to retrieve booking details."
        });
    }
});

// Cancel a reservation
app.patch("/api/bookings/:id/cancel", (req, res) => {
    try {
        const bookingId = Number(req.params.id);

        if (!Number.isInteger(bookingId) || bookingId < 1) {
            return res.status(400).json({
                message: "Invalid booking ID."
            });
        }

        const bookingData = db.prepare(
            "SELECT * FROM bookings WHERE id = ?"
        ).get(bookingId);

        if (!bookingData) {
            return res.status(404).json({
                message: "Booking not found."
            });
        }

        const booking = new Booking(
            bookingData.id,
            bookingData.customer_name,
            bookingData.email,
            bookingData.room_id,
            bookingData.check_in,
            bookingData.check_out,
            bookingData.total_amount,
            bookingData.payment_status,
            bookingData.booking_status
        );

        if (booking.booking_status === "Cancelled") {
            return res.status(400).json({
                message: "This booking is already cancelled."
            });
        }

        // Cancel using Booking class method
        booking.cancelBooking();

        db.prepare(`
            UPDATE bookings
            SET booking_status = ?
            WHERE id = ?
        `).run(booking.booking_status, bookingId);

        res.json({
            message: "Reservation cancelled successfully!",
            booking_id: bookingId,
            booking_status: booking.booking_status
        });

    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: "Unable to cancel reservation."
        });
    }
});

// Start server
app.listen(PORT, () => {
    console.log(
        `Hotel Reservation System running at http://localhost:${PORT}`
    );
});
