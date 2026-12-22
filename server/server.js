const express = require('express');
const http = require('http');
const WebSocket = require('ws');
const multer = require('multer');
const pty = require('node-pty');
const path = require('path');
const fs = require('fs');
const crypto = require('crypto');

const app = express();
const server = http.createServer(app);
const wss = new WebSocket.Server({ server, path: '/terminal' });

const UPLOADS_DIR = path.join(__dirname, 'uploads');
fs.mkdirSync(UPLOADS_DIR, { recursive: true });

app.use(express.static(path.join(__dirname, '..', 'public')));

const storage = multer.diskStorage({
  destination: (req, file, cb) => {
    const id = crypto.randomBytes(6).toString('hex');
    const dir = path.join(UPLOADS_DIR, id);
    fs.mkdirSync(dir, { recursive: true });
    req.sessionId = id;
    cb(null, dir);
  },
  filename: (req, file, cb) => cb(null, 'mod.zip')
});

const upload = multer({ storage });

app.post('/api/upload', upload.single('modzip'), (req, res) => {
  res.json({ sessionId: req.sessionId });
});

app.get('/api/download/:sessionId', (req, res) => {
  const libsDir = path.join(UPLOADS_DIR, req.params.sessionId, 'out');
  if (!fs.existsSync(libsDir)) {
    return res.status(404).send('No compiled JAR found yet.');
  }
  const jars = fs.readdirSync(libsDir).filter((f) => f.endsWith('.jar'));
  if (jars.length === 0) {
    return res.status(404).send('No .jar file available.');
  }
  res.download(path.join(libsDir, jars[0]));
});

wss.on('connection', (ws, req) => {
  const url = new URL(req.url, `http://${req.headers.host}`);
  const sessionId = url.searchParams.get('sessionId');
  const loader = url.searchParams.get('loader') || 'Fabric';
  const mc = url.searchParams.get('mc') || '1.21.1';
  const gradle = url.searchParams.get('gradle') || '8.10';
  const java = url.searchParams.get('java') || '21';

  const hostSessionDir = path.join(UPLOADS_DIR, sessionId || '');
  if (!sessionId || !fs.existsSync(hostSessionDir)) {
    ws.send('\r\nInvalid session. Upload a .zip first.\r\n');
    ws.close();
    return;
  }

  const shell = pty.spawn('docker', [
    'run', '--rm', '-it',
    '--memory=2g', '--cpus=1',
    '-v', `${hostSessionDir}:/workspace`,
    '-e', `MC_LOADER=${loader}`,
    '-e', `MC_VERSION=${mc}`,
    '-e', `DEFAULT_GRADLE=${gradle}`,
    '-e', `DEFAULT_JAVA=${java}`,
    'mc-mod-compiler'
  ], {
    name: 'xterm-color',
    cols: 80,
    rows: 24,
    env: process.env
  });

  shell.onData((data) => {
    if (ws.readyState === WebSocket.OPEN) ws.send(data);
  });

  ws.on('message', (msg) => shell.write(msg.toString()));

  ws.on('close', () => {
    shell.kill();
  });
});

const PORT = process.env.PORT || 3000;
server.listen(PORT, () => {
  console.log(`MC Mod Compiler running on http://localhost:${PORT}`);
});
