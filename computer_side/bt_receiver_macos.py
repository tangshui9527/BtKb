#!/usr/bin/env python3
"""
Bluetooth Keyboard Receiver - SUPER SIMPLE VERSION
No Bluetooth SPP setup needed! Just run this and scan the QR code!

Requirements:
    pip3 install pyautogui pyperclip qrcode pillow

Usage:
    python3 simple_receiver.py

Then scan the QR code with your phone's camera!
"""

import socket
import subprocess
import sys
import time
import threading
import urllib.parse
from http.server import HTTPServer, BaseHTTPRequestHandler
import io

try:
    import pyautogui
    import pyperclip
except ImportError:
    print("Installing required packages...")
    subprocess.check_call([sys.executable, "-m", "pip", "install", "pyautogui", "pyperclip"])
    import pyautogui
    import pyperclip

try:
    import qrcode
except ImportError:
    print("Installing qrcode...")
    subprocess.check_call([sys.executable, "-m", "pip", "install", "qrcode[pil]"])
    import qrcode

# Configure pyautogui
pyautogui.FAILSAFE = True
pyautogui.PAUSE = 0.01

# Global variable to store received text
received_text = ""

def get_local_ip():
    """Get the local IP address."""
    try:
        # Connect to a remote address to determine local IP
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(("8.8.8.8", 80))
        ip = s.getsockname()[0]
        s.close()
        return ip
    except:
        return "127.0.0.1"


def type_text(text):
    """Type the received text."""
    global received_text
    received_text = text

    print(f"\n[RECEIVED] {text[:80]}{'...' if len(text) > 80 else ''}")
    print("[TYPING...]", end="", flush=True)

    try:
        # Check if text contains non-ASCII characters (Chinese, etc.)
        is_unicode = any(ord(c) > 127 for c in text)

        if is_unicode:
            # Strategy for Chinese/Unicode: Use clipboard paste
            pyperclip.copy(text)
            time.sleep(0.05)

            # Get platform
            import platform
            if platform.system() == 'Darwin':  # macOS
                pyautogui.keyDown('command')
                pyautogui.keyDown('v')
                pyautogui.keyUp('v')
                pyautogui.keyUp('command')
            else:  # Windows/Linux
                pyautogui.keyDown('ctrl')
                pyautogui.keyDown('v')
                pyautogui.keyUp('v')
                pyautogui.keyUp('ctrl')

            time.sleep(0.05)
        else:
            # Strategy for ASCII: Direct typing
            pyautogui.typewrite(text, interval=0.01)

        print(" [DONE]")

    except Exception as e:
        print(f" [ERROR: {e}]")


class RequestHandler(BaseHTTPRequestHandler):
    """HTTP request handler."""

    def log_message(self, format, *args):
        # Suppress log messages
        pass

    def do_GET(self):
        """Handle GET requests."""
        if self.path == '/':
            self.send_response(200)
            self.send_header('Content-type', 'text/html; charset=utf-8')
            self.end_headers()
            self.wfile.write(HTML_PAGE.encode('utf-8'))

        elif self.path.startswith('/send'):
            # Parse query parameters
            parsed = urllib.parse.urlparse(self.path)
            params = urllib.parse.parse_qs(parsed.query)

            if 'text' in params:
                text = params['text'][0]
                # Type the text in a separate thread
                threading.Thread(target=type_text, args=(text,), daemon=True).start()

                self.send_response(200)
                self.send_header('Content-type', 'application/json')
                self.end_headers()
                self.wfile.write(b'{"status": "ok"}')
            else:
                self.send_response(400)
                self.send_header('Content-type', 'application/json')
                self.end_headers()
                self.wfile.write(b'{"status": "error", "message": "No text provided"}')
        else:
            self.send_response(404)
            self.end_headers()


