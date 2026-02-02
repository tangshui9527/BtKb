package com.bluetooth.keyboard

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.annotation.SuppressLint
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppQosSettings
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "BluetoothKeyboard"
        private const val REQUEST_ENABLE_BT = 1
        private const val REQUEST_PERMISSIONS = 2
        private const val REQUEST_DISCOVERABLE = 3

        val HID_REPORT_DESCRIPTOR = byteArrayOf(
            0x05.toByte(), 0x01.toByte(),
            0x09.toByte(), 0x06.toByte(),
            0xA1.toByte(), 0x01.toByte(),
            0x05.toByte(), 0x07.toByte(),
            0x19.toByte(), 0xE0.toByte(),
            0x29.toByte(), 0xE7.toByte(),
            0x15.toByte(), 0x00.toByte(),
            0x25.toByte(), 0x01.toByte(),
            0x75.toByte(), 0x01.toByte(),
            0x95.toByte(), 0x08.toByte(),
            0x81.toByte(), 0x02.toByte(),
            0x95.toByte(), 0x01.toByte(),
            0x75.toByte(), 0x08.toByte(),
            0x81.toByte(), 0x01.toByte(),
            0x95.toByte(), 0x05.toByte(),
            0x75.toByte(), 0x01.toByte(),
            0x05.toByte(), 0x08.toByte(),
            0x19.toByte(), 0x01.toByte(),
            0x29.toByte(), 0x05.toByte(),
            0x91.toByte(), 0x02.toByte(),
            0x95.toByte(), 0x01.toByte(),
            0x75.toByte(), 0x03.toByte(),
            0x91.toByte(), 0x01.toByte(),
            0x95.toByte(), 0x06.toByte(),
            0x75.toByte(), 0x08.toByte(),
            0x15.toByte(), 0x00.toByte(),
            0x25.toByte(), 0x65.toByte(),
            0x05.toByte(), 0x07.toByte(),
            0x19.toByte(), 0x00.toByte(),
            0x29.toByte(), 0x65.toByte(),
            0x81.toByte(), 0x00.toByte(),
            0xC0.toByte()
        )

        val KEY_MAP = mapOf(
            'a' to 0x04, 'b' to 0x05, 'c' to 0x06, 'd' to 0x07,
            'e' to 0x08, 'f' to 0x09, 'g' to 0x0A, 'h' to 0x0B,
            'i' to 0x0C, 'j' to 0x0D, 'k' to 0x0E, 'l' to 0x0F,
            'm' to 0x10, 'n' to 0x11, 'o' to 0x12, 'p' to 0x13,
            'q' to 0x14, 'r' to 0x15, 's' to 0x16, 't' to 0x17,
            'u' to 0x18, 'v' to 0x19, 'w' to 0x1A, 'x' to 0x1B,
            'y' to 0x1C, 'z' to 0x1D,
            '1' to 0x1E, '2' to 0x1F, '3' to 0x20, '4' to 0x21,
            '5' to 0x22, '6' to 0x23, '7' to 0x24, '8' to 0x25,
            '9' to 0x26, '0' to 0x27,
            '\n' to 0x28,
            '\t' to 0x2B,
            ' ' to 0x2C
        )

        val SHIFT_KEY_MAP = mapOf(
            'A' to 0x04, 'B' to 0x05, 'C' to 0x06, 'D' to 0x07,
            'E' to 0x08, 'F' to 0x09, 'G' to 0x0A, 'H' to 0x0B,
            'I' to 0x0C, 'J' to 0x0D, 'K' to 0x0E, 'L' to 0x0F,
            'M' to 0x10, 'N' to 0x11, 'O' to 0x12, 'P' to 0x13,
            'Q' to 0x14, 'R' to 0x15, 'S' to 0x16, 'T' to 0x17,
            'U' to 0x18, 'V' to 0x19, 'W' to 0x1A, 'X' to 0x1B,
            'Y' to 0x1C, 'Z' to 0x1D,
            '!' to 0x1E, '@' to 0x1F, '#' to 0x20, '$' to 0x21,
            '%' to 0x22, '^' to 0x23, '&' to 0x24, '*' to 0x25,
            '(' to 0x26, ')' to 0x27
        )
    }

    private lateinit var bluetoothManager: BluetoothManager
    private var bluetoothAdapter: BluetoothAdapter? = null
    private var hidDevice: BluetoothHidDevice? = null
    private var hostDevice: BluetoothDevice? = null
    private var lastConnectedDeviceAddress: String? = null
    private var isAutoReconnecting = false
    private var reconnectRunnable: Runnable? = null
    private var isHidRegistered = false
    private var pendingAction: (() -> Unit)? = null

    private lateinit var statusText: TextView
    private lateinit var inputText: EditText
    private lateinit var sendButton: Button
    private lateinit var toggleBluetoothButton: Button
    private lateinit var makeDiscoverableButton: Button
    private lateinit var pairedDevicesList: ListView

    private val pairedDevicesAdapter: ArrayAdapter<String> by lazy {
        ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupBluetooth()
        checkPermissions()
    }

    private fun initializeViews() {
        statusText = findViewById(R.id.statusText)
        inputText = findViewById(R.id.inputText)
        sendButton = findViewById(R.id.sendButton)
        toggleBluetoothButton = findViewById(R.id.toggleBluetoothButton)
        makeDiscoverableButton = findViewById(R.id.makeDiscoverableButton)
        pairedDevicesList = findViewById(R.id.pairedDevicesList)

        pairedDevicesList.adapter = pairedDevicesAdapter

        sendButton.setOnClickListener { sendText() }
        toggleBluetoothButton.setOnClickListener { toggleBluetooth() }
        makeDiscoverableButton.setOnClickListener { makeDiscoverable() }

        pairedDevicesList.setOnItemClickListener { _, _, position, _ ->
            val deviceInfo = pairedDevicesAdapter.getItem(position)
            val deviceAddress = deviceInfo?.substringAfterLast("(")?.substringBefore(")")
            if (deviceAddress != null) {
                connectToDevice(deviceAddress)
            }
        }
    }

    private fun setupBluetooth() {
        bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager.adapter

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported on this device", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        bluetoothAdapter?.getProfileProxy(this, hidServiceListener, BluetoothProfile.HID_DEVICE)

        val filter = android.content.IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_FOUND)
        }
        registerReceiver(bluetoothReceiver, filter)

        updateBluetoothStatus()
        refreshPairedDevices()
    }

    private fun checkPermissions() {
        ensureBluetoothPermissions { }
    }

    private val hidServiceListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            Log.d(TAG, "HID Service connected")
            hidDevice = proxy as BluetoothHidDevice
            setupHidDeviceCallback()
            runOnUiThread {
                statusText.text = "Status: HID Service Ready"
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            Log.d(TAG, "HID Service disconnected")
            hidDevice = null
            runOnUiThread {
                statusText.text = "Status: HID Service Disconnected"
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun setupHidDeviceCallback() {
        val hidDevice = hidDevice ?: return
        if (isHidRegistered) {
            return
        }

        val sdpSettings = BluetoothHidDeviceAppSdpSettings(
            "Bluetooth Keyboard",
            "Android HID Keyboard",
            "Android",
            BluetoothHidDevice.SUBCLASS1_COMBO,
            HID_REPORT_DESCRIPTOR
        )

        val qosSettings = BluetoothHidDeviceAppQosSettings(
            BluetoothHidDeviceAppQosSettings.SERVICE_BEST_EFFORT,
            800,
            9000,
            50000,
            100,
            10
        )

        val executor = java.util.concurrent.Executor { command -> command?.run() }

        if (!hasBluetoothConnectPermission()) {
            return
        }

        hidDevice.registerApp(sdpSettings, null, qosSettings, executor, object : BluetoothHidDevice.Callback() {
            override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
                Log.d(TAG, "App registered: $registered")
                isHidRegistered = registered
                runOnUiThread {
                    if (registered) {
                        statusText.text = "Status: HID Ready - Waiting for connection"
                    } else {
                        statusText.text = "Status: HID Not Registered"
                    }
                }
            }

            override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
                Log.d(TAG, "Connection state changed: $state")
                runOnUiThread {
                    when (state) {
                        BluetoothProfile.STATE_CONNECTED -> {
                            hostDevice = device
                            lastConnectedDeviceAddress = device.address
                            isAutoReconnecting = false
                            if (hasBluetoothConnectPermission()) {
                                val deviceName = device.name ?: "Unknown Device"
                                statusText.text = "Status: Connected to $deviceName"
                                Toast.makeText(this@MainActivity, "Connected to $deviceName", Toast.LENGTH_SHORT).show()
                            } else {
                                statusText.text = "Status: Connected"
                            }
                        }
                        BluetoothProfile.STATE_DISCONNECTED -> {
                            hostDevice = null
                            val address = lastConnectedDeviceAddress
                            statusText.text = "Status: Disconnected"
                            if (address != null && !isAutoReconnecting && bluetoothAdapter?.isEnabled == true) {
                                isAutoReconnecting = true
                                Log.d(TAG, "Scheduling auto-reconnect to $address in 3 seconds")
                                reconnectRunnable = Runnable {
                                    if (hostDevice == null && hidDevice != null && bluetoothAdapter?.isEnabled == true) {
                                        Log.d(TAG, "Auto-reconnecting to $address")
                                        statusText.text = "Status: Reconnecting..."
                                        connectToDevice(address, isReconnect = true)
                                    } else {
                                        isAutoReconnecting = false
                                    }
                                }
                                statusText.postDelayed(reconnectRunnable, 3000)
                            }
                        }
                    }
                }
            }
        })
    }

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    updateBluetoothStatus()
                }
                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    refreshPairedDevices()
                }
            }
        }
    }

    private fun updateBluetoothStatus() {
        val isEnabled = bluetoothAdapter?.isEnabled == true
        runOnUiThread {
            if (isEnabled) {
                statusText.text = "Status: Bluetooth Enabled"
                toggleBluetoothButton.text = "Disable Bluetooth"
            } else {
                statusText.text = "Status: Bluetooth Disabled"
                toggleBluetoothButton.text = "Enable Bluetooth"
            }
        }
        if (!isEnabled) {
            hostDevice = null
            isAutoReconnecting = false
            isHidRegistered = false
        }
        refreshPairedDevices()
    }

    @SuppressLint("MissingPermission")
    private fun toggleBluetooth() {
        ensureBluetoothPermissions {
            if (bluetoothAdapter?.isEnabled == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                    Toast.makeText(this, "Disable Bluetooth in settings", Toast.LENGTH_SHORT).show()
                    return@ensureBluetoothPermissions
                }
                if (hasBluetoothConnectPermission()) {
                    bluetoothAdapter?.disable()
                }
            } else {
                val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun makeDiscoverable() {
        if (bluetoothAdapter?.isEnabled != true) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT)
            Toast.makeText(this, "Enable Bluetooth first", Toast.LENGTH_SHORT).show()
            return
        }

        val discoverableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300)
        }
        startActivityForResult(discoverableIntent, REQUEST_DISCOVERABLE)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_ENABLE_BT -> updateBluetoothStatus()
            REQUEST_DISCOVERABLE -> if (resultCode != RESULT_CANCELED) {
                Toast.makeText(this, "Device is discoverable", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun refreshPairedDevices() {
        if (!hasBluetoothConnectPermission()) {
            return
        }

        val pairedDevices: Set<BluetoothDevice>? = bluetoothAdapter?.bondedDevices
        pairedDevicesAdapter.clear()

        pairedDevices?.forEach { device ->
            val deviceInfo = "${device.name ?: "Unknown"} (${device.address})"
            pairedDevicesAdapter.add(deviceInfo)
        }
        pairedDevicesAdapter.notifyDataSetChanged()
    }

    @SuppressLint("MissingPermission")
    private fun connectToDevice(address: String, isReconnect: Boolean = false) {
        if (bluetoothAdapter?.isEnabled != true) {
            if (!isReconnect) {
                Toast.makeText(this, "Enable Bluetooth first", Toast.LENGTH_SHORT).show()
                val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT)
            }
            isAutoReconnecting = false
            return
        }

        if (!hasBluetoothConnectPermission()) {
            if (!isReconnect) isAutoReconnecting = false
            return
        }

        val device = bluetoothAdapter?.getRemoteDevice(address)
        if (device != null && hidDevice != null) {
            if (!isHidRegistered) {
                setupHidDeviceCallback()
                Toast.makeText(this, "HID not ready, retry connection", Toast.LENGTH_SHORT).show()
                if (!isReconnect) isAutoReconnecting = false
                return
            }
            try {
                val deviceName = if (hasBluetoothConnectPermission()) device.name ?: "Unknown Device" else "Unknown Device"
                Log.d(TAG, "Connecting to $deviceName ($address)")
                hidDevice?.connect(device)
                Toast.makeText(this, "Connecting to $deviceName...", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e(TAG, "Error connecting to device", e)
                Toast.makeText(this, "Failed to connect: ${e.message}", Toast.LENGTH_SHORT).show()
                if (!isReconnect) isAutoReconnecting = false
            }
        } else {
            Log.e(TAG, "Cannot connect: device=$device, hidDevice=$hidDevice")
            if (!isReconnect) isAutoReconnecting = false
        }
    }

    private fun sendText() {
        val text = inputText.text.toString()
        if (text.isEmpty()) {
            Toast.makeText(this, "Please enter some text", Toast.LENGTH_SHORT).show()
            return
        }

        if (hostDevice == null) {
            Toast.makeText(this, "Not connected to any device", Toast.LENGTH_SHORT).show()
            return
        }

        if (hidDevice == null) {
            Toast.makeText(this, "HID device not ready", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d(TAG, "Sending text: '$text'")
        var successCount = 0
        for (char in text) {
            if (sendKey(char)) {
                successCount++
            } else {
                Log.e(TAG, "Failed to send character: '$char'")
                Toast.makeText(this, "Failed to send character: '$char'", Toast.LENGTH_SHORT).show()
                return
            }
        }

        inputText.text.clear()
        Log.d(TAG, "Successfully sent $successCount characters")
        Toast.makeText(this, "Text sent! ($successCount chars)", Toast.LENGTH_SHORT).show()
    }

    private fun sendKey(char: Char): Boolean {
        val hidDevice = hidDevice ?: run {
            Log.e(TAG, "sendKey failed: hidDevice is null")
            runOnUiThread { statusText.text = "Status: HID Device not ready" }
            return false
        }
        val host = hostDevice ?: run {
            Log.e(TAG, "sendKey failed: hostDevice is null")
            runOnUiThread { statusText.text = "Status: Not connected to host" }
            return false
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Log.e(TAG, "sendKey failed: missing BLUETOOTH_CONNECT permission")
            return false
        }

        val needsShift = char.isUpperCase() || SHIFT_KEY_MAP.containsKey(char)
        val keyChar = char.lowercaseChar()

        val keyCode = KEY_MAP[keyChar] ?: KEY_MAP[char] ?: SHIFT_KEY_MAP[char] ?: run {
            Log.w(TAG, "sendKey: Unsupported character '$char'")
            return false
        }

        val modifiers: Byte = if (needsShift) 0x02 else 0x00
        val report = byteArrayOf(modifiers, 0x00, keyCode.toByte(), 0x00, 0x00, 0x00, 0x00, 0x00)

        return try {
            Log.d(TAG, "Sending key '$char' with keyCode=0x${keyCode.toString(16)}, modifiers=0x${modifiers.toString(16)}")
            val result1 = hidDevice.sendReport(host, 0, report)
            Log.d(TAG, "sendReport (press) returned: $result1")

            Thread.sleep(10) // Small delay between press and release

            val releaseReport = byteArrayOf(0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00)
            val result2 = hidDevice.sendReport(host, 0, releaseReport)
            Log.d(TAG, "sendReport (release) returned: $result2")

            result1 && result2
        } catch (e: Exception) {
            Log.e(TAG, "Error sending key", e)
            runOnUiThread { statusText.text = "Status: Send error - ${e.message}" }
            false
        }
    }

    @SuppressLint("MissingPermission")
    override fun onDestroy() {
        super.onDestroy()
        reconnectRunnable?.let { statusText.removeCallbacks(it) }
        try {
            unregisterReceiver(bluetoothReceiver)
        } catch (e: Exception) {
        }
        if (hasBluetoothConnectPermission()) {
            hidDevice?.unregisterApp()
        }
        bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDevice)
    }

    private fun hasBluetoothConnectPermission(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
    }

    private fun ensureBluetoothPermissions(onGranted: () -> Unit) {
        val permissionsNeeded = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.BLUETOOTH_SCAN)
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.BLUETOOTH_ADVERTISE)
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.BLUETOOTH)
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADMIN) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.BLUETOOTH_ADMIN)
            }
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (permissionsNeeded.isEmpty()) {
            onGranted()
        } else {
            pendingAction = onGranted
            ActivityCompat.requestPermissions(this, permissionsNeeded.toTypedArray(), REQUEST_PERMISSIONS)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS) {
            val allGranted = grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            if (allGranted) {
                pendingAction?.invoke()
                pendingAction = null
                if (bluetoothAdapter?.isEnabled == true) {
                    setupHidDeviceCallback()
                }
                updateBluetoothStatus()
                refreshPairedDevices()
            } else {
                Toast.makeText(this, "Bluetooth permissions required", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
