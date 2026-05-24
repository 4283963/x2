const { Transform } = require('stream');

class ScaleParser extends Transform {
  constructor(options = {}) {
    super({ ...options, readableObjectMode: true, writableObjectMode: false });
    this.buffer = Buffer.alloc(0);
    this.config = {
      dataBits: options.dataBits || 8,
      stopBits: options.stopBits || 1,
      baudRate: options.baudRate || 9600,
      protocol: options.protocol || 'default'
    };
  }

  _transform(chunk, encoding, callback) {
    this.buffer = Buffer.concat([this.buffer, chunk]);

    while (this.buffer.length >= 12) {
      let weight = null;

      if (this.config.protocol === 'yaohua') {
        weight = this.parseYaoHua(this.buffer);
      } else if (this.config.protocol === 'mettler') {
        weight = this.parseMettler(this.buffer);
      } else {
        weight = this.parseDefault(this.buffer);
      }

      if (weight !== null) {
        this.push(weight);
        this.buffer = this.buffer.slice(12);
      } else {
        this.buffer = this.buffer.slice(1);
      }
    }

    callback();
  }

  parseDefault(buf) {
    try {
      const str = buf.toString('ascii', 0, 12).trim();
      const match = str.match(/(-?\d+\.?\d*)/);
      if (match) {
        const value = parseFloat(match[1]);
        if (isNaN(value)) return null;
        const unit = this.extractUnit(str);
        const stable = !str.includes('?') && !str.includes('M');
        return {
          weight: value,
          unit: unit,
          stable: stable,
          raw: str,
          timestamp: Date.now()
        };
      }
    } catch (e) {
      return null;
    }
    return null;
  }

  parseYaoHua(buf) {
    try {
      const str = buf.toString('ascii', 0, 12).trim();
      const match = str.match(/(ST|US|NT)\s*([+-]?\d+\.?\d*)\s*(kg|g|mg|lb)?/i);
      if (match) {
        const status = match[1].toUpperCase();
        const value = parseFloat(match[2]);
        if (isNaN(value)) return null;
        const unit = match[3] || 'kg';
        return {
          weight: value,
          unit: unit,
          stable: status === 'ST',
          raw: str,
          timestamp: Date.now()
        };
      }
    } catch (e) {
      return null;
    }
    return null;
  }

  parseMettler(buf) {
    try {
      const str = buf.toString('ascii', 0, 12).trim();
      const match = str.match(/S\s*([+-]?\d+\.?\d*)\s*(kg|g|mg|lb)?/i);
      if (match) {
        const value = parseFloat(match[1]);
        if (isNaN(value)) return null;
        const unit = match[2] || 'g';
        return {
          weight: value,
          unit: unit,
          stable: str.startsWith('S'),
          raw: str,
          timestamp: Date.now()
        };
      }
    } catch (e) {
      return null;
    }
    return null;
  }

  extractUnit(str) {
    const units = ['kg', 'g', 'mg', 'lb', 'oz'];
    const lower = str.toLowerCase();
    for (const unit of units) {
      if (lower.includes(unit)) return unit;
    }
    return 'g';
  }
}

module.exports = ScaleParser;