# Simple HTML page for the phone
HTML_PAGE = '''<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Bluetooth Keyboard</title>
    <style>
        * { box-sizing: border-box; }
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            margin: 0;
            padding: 20px;
            background: #f5f5f5;
        }
        h1 {
            text-align: center;
            color: #333;
            font-size: 24px;
            margin-bottom: 10px;
        }
        .subtitle {
            text-align: center;
            color: #666;
            font-size: 14px;
            margin-bottom: 20px;
        }
        .card {
            background: white;
            border-radius: 12px;
            padding: 16px;
            margin-bottom: 16px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
        }
        .card-title {
            font-weight: 600;
            color: #333;
            margin-bottom: 12px;
            font-size: 16px;
        }
        textarea {
            width: 100%;
            height: 120px;
            padding: 12px;
            border: 1px solid #ddd;
            border-radius: 8px;
            font-size: 16px;
            resize: vertical;
            font-family: inherit;
        }
        textarea:focus {
            outline: none;
            border-color: #007AFF;
        }
        .btn {
            width: 100%;
            padding: 14px;
            border: none;
            border-radius: 8px;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.2s;
        }
        .btn-primary {
            background: #007AFF;
            color: white;
        }
        .btn-primary:hover {
            background: #0056b3;
        }
        .btn-primary:disabled {
            background: #ccc;
            cursor: not-allowed;
        }
        .btn-secondary {
            background: #34C759;
            color: white;
        }
        .btn-secondary:hover {
            background: #248a3c;
        }
        .status {
            text-align: center;
            padding: 12px;
            border-radius: 8px;
            margin-top: 12px;
            font-size: 14px;
        }
        .status.success {
            background: #d4edda;
            color: #155724;
        }
        .status.error {
            background: #f8d7da;
            color: #721c24;
        }
        .info-box {
            background: #e7f3ff;
            border-left: 4px solid #007AFF;
            padding: 12px;
            margin-bottom: 16px;
            border-radius: 4px;
        }
        .info-box p {
            margin: 0;
            color: #333;
            font-size: 14px;
        }
    </style>
</head>
<body>
    <h1>⌨️ Bluetooth Keyboard</h1>
    <p class="subtitle">Send text from your phone to your computer</p>

    <div class="info-box">
        <p><strong>Connected to:</strong> <span id="serverInfo">{{SERVER_IP}}:{{SERVER_PORT}}</span></p>
    </div>

    <div class="card">
        <div class="card-title">📝 English / ASCII Text</div>
        <textarea id="asciiInput" placeholder="Type English text here...&#10;This will be typed character by character"></textarea>
        <button class="btn btn-primary" onclick="sendText('ascii')">Send as Keystrokes</button>
    </div>

    <div class="card">
        <div class="card-title">🇨🇳 Chinese / Unicode Text</div>
        <textarea id="unicodeInput" placeholder="输入中文...&#10;(Type Chinese here)&#10;This will be pasted via clipboard"></textarea>
        <button class="btn btn-secondary" onclick="sendText('unicode')">Send Chinese (Clipboard)</button>
    </div>

    <div id="status" class="status" style="display: none;"></div>

    <script>
        function showStatus(message, isError = false) {
            const status = document.getElementById('status');
            status.textContent = message;
            status.className = 'status ' + (isError ? 'error' : 'success');
            status.style.display = 'block';
            setTimeout(() => {
                status.style.display = 'none';
            }, 3000);
        }

        async function sendText(type) {
            const input = document.getElementById(type + 'Input');
            const text = input.value.trim();

            if (!text) {
                showStatus('Please enter some text', true);
                return;
            }

            try {
                const response = await fetch('/send?text=' + encodeURIComponent(text));
                const data = await response.json();

                if (data.status === 'ok') {
                    showStatus('Text sent successfully!');
                    input.value = '';
                } else {
                    showStatus('Error: ' + (data.message || 'Unknown error'), true);
                }
            } catch (error) {
                showStatus('Connection error: ' + error.message, true);
            }
        }

        // Prevent zoom on double tap (iOS)
        document.addEventListener('touchstart', function() {}, {passive: true});
    </script>
</body>
</html>
'''