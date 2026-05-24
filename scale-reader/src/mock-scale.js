const EventEmitter = require('events');

class MockScale extends EventEmitter {
  constructor(options = {}) {
    super();
    this.path = options.path || 'MOCK';
    this.baudRate = options.baudRate || 9600;
    this.isOpen = false;
    this.currentWeight = options.initialWeight || 0;
    this.stable = true;
    this.interval = null;
    this.fluctuation = options.fluctuation !== undefined ? options.fluctuation : true;
  }

  open(callback) {
    this.isOpen = true;
    this.startSending();
    if (callback) callback(null);
  }

  close(callback) {
    this.isOpen = false;
    if (this.interval) {
      clearInterval(this.interval);
      this.interval = null;
    }
    if (callback) callback(null);
  }

  setWeight(weight, stable = true) {
    if (typeof weight !== 'number' || isNaN(weight)) {
      weight = 0;
    }
    this.currentWeight = weight;
    this.stable = stable;
  }

  startSending() {
    this.interval = setInterval(() => {
      if (!this.isOpen) return;

      let weight = this.currentWeight;
      if (typeof weight !== 'number' || isNaN(weight)) {
        weight = 0;
      }
      if (this.fluctuation && weight > 0) {
        weight = this.currentWeight + (Math.random() - 0.5) * 0.01;
      }

      const safeWeight = parseFloat(weight.toFixed(3));
      const data = {
        weight: isNaN(safeWeight) ? 0 : safeWeight,
        unit: 'g',
        stable: this.stable,
        raw: `ST ${(isNaN(safeWeight) ? 0 : safeWeight).toFixed(3)} g`,
        timestamp: Date.now()
      };

      this.emit('data', data);
    }, 200);
  }
}

module.exports = MockScale;
