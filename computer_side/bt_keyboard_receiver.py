#!/usr/bin/env python3
"""
Bluetooth Keyboard Receiver - Computer Side
Receives text via Bluetooth SPP from Android and simulates keyboard input.

Supports:
- English: Direct typing via pyautogui
- Chinese/Unicode: Clipboard paste method for reliability

Requirements:
    pip install pyautogui pyperclip pyserial

macOS Notes:
    - Grant Terminal/IDE "Accessibility" permission in System Settings > Privacy & Security
    - For Bluetooth serial, pair the Android device first

Windows Notes:
    - COM port will be created when Android connects via Bluetooth
    - Check Device Manager for the correct COM port number

Usage:
    python bt_keyboard_receiver.py

Author: Claude Code Assistant
"""

import sys
import time
import struct
import argparse
import platform
import socket
import os

# Platform detection
IS_MACOS = platform.system() == 'Darwin'
IS_WINDOWS = platform.system() == 'Windows'
IS_LINUX = platform.system() == 'Linux'

try:
    import pyautogui
    import pyperclip
except ImportError:
    print("Error: Missing required libraries.")
    print("Please install: uv pip install pyautogui pyperclip")
    print("Or: pip3 install pyautogui pyperclip")
    sys.exit(1)

# Configure pyautogui
pyautogui.FAILSAFE = True  # Move mouse to corner to abort
pyautogui.PAUSE = 0.01     # Small delay between actions


