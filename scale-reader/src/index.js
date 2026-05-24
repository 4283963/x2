const express = require('express');
const http = require('http');
const WebSocket = require('ws');
const cors = require('cors');
const { SerialPort } = require('serialport');
const ScaleParser = require('./scale-parser');
const MockScale = require('./mock-scale');

const app = express();
app.use(cors());
app.use(express.json());

const PORT = process.env.PORT || 3001;
const USE_MOCK = process.env.USE_MOCK === 'true';
const SERIAL_PORT = process.env.SERIAL_PORT || '/dev/tty.usbserial';
const BAUD_RATE = parseInt(process.env.BAUD_RATE || '9600');
const PROTOCOL = process.env.PROTOCOL || 'default';

const server = http.createServer(app);
const wss = new WebSocket.Server({ server, path: '/ws' });

let currentScaleData = {
  weight: 0,
  unit: 'g',
  stable: false,
  raw: '',
  timestamp: Date.now()
};

let scaleDevice = null;

function safeWeightData(data) {
  if (!data) return currentScaleData;
  const weight = typeof data.weight === 'number' && !isNaN(data.weight) ? data.weight : 0;
  return {
    weight: weight,
    unit: data.unit || 'g',
    stable: data.stable === true,
    raw: data.raw || '',
    timestamp: data.timestamp || Date.now()
  };
}

function initScale() {
  if (USE_MOCK) {
    console.log('使用模拟电子秤模式');
    scaleDevice = new MockScale({ path: 'MOCK', initialWeight: 0, fluctuation: true });
    scaleDevice.open();

    scaleDevice.on('data', (data) => {
      currentScaleData = safeWeightData(data);
      broadcastWeight(currentScaleData);
    });

    return;
  }

  console.log(`尝试连接串口: ${SERIAL_PORT}, 波特率: ${BAUD_RATE}, 协议: ${PROTOCOL}`);

  try {
    scaleDevice = new SerialPort({
      path: SERIAL_PORT,
      baudRate: BAUD_RATE,
      dataBits: 8,
      stopBits: 1,
      autoOpen: false
    });

    const parser = new ScaleParser({ protocol: PROTOCOL });
    scaleDevice.pipe(parser);

    scaleDevice.on('open', () => {
      console.log(`串口已连接: ${SERIAL_PORT}`);
    });

    scaleDevice.on('error', (err) => {
      console.error('串口错误:', err.message);
    });

    scaleDevice.on('close', () => {
      console.log('串口已断开');
    });

    parser.on('data', (data) => {
      currentScaleData = safeWeightData(data);
      broadcastWeight(currentScaleData);
    });

    scaleDevice.open();
  } catch (err) {
    console.error('串口初始化失败:', err.message);
  }
}

function broadcastWeight(data) {
  wss.clients.forEach((client) => {
    if (client.readyState === WebSocket.OPEN) {
      client.send(JSON.stringify({ type: 'weight', data }));
    }
  });
}

wss.on('connection', (ws, req) => {
  console.log('WebSocket 客户端已连接');

  ws.send(JSON.stringify({
    type: 'weight',
    data: currentScaleData
  }));

  ws.on('message', (message) => {
    try {
      const msg = JSON.parse(message.toString());
      if (msg.type === 'command') {
        console.log('收到命令:', msg);
      }
    } catch (err) {
      console.error('消息解析错误:', err);
    }
  });

  ws.on('close', () => {
    console.log('WebSocket 客户端已断开');
  });
});

app.get('/api/weight', (req, res) => {
  res.json(currentScaleData);
});

app.get('/api/ports', async (req, res) => {
  try {
    const ports = await SerialPort.list();
    res.json(ports);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.get('/api/status', (req, res) => {
  res.json({
    mockMode: USE_MOCK,
    port: SERIAL_PORT,
    baudRate: BAUD_RATE,
    connected: scaleDevice ? scaleDevice.isOpen || scaleDevice.isOpen === undefined : false,
    currentWeight: currentScaleData
  });
});

app.post('/api/mock/set-weight', (req, res) => {
  if (!USE_MOCK || !scaleDevice) {
    return res.status(400).json({ error: '仅在模拟模式下可用' });
  }

  const { weight, stable } = req.body;
  if (weight !== undefined && typeof weight === 'number' && !isNaN(weight) && weight >= 0) {
    scaleDevice.setWeight(weight, stable !== false);
    res.json({ success: true, currentWeight: scaleDevice.currentWeight });
  } else if (weight !== undefined) {
    res.status(400).json({ error: 'weight 参数必须是大于等于0的有效数字' });
  } else {
    res.status(400).json({ error: '缺少 weight 参数' });
  }
});

server.listen(PORT, () => {
  console.log(`称重服务已启动: http://localhost:${PORT}`);
  console.log(`WebSocket 地址: ws://localhost:${PORT}/ws`);
  initScale();
});
