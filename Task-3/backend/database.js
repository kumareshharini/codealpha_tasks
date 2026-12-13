
const Database = require("better-sqlite3");
const path = require("path");

// Connect to SQLite database
const db = new Database(
    path.join(__dirname, "hotel.db")
);

// Enable foreign key constraints
db.pragma("foreign_keys = ON");

// Create Rooms table
db.exec(`
    CREATE TABLE IF NOT EXISTS rooms (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        room_number TEXT UNIQUE,
        category TEXT NOT NULL,
        price REAL NOT NULL,
        available INTEGER DEFAULT 1
    )
`);

// Create Bookings table
db.exec(`
    CREATE TABLE IF NOT EXISTS bookings (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        customer_name TEXT NOT NULL,
        email TEXT NOT NULL,
        room_id INTEGER,
        check_in TEXT NOT NULL,
        check_out TEXT NOT NULL,
        total_amount REAL NOT NULL,
        payment_status TEXT DEFAULT 'Pending',
        booking_status TEXT DEFAULT 'Confirmed',
        FOREIGN KEY (room_id) REFERENCES rooms(id)
    )
`);

// Insert sample rooms
const insertRoom = db.prepare(`
    INSERT OR IGNORE INTO rooms
    (room_number, category, price, available)
    VALUES (?, ?, ?, 1)
`);

const rooms = [
    ["101", "Standard", 1500],
    ["102", "Standard", 1500],
    ["201", "Deluxe", 2500],
    ["202", "Deluxe", 2500],
    ["301", "Suite", 4000],
    ["302", "Suite", 4000]
];

const insertRooms = db.transaction((roomList) => {
    for (const room of roomList) {
        insertRoom.run(...room);
    }
});

insertRooms(rooms);

console.log("Hotel database initialized successfully!");

module.exports = db;
