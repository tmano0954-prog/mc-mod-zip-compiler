const loaderSelect = document.getElementById('loaderSelect');
const versionSelect = document.getElementById('versionSelect');
const zipInput = document.getElementById('zipInput');
const uploadBtn = document.getElementById('uploadBtn');
const downloadBtn = document.getElementById('downloadBtn');

const term = new Terminal({
  cursorBlink: true,
  fontFamily: 'monospace',
  fontSize: 14,
  theme: { background: '#000000', foreground: '#e6edf3' }
});
const fitAddon = new FitAddon.FitAddon();
term.loadAddon(fitAddon);
term.open(document.getElementById('terminal-container'));
fitAddon.fit();
window.addEventListener('resize', () => fitAddon.fit());

let versionsData = {};
let socket = null;

async function loadVersions() {
  const res = await fetch('versions.json');
  versionsData = await res.json();

  loaderSelect.innerHTML = '';
  Object.keys(versionsData).forEach((loader) => {
    const opt = document.createElement('option');
    opt.value = loader;
    opt.textContent = loader;
    loaderSelect.appendChild(opt);
  });

  populateMcVersions();
}

function populateMcVersions() {
  const loader = loaderSelect.value;
  versionSelect.innerHTML = '';
  (versionsData[loader] || []).forEach((item) => {
    const opt = document.createElement('option');
    opt.value = item.mc;
    opt.textContent = `${item.mc} (Gradle ${item.gradle}, JDK ${item.java})`;
    opt.dataset.gradle = item.gradle;
    opt.dataset.java = item.java;
    versionSelect.appendChild(opt);
  });
}

loaderSelect.addEventListener('change', populateMcVersions);

function connectTerminal(sessionId, loader, mc, gradle, java) {
  if (socket) socket.close();

  const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:';
  const params = new URLSearchParams({ sessionId, loader, mc, gradle, java });
  socket = new WebSocket(`${protocol}//${location.host}/terminal?${params}`);

  socket.onopen = () => {
    term.clear();
    term.writeln(`\x1b[32mConnected to Docker shell [${loader} ${mc}]\x1b[0m`);
  };

  socket.onmessage = (event) => {
    term.write(event.data);
    if (event.data.includes('__BUILD_DONE__:')) {
      downloadBtn.href = `/api/download/${sessionId}`;
      downloadBtn.classList.remove('hidden');
    }
  };

  socket.onclose = () => {
    term.writeln('\r\n\x1b[33m[Shell disconnected]\x1b[0m');
  };

  term.onData((data) => {
    if (socket && socket.readyState === WebSocket.OPEN) {
      socket.send(data);
    }
  });
}

uploadBtn.addEventListener('click', async () => {
  const file = zipInput.files[0];
  if (!file) {
    alert('Please select a mod .zip file first.');
    return;
  }

  downloadBtn.classList.add('hidden');
  const selected = versionSelect.options[versionSelect.selectedIndex];

  const formData = new FormData();
  formData.append('modzip', file);

  const res = await fetch('/api/upload', { method: 'POST', body: formData });
  const { sessionId } = await res.json();

  connectTerminal(
    sessionId,
    loaderSelect.value,
    selected.value,
    selected.dataset.gradle,
    selected.dataset.java
  );
});

loadVersions();
