
class Room {

    constructor(id, room_number, category, price, available) {
        this.id = id;
        this.room_number = room_number;
        this.category = category;
        this.price = price;
        this.available = available;
    }

    getRoomDetails() {
        return {
            id: this.id,
            room_number: this.room_number,
            category: this.category,
            price: this.price,
            available: this.available
        };
    }

    isAvailable() {
        return this.available === 1;
    }
}

module.exports = Room;
