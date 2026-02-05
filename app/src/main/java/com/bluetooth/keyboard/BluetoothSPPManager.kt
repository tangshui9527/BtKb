package com.bluetooth.keyboard

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

/**
 * Bluetooth SPP (Serial Port Profile) client for sending text to computer.
 * This is used for Chinese text transmission while HID is used for keyboard simulation.
 */
class BluetoothSPPManager {

    companion object {
        private const val TAG = "BluetoothSPP"
        // Standard SPP UUID
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private var bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var bluetoothSocket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    private var isConnected = false

    /**
     * Connect to a paired device via SPP
     */
    fun connectToDevice(deviceAddress: String, callback: SPPConnectionCallback) {
        if (bluetoothAdapter?.isEnabled != true) {
            callback.onError("Bluetooth is not enabled")
            return
        }

        try {
            val device = bluetoothAdapter?.getRemoteDevice(deviceAddress)
            if (device == null) {
                callback.onError("Device not found")
                return
            }

            // Close any existing connection
            disconnect()

            // Create socket and connect
            bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            bluetoothSocket?.connect()
            outputStream = bluetoothSocket?.outputStream
            isConnected = true

            Log.d(TAG, "SPP Connected to $deviceAddress")
            callback.onConnected()

        } catch (e: SecurityException) {
            Log.e(TAG, "SPP Connection failed (missing permission)", e)
            isConnected = false
            callback.onError("Missing permission: ${e.message}")
        } catch (e: Exception) {
            Log.e(TAG, "SPP Connection failed", e)
            isConnected = false
            callback.onError("Connection failed: ${e.message}")
        }
    }

    /**
     * Send text to the connected computer
     */
    fun sendText(text: String, callback: SPPSendCallback) {
        if (!isConnected || outputStream == null) {
            callback.onError("Not connected")
            return
        }

        try {
            // Format: [LENGTH:4bytes][UTF-8 TEXT]
            val bytes = text.toByteArray(Charsets.UTF_8)
            val length = bytes.size

            // Send length as 4 bytes (big-endian)
            val lengthBytes = byteArrayOf(
                ((length shr 24) and 0xFF).toByte(),
                ((length shr 16) and 0xFF).toByte(),
                ((length shr 8) and 0xFF).toByte(),
                (length and 0xFF).toByte()
            )

            outputStream?.write(lengthBytes)
            outputStream?.write(bytes)
            outputStream?.flush()

            Log.d(TAG, "Sent text: $text (${bytes.size} bytes)")
            callback.onSent()

        } catch (e: Exception) {
            Log.e(TAG, "Send failed", e)
            isConnected = false
            callback.onError("Send failed: ${e.message}")
        }
    }

    /**
     * Disconnect from the device
     */
    fun disconnect() {
        isConnected = false
        try {
            outputStream?.close()
        } catch (e: IOException) {
            // Ignore
        }
        try {
            bluetoothSocket?.close()
        } catch (e: IOException) {
            // Ignore
        }
        outputStream = null
        bluetoothSocket = null
        Log.d(TAG, "SPP Disconnected")
    }

    fun isConnected(): Boolean = isConnected

    interface SPPConnectionCallback {
        fun onConnected()
        fun onError(message: String)
    }

    interface SPPSendCallback {
        fun onSent()
        fun onError(message: String)
    }
}
