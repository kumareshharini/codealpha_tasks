
class Booking {

    constructor(
        id,
        customer_name,
        email,
        room_id,
        check_in,
        check_out,
        total_amount,
        payment_status,
        booking_status
    ) {
        this.id = id;
        this.customer_name = customer_name;
        this.email = email;
        this.room_id = room_id;
        this.check_in = check_in;
        this.check_out = check_out;
        this.total_amount = total_amount;
        this.payment_status = payment_status;
        this.booking_status = booking_status;
    }

    getBookingDetails() {
        return {
            id: this.id,
            customer_name: this.customer_name,
            email: this.email,
            room_id: this.room_id,
            check_in: this.check_in,
            check_out: this.check_out,
            total_amount: this.total_amount,
            payment_status: this.payment_status,
            booking_status: this.booking_status
        };
    }

    cancelBooking() {
        this.booking_status = "Cancelled";
    }
}

module.exports = Booking;
