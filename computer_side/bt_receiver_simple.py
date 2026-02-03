#!/usr/bin/env python3
"""
Bluetooth Keyboard Receiver - Computer Side (macOS/Windows/Linux)
Receives text via Bluetooth RFCOMM/SPP from Android and simulates keyboard input.

For macOS: Uses LightBlue or runs as RFCOMM server
For Windows: Uses incoming Bluetooth COM port

Requirements:
    pip install pyautogui pyperclip

macOS Notes:
    - Grant Terminal/IDE "Accessibility" permission in System Settings > Privacy & Security
    - Pair your Android device first via Bluetooth settings

Usage:
    # Using virtual environment
    source venv/bin/activate  # On Windows: venv\Scripts\activate
    python bt_receiver_simple.py --mode server

Author: Claude Code Assistant
"""

import sys
import time
import struct
import socket
import argparse
import platform
import threading

# Platform detection
IS_MACOS = platform.system() == 'Darwin'
IS_WINDOWS = platform.system() == 'Windows'
IS_LINUX = platform.system() == 'Linux'

try:
    import pyautogui
    import pyperclip
except ImportError as e:
    print("Error: Missing required libraries.")
    print("Please install: pip install pyautogui pyperclip")
    print(f"Details: {e}")
    sys.exit(1)

# Configure pyautogui
pyautogui.FAILSAFE = True
pyautogui.PAUSE = 0.01


# Standard SPP UUID
SPP_UUID = "00001101-0000-1000-8000-00805F9B34FB"


def simulate_typing(text):
    """Simulate typing the received text."""
    print(f"[INPUT] Simulating: {text[:50]}{'...' if len(text) > 50 else ''}")

    try:
        # Check if text contains non-ASCII characters (Chinese, etc.)
        is_unicode = any(ord(c) > 127 for c in text)

        if is_unicode:
            # Strategy for Chinese/Unicode: Use clipboard paste
            print("  -> Using clipboard method for Unicode text")

            # Copy text to clipboard
            pyperclip.copy(text)
            time.sleep(0.05)

            if IS_MACOS:
                # macOS: Cmd+V
                pyautogui.keyDown('command')
                pyautogui.keyDown('v')
                pyautogui.keyUp('v')
                pyautogui.keyUp('command')
            else:
                # Windows/Linux: Ctrl+V
                pyautogui.keyDown('ctrl')
                pyautogui.keyDown('v')
                pyautogui.keyUp('v')
                pyautogui.keyUp('ctrl')

            time.sleep(0.05)

        else:
            # Strategy for ASCII: Direct typing
            print("  -> Using direct typing for ASCII text")
            pyautogui.typewrite(text, interval=0.01)

        print("  -> Input simulation complete")

    except Exception as e:
        print(f"  -> Error during simulation: {e}")


class BluetoothReceiver:
    """Simple Bluetooth RFCOMM server."""

    def __init__(self, port=1):
        self.port = port
        self.running = False
        self.sock = None
        self.client_sock = None

    def start(self, callback):
        """Start listening for connections."""
        print("=" * 60)
        print("Bluetooth Keyboard Receiver")
        print("=" * 60)
        print()
        print("Mode: RFCOMM Socket Server")
        print("Port:", self.port)
        print()
        print("IMPORTANT: Make sure your Android phone is paired with this computer!")
        print()

        try:
            # Create Bluetooth socket
            self.sock = socket.socket(socket.AF_BLUETOOTH, socket.SOCK_STREAM, socket.BTPROTO_RFCOMM)
            self.sock.bind(("", self.port))
            self.sock.listen(1)

            print("Waiting for Android connection...")
            print("(Open the Bluetooth Keyboard app on your phone and connect SPP)")
            print()

            self.running = True

            while self.running:
                try:
                    self.sock.settimeout(1.0)  # Allow checking for stop
                    client_sock, client_info = self.sock.accept()
                    self.client_sock = client_sock

                    print(f"[CONN] Android connected from: {client_info}")
                    self._handle_client(client_sock, callback)

                except socket.timeout:
                    continue
                except Exception as e:
                    if self.running:
                        print(f"[ERROR] Connection error: {e}")

        except Exception as e:
            print(f"[ERROR] Failed to start server: {e}")
            print()
            print("TROUBLESHOOTING:")
            print("- On macOS: Bluetooth socket might require additional setup")
            print("- On Windows: Try using a COM port instead")
            print("- Make sure Bluetooth is enabled on this computer")

    def _handle_client(self, sock, callback):
        """Handle client connection."""
        try:
            buffer = b""

            while self.running:
                try:
                    sock.settimeout(0.5)
                    data = sock.recv(1024)

                    if not data:
                        break

                    buffer += data

                    # Process complete messages
                    while len(buffer) >= 4:
                        msg_len = struct.unpack(">I", buffer[:4])[0]

                        if len(buffer) < 4 + msg_len:
                            break

                        text = buffer[4:4+msg_len].decode('utf-8')
                        callback(text)

                        buffer = buffer[4+msg_len:]

                except socket.timeout:
                    continue
                except Exception as e:
                    print(f"[ERROR] Handle client error: {e}")
                    break

        finally:
            try:
                sock.close()
            except:
                pass
            self.client_sock = None
            print("[DISC] Android disconnected")

    def stop(self):
        """Stop the server."""
        self.running = False
        try:
            if self.client_sock:
                self.client_sock.close()
            if self.sock:
                self.sock.close()
        except:
            pass


def main():
    parser = argparse.ArgumentParser(description="Bluetooth Keyboard Receiver")
    parser.add_argument('--port', '-p', type=int, default=1, help='RFCOMM port (default: 1)')
    args = parser.parse_args()

    receiver = BluetoothReceiver(port=args.port)

    try:
        receiver.start(callback=simulate_typing)
    except KeyboardInterrupt:
        print("\n[EXIT] Shutting down...")
    finally:
        receiver.stop()
        print("Goodbye!")


if __name__ == "__main__":
    main()