class BluetoothSPPReceiver:
    """
    Bluetooth SPP (Serial Port Profile) receiver.
    Handles the Bluetooth connection from Android.
    """

    # Standard SPP UUID
    SPP_UUID = "00001101-0000-1000-8000-00805F9B34FB"

    def __init__(self, port=None, baudrate=9600):
        self.port = port
        self.baudrate = baudrate
        self.socket = None
        self.running = False

    def _find_rfcomm_port(self):
        """Find the RFCOMM port for the paired Android device."""
        try:
            import bluetooth
            nearby_devices = bluetooth.discover_devices(lookup_names=True, duration=8)
            print(f"Found {len(nearby_devices)} Bluetooth devices:")
            for addr, name in nearby_devices:
                print(f"  {addr} - {name}")
                # Look for common Android device names or previously paired device
                if any(keyword in name.lower() for keyword in ['android', 'pixel', 'samsung', 'xiaomi', 'oneplus', 'oppo', 'vivo']):
                    print(f"  -> Found potential Android device: {name}")
                    return addr
        except ImportError:
            print("Note: pybluez not installed. Cannot auto-discover Bluetooth devices.")
            print("Please specify the COM port manually.")
        except Exception as e:
            print(f"Error discovering Bluetooth devices: {e}")
        return None

    def start(self, callback):
        """Start listening for Bluetooth connections."""
        print("=" * 50)
        print("Bluetooth Keyboard Receiver")
        print("=" * 50)
        print()

        try:
            import bluetooth
            self._start_rfcomm(bluetooth, callback)
            return
        except ImportError:
            pass

        if IS_MACOS or IS_LINUX:
            if self._start_rfcomm_socket(callback):
                return

        self._start_serial(callback)

    def _start_rfcomm(self, bluetooth, callback):
        """Start RFCOMM server (Linux/Mac with pybluez)."""
        print("Starting RFCOMM server...")
        print(f"UUID: {self.SPP_UUID}")
        print()
        print("Please pair your Android device with this computer first.")
        print("Then open the Bluetooth Keyboard app on your phone and connect.")
        print()

        # Create socket
        self.socket = bluetooth.BluetoothSocket(bluetooth.RFCOMM)
        self.socket.bind(("", bluetooth.PORT_ANY))
        self.socket.listen(1)

        port = self.socket.getsockname()[1]
        print(f"Listening on port {port}")

        # Advertise service
        bluetooth.advertise_service(
            self.socket,
            "BluetoothKeyboard",
            service_id=self.SPP_UUID,
            service_classes=[self.SPP_UUID, bluetooth.SERIAL_PORT_CLASS],
            profiles=[bluetooth.SERIAL_PORT_PROFILE]
        )
        print("Service advertised. Waiting for connection...")
        print()

        self.running = True
        while self.running:
            try:
                client_sock, client_info = self.socket.accept()
                print(f"Connection from: {client_info}")
                self._handle_client(client_sock, callback)
            except Exception as e:
                if self.running:
                    print(f"Error accepting connection: {e}")

    def _start_serial(self, callback):
        """Start serial port listener (Windows USB Bluetooth)."""
        try:
            import serial
            import serial.tools.list_ports
        except ImportError:
            print("Error: Missing required library 'pyserial'.")
            print("Install with: python3 -m pip install pyserial")
            return

        print("Serial port mode (for USB Bluetooth adapters)")
        print()

        if self.port is None:
            if IS_MACOS:
                default_port = "/dev/cu.Bluetooth-Incoming-Port"
                if os.path.exists(default_port):
                    self.port = default_port
                else:
                    print("No Bluetooth incoming port found.")
                    print("Pair the phone and enable Bluetooth Sharing in System Settings.")
                    return
            else:
                print("Available COM ports:")
                ports = list(serial.tools.list_ports.comports())
                for i, (port, desc, hwid) in enumerate(ports):
                    print(f"  {i+1}. {port} - {desc}")
                print()
                print("Please run with: python script.py --port COMx")
                return

        print(f"Opening {self.port} at {self.baudrate} baud...")
        try:
            self.serial = serial.Serial(self.port, self.baudrate, timeout=1)
            print("Port opened. Waiting for data...")
            self._read_serial(callback)
        except Exception as e:
            print(f"Error opening serial port: {e}")

    def _start_rfcomm_socket(self, callback):
        print("Starting RFCOMM server (native socket)...")
        print(f"UUID: {self.SPP_UUID}")
        print()
        print("Please pair your Android device with this computer first.")
        print("Then open the Bluetooth Keyboard app on your phone and connect.")
        print()
        port = self.port or 1
        try:
            self.socket = socket.socket(socket.AF_BLUETOOTH, socket.SOCK_STREAM, socket.BTPROTO_RFCOMM)
            self.socket.bind(("", port))
            self.socket.listen(1)
            print(f"Listening on port {port}")
            print("Waiting for connection...")
            print()
            self.running = True
            while self.running:
                try:
                    self.socket.settimeout(1.0)
                    client_sock, client_info = self.socket.accept()
                    print(f"Connection from: {client_info}")
                    self._handle_client(client_sock, callback)
                except socket.timeout:
                    continue
                except Exception as e:
                    if self.running:
                        print(f"Error accepting connection: {e}")
            return True
        except Exception as e:
            print(f"Error starting native RFCOMM server: {e}")
            return False

    def _read_serial(self, callback):
        """Read data from serial port."""
        self.running = True
        buffer = b""
        while self.running:
            try:
                if self.serial.in_waiting > 0:
                    data = self.serial.read(self.serial.in_waiting)
                    buffer += data
                    # Process complete messages
                    while len(buffer) >= 4:
                        msg_len = struct.unpack(">I", buffer[:4])[0]
                        if len(buffer) < 4 + msg_len:
                            break
                        text = buffer[4:4+msg_len].decode('utf-8')
                        callback(text)
                        buffer = buffer[4+msg_len:]
            except Exception as e:
                print(f"Error reading serial: {e}")

    def _handle_client(self, client_sock, callback):
        """Handle connected client."""
        try:
            while self.running:
                # Read length prefix (4 bytes, big-endian)
                length_bytes = self._recv_all(client_sock, 4)
                if length_bytes is None:
                    break
                msg_length = struct.unpack(">I", length_bytes)[0]

                # Read message content
                msg_bytes = self._recv_all(client_sock, msg_length)
                if msg_bytes is None:
                    break

                text = msg_bytes.decode('utf-8')
                print(f"Received: {text}")
                callback(text)
        except Exception as e:
            print(f"Error handling client: {e}")
        finally:
            try:
                client_sock.close()
            except:
                pass
            print("Client disconnected")

    def _recv_all(self, sock, n):
        """Receive exactly n bytes from socket."""
        data = b""
        while len(data) < n:
            try:
                packet = sock.recv(n - len(data))
                if not packet:
                    return None
                data += packet
            except Exception:
                return None
        return data

    def stop(self):
        """Stop the receiver."""
        self.running = False
        try:
            self.socket.close()
        except:
            pass


