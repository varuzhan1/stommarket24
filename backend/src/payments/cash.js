// Cash on delivery: nothing to charge online, the courier collects payment.
export default {
  id: 'cash',
  online: false,
  async createPayment() {
    return { status: 'pending' };
  },
};