def simulate_typing(text):
    """
    Simulate typing the received text.
    Uses different strategies for ASCII vs Unicode (Chinese).
    """
    print(f"Simulating input: {text}")

    try:
        # Check if text contains non-ASCII characters (Chinese, etc.)
        is_unicode = any(ord(c) > 127 for c in text)

        if is_unicode:
            # Strategy for Chinese/Unicode: Use clipboard paste
            print("  -> Using clipboard method for Unicode text")

            # Save original clipboard
            original_clipboard = pyperclip.paste()

            # Copy text to clipboard
            pyperclip.copy(text)
            time.sleep(0.1)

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

            time.sleep(0.1)

            # Restore original clipboard (optional)
            # pyperclip.copy(original_clipboard)

        else:
            # Strategy for ASCII: Direct typing
            print("  -> Using direct typing for ASCII text")
            pyautogui.typewrite(text, interval=0.01)

        print("  -> Input simulation complete")

    except Exception as e:
        print(f"  -> Error during simulation: {e}")


def main():
    parser = argparse.ArgumentParser(description="Bluetooth Keyboard Receiver")
    parser.add_argument('--port', '-p', help='COM port (Windows) or /dev/rfcommX (Linux)', default=None)
    parser.add_argument('--serial', '-s', action='store_true', help='Use serial mode (for USB Bluetooth)')
    parser.add_argument('--baudrate', '-b', type=int, default=9600, help='Serial baudrate (default: 9600)')
    args = parser.parse_args()

    print("=" * 60)
    print("Bluetooth Keyboard Receiver - Computer Side")
    print("=" * 60)
    print()
    print("Features:")
    print("  - Receives text via Bluetooth SPP (Serial Port Profile)")
    print("  - Simulates keyboard input using pyautogui")
    print("  - Smart handling: Direct typing for ASCII, Clipboard for Unicode (Chinese)")
    print()

    if args.serial or args.port:
        # Serial mode (Windows USB Bluetooth)
        print(f"Mode: Serial port ({args.port or 'auto-detect'})")
        # Note: Serial mode requires pyserial which isn't in requirements above
        print("Note: Serial mode requires 'pyserial' library.")
        print("Install with: pip install pyserial")
        return
    else:
        # RFCOMM mode (default, best for macOS/Linux)
        print("Mode: Bluetooth RFCOMM (standard SPP)")
        print()
        print("IMPORTANT SETUP INSTRUCTIONS:")
        print()
        print("macOS:")
        print("  1. Pair your Android phone with this Mac via System Settings > Bluetooth")
        print("  2. Run this script")
        print("  3. Open the Bluetooth Keyboard app on your phone and connect")
        print("  4. Grant Terminal/IDE 'Accessibility' permission when prompted")
        print()
        print("Windows:")
        print("  1. Pair your Android phone with this PC via Settings > Bluetooth")
        print("  2. Note the COM port number from Device Manager")
        print("  3. Run: python bt_keyboard_receiver.py --port COMx")
        print()
        print("Linux:")
        print("  1. Pair your Android phone via bluetoothctl")
        print("  2. Bind to RFCOMM: sudo rfcomm bind 0 XX:XX:XX:XX:XX:XX")
        print("  3. Run: python bt_keyboard_receiver.py --port /dev/rfcomm0")
        print()

    # Create receiver with platform-appropriate settings
    receiver = BluetoothSPPReceiver(port=args.port, baudrate=args.baudrate)

    try:
        receiver.start(callback=simulate_typing)
    except KeyboardInterrupt:
        print()
        print("\nShutting down...")
    finally:
        receiver.stop()
        print("Goodbye!")


if __name__ == "__main__":
    main()
