package com.bluetooth.keyboard

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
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
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.bluetooth.keyboard.ui.theme.BluetoothKeyboardTheme
import java.util.UUID

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "BluetoothKeyboard"
        private const val REQUEST_ENABLE_BT = 1
        private const val REQUEST_PERMISSIONS = 2
        private const val REQUEST_DISCOVERABLE = 3
        private const val PREFS_NAME = "BluetoothKeyboardPrefs"
        private const val PREF_LAST_DEVICE = "lastConnectedDevice"

        val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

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
            ' ' to 0x2C,
            '-' to 0x2D,
            '=' to 0x2E,
            '[' to 0x2F,
            ']' to 0x30,
            '\\' to 0x31,
            ';' to 0x33,
            '\'' to 0x34,
            '`' to 0x35,
            ',' to 0x36,
            '.' to 0x37,
            '/' to 0x38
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
            '(' to 0x26, ')' to 0x27,
            '_' to 0x2D,
            '+' to 0x2E,
            '{' to 0x2F,
            '}' to 0x30,
            '|' to 0x31,
            ':' to 0x33,
            '"' to 0x34,
            '~' to 0x35,
            '<' to 0x36,
            '>' to 0x37,
            '?' to 0x38
        )
    }

    private lateinit var viewModel: MainViewModel
    private lateinit var bluetoothManager: BluetoothManager
    private var wakeLock: PowerManager.WakeLock? = null
    private var pendingAction: (() -> Unit)? = null

    // Input text state
    private var inputText by mutableStateOf("")

    // Activity result launchers
    private val enableBtLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        updateBluetoothStatus()
    }

    private val discoverableLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != RESULT_CANCELED) {
            Toast.makeText(this, "设备已设置为可发现", Toast.LENGTH_SHORT).show()
        }
    }

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            pendingAction?.invoke()
            pendingAction = null
            if (viewModel.bluetoothAdapter?.isEnabled == true) {
                setupHidDeviceCallback()
            }
            updateBluetoothStatus()
            refreshPairedDevices()
        } else {
            Toast.makeText(this, "需要蓝牙权限", Toast.LENGTH_SHORT).show()
        }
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep screen on to prevent connection drops
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupBluetooth()
        checkPermissions()
        acquireWakeLock()

        setContent {
            BluetoothKeyboardTheme {
                BluetoothKeyboardScreen(
                    viewModel = viewModel,
                    inputText = inputText,
                    onInputChange = { inputText = it },
                    onSendText = { text -> sendText(text) },
                    onSendEnter = { sendEnter() },
                    onDeleteChar = { sendDelete() },
                    onClearText = { inputText = "" },
                    onSendSpace = { sendSpace() },
                    onToggleBluetooth = { toggleBluetooth() },
                    onMakeDiscoverable = { makeDiscoverable() },
                    onConnectSPP = { connectSPP() },
                    onDisconnect = { disconnectFromDevice() },
                    onDeviceClick = { address ->
                        val deviceAddress = address.substringAfterLast("(").substringBefore(")")
                        connectToDevice(deviceAddress)
                    }
                )
            }
        }
    }

    private fun setupBluetooth() {
        bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        viewModel.bluetoothAdapter = bluetoothManager.adapter

        if (viewModel.bluetoothAdapter == null) {
            Toast.makeText(this, "此设备不支持蓝牙", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        viewModel.bluetoothAdapter?.getProfileProxy(this, hidServiceListener, BluetoothProfile.HID_DEVICE)

        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_FOUND)
        }
        registerReceiver(bluetoothReceiver, filter)

        updateBluetoothStatus()
        refreshPairedDevices()
    }

    private val hidServiceListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            Log.d(TAG, "HID Service connected")
            viewModel.hidDevice = proxy as BluetoothHidDevice
            setupHidDeviceCallback()
            runOnUiThread {
                viewModel.statusText = "Status: HID Service Ready"
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            Log.d(TAG, "HID Service disconnected")
            viewModel.hidDevice = null
            runOnUiThread {
                viewModel.statusText = "Status: HID Service Disconnected"
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun setupHidDeviceCallback() {
        val hidDevice = viewModel.hidDevice ?: return
        if (viewModel.isHidRegistered) {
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
                viewModel.isHidRegistered = registered
                runOnUiThread {
                    if (registered) {
                        viewModel.statusText = "Status: HID Ready - 等待连接"
                        tryAutoConnectToLastDevice()
                    } else {
                        viewModel.statusText = "Status: HID Not Registered"
                    }
                }
            }

            override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
                Log.d(TAG, "Connection state changed: $state")
                runOnUiThread {
                    when (state) {
                        BluetoothProfile.STATE_CONNECTED -> {
                            viewModel.hostDevice = device
                            viewModel.lastConnectedDeviceAddress = device.address
                            saveLastConnectedDevice(device.address)
                            viewModel.isAutoReconnecting = false
                            viewModel.manualDisconnectRequested = false
                            if (hasBluetoothConnectPermission()) {
                                val deviceName = device.name ?: "Unknown Device"
                                Toast.makeText(this@MainActivity, "已连接到 $deviceName", Toast.LENGTH_SHORT).show()
                            }
                            updateBluetoothStatus()
                            startKeepAliveService()
                        }
                        BluetoothProfile.STATE_DISCONNECTED -> {
                            viewModel.hostDevice = null
                            val address = viewModel.lastConnectedDeviceAddress
                            if (viewModel.manualDisconnectRequested) {
                                viewModel.manualDisconnectRequested = false
                                updateBluetoothStatus()
                                return@runOnUiThread
                            }
                            updateBluetoothStatus()
                            if (address != null && !viewModel.isAutoReconnecting && viewModel.bluetoothAdapter?.isEnabled == true) {
                                viewModel.isAutoReconnecting = true
                                Log.d(TAG, "Scheduling auto-reconnect to $address in 3 seconds")
                                viewModel.reconnectRunnable = Runnable {
                                    if (viewModel.hostDevice == null && viewModel.hidDevice != null && viewModel.bluetoothAdapter?.isEnabled == true) {
                                        Log.d(TAG, "Auto-reconnecting to $address")
                                        viewModel.statusText = "Status: 重新连接中..."
                                        connectToDevice(address, isReconnect = true)
                                    } else {
                                        viewModel.isAutoReconnecting = false
                                    }
                                }
                                window.decorView.postDelayed(viewModel.reconnectRunnable, 3000)
                            }
                        }
                    }
                }
            }
        })
    }

    private fun updateBluetoothStatus() {
        val isEnabled = viewModel.bluetoothAdapter?.isEnabled == true
        viewModel.isBluetoothEnabled = isEnabled
        runOnUiThread {
            if (isEnabled) {
                val connectedName = getConnectedDeviceName()
                viewModel.statusText = if (connectedName == null) {
                    "Status: 蓝牙已启用 | 未连接"
                } else {
                    "Status: 蓝牙已启用 | 已连接: $connectedName"
                }
            } else {
                viewModel.statusText = "Status: 蓝牙已禁用 | 未连接"
            }
        }
        if (!isEnabled) {
            viewModel.hostDevice = null
            viewModel.isAutoReconnecting = false
            viewModel.isHidRegistered = false
            viewModel.manualDisconnectRequested = false
        }
        refreshPairedDevices()
    }

    @SuppressLint("MissingPermission")
    private fun getConnectedDeviceName(): String? {
        val device = viewModel.hostDevice ?: return null
        return if (hasBluetoothConnectPermission()) {
            device.name ?: "Unknown Device"
        } else {
            "Unknown Device"
        }
    }

    private fun checkPermissions() {
        ensureBluetoothPermissions { }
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
            requestPermissionsLauncher.launch(permissionsNeeded.toTypedArray())
        }
    }

    @SuppressLint("MissingPermission")
    private fun refreshPairedDevices() {
        if (!hasBluetoothConnectPermission()) {
            return
        }

        val pairedDevices: Set<BluetoothDevice>? = viewModel.bluetoothAdapter?.bondedDevices
        val deviceList = mutableListOf<String>()

        pairedDevices?.forEach { device ->
            val deviceInfo = "${device.name ?: "Unknown"} (${device.address})"
            deviceList.add(deviceInfo)
        }
        viewModel.pairedDevices = deviceList
    }

    @SuppressLint("MissingPermission")
    private fun connectToDevice(address: String, isReconnect: Boolean = false) {
        viewModel.manualDisconnectRequested = false
        if (viewModel.bluetoothAdapter?.isEnabled != true) {
            if (!isReconnect) {
                Toast.makeText(this, "请先启用蓝牙", Toast.LENGTH_SHORT).show()
                val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                enableBtLauncher.launch(enableBtIntent)
            }
            viewModel.isAutoReconnecting = false
            return
        }

        if (!hasBluetoothConnectPermission()) {
            if (!isReconnect) viewModel.isAutoReconnecting = false
            return
        }

        val device = viewModel.bluetoothAdapter?.getRemoteDevice(address)
        if (device != null && viewModel.hidDevice != null) {
            if (!viewModel.isHidRegistered) {
                setupHidDeviceCallback()
                Toast.makeText(this, "HID 未就绪，正在重试连接", Toast.LENGTH_SHORT).show()
                if (!isReconnect) viewModel.isAutoReconnecting = false
                return
            }
            try {
                val deviceName = if (hasBluetoothConnectPermission()) device.name ?: "Unknown Device" else "Unknown Device"
                Log.d(TAG, "Connecting to $deviceName ($address)")
                viewModel.hidDevice?.connect(device)
                Toast.makeText(this, "正在连接 $deviceName...", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e(TAG, "Error connecting to device", e)
                Toast.makeText(this, "连接失败: ${e.message}", Toast.LENGTH_SHORT).show()
                if (!isReconnect) viewModel.isAutoReconnecting = false
            }
        } else {
            Log.e(TAG, "Cannot connect: device=$device, hidDevice=${viewModel.hidDevice}")
            if (!isReconnect) viewModel.isAutoReconnecting = false
        }
    }

    @SuppressLint("MissingPermission")
    private fun disconnectFromDevice() {
        val hidDevice = viewModel.hidDevice
        val host = viewModel.hostDevice
        if (hidDevice == null || host == null) {
            Toast.makeText(this, "没有连接的设备", Toast.LENGTH_SHORT).show()
            return
        }
        if (!hasBluetoothConnectPermission()) {
            Toast.makeText(this, "需要蓝牙权限", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.manualDisconnectRequested = true
        viewModel.isAutoReconnecting = false
        viewModel.reconnectRunnable?.let { window.decorView.removeCallbacks(it) }
        hidDevice.disconnect(host)
        viewModel.statusText = "Status: 正在断开连接..."
    }

    // Text sending functions
    private fun sendText(text: String) {
        if (text.isEmpty()) {
            Toast.makeText(this, "请输入文本", Toast.LENGTH_SHORT).show()
            return
        }

        val useSpp = !canSendViaHid(text) || !isHidReady()
        if (useSpp) {
            sendTextViaSpp(text)
            return
        }

        if (sendTextViaHid(text)) {
            inputText = ""
            Toast.makeText(this, "文本已发送! (${text.length} 字符)", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendEnter() {
        if (viewModel.hostDevice == null) {
            Toast.makeText(this, "未连接任何设备", Toast.LENGTH_SHORT).show()
            return
        }

        if (viewModel.hidDevice == null) {
            Toast.makeText(this, "HID 设备未就绪", Toast.LENGTH_SHORT).show()
            return
        }

        if (!sendKey('\n')) {
            Toast.makeText(this, "发送回车失败", Toast.LENGTH_SHORT).show()
        }
    }

    // New function: Send Delete (Backspace) key
    private fun sendDelete() {
        if (viewModel.hostDevice == null) {
            Toast.makeText(this, "未连接任何设备", Toast.LENGTH_SHORT).show()
            return
        }

        if (viewModel.hidDevice == null) {
            Toast.makeText(this, "HID 设备未就绪", Toast.LENGTH_SHORT).show()
            return
        }

        // Send backspace key (0x2A)
        if (!sendRawKey(0x2A)) {
            Toast.makeText(this, "发送删除键失败", Toast.LENGTH_SHORT).show()
        } else {
            if (inputText.isNotEmpty()) {
                inputText = inputText.dropLast(1)
            }
        }
    }

    // New function: Send Space key
    private fun sendSpace() {
        if (viewModel.hostDevice == null) {
            Toast.makeText(this, "未连接任何设备", Toast.LENGTH_SHORT).show()
            return
        }

        if (viewModel.hidDevice == null) {
            Toast.makeText(this, "HID 设备未就绪", Toast.LENGTH_SHORT).show()
            return
        }

        if (!sendKey(' ')) {
            Toast.makeText(this, "发送空格失败", Toast.LENGTH_SHORT).show()
        } else {
            inputText += " "
        }
    }

    private fun sendRawKey(keyCode: Int): Boolean {
        val hidDevice = viewModel.hidDevice ?: run {
            Log.e(TAG, "sendRawKey failed: hidDevice is null")
            runOnUiThread { viewModel.statusText = "Status: HID Device not ready" }
            return false
        }
        val host = viewModel.hostDevice ?: run {
            Log.e(TAG, "sendRawKey failed: hostDevice is null")
            runOnUiThread { viewModel.statusText = "Status: Not connected to host" }
            return false
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Log.e(TAG, "sendRawKey failed: missing BLUETOOTH_CONNECT permission")
            return false
        }

        val modifiers: Byte = 0x00
        val report = byteArrayOf(modifiers, 0x00, keyCode.toByte(), 0x00, 0x00, 0x00, 0x00, 0x00)

        return try {
            Log.d(TAG, "Sending raw key keyCode=0x${keyCode.toString(16)}, modifiers=0x${modifiers.toString(16)}")
            val result1 = hidDevice.sendReport(host, 0, report)
            Log.d(TAG, "sendReport (press) returned: $result1")

            Thread.sleep(10)

            val releaseReport = byteArrayOf(0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00)
            val result = hidDevice.sendReport(host, 0, releaseReport)
            Log.d(TAG, "sendReport (release) returned: $result")

            result1 && result
        } catch (e: Exception) {
            Log.e(TAG, "Error sending raw key", e)
            runOnUiThread { viewModel.statusText = "Status: Send error - ${e.message}" }
            false
        }
    }

    private fun sendKey(char: Char): Boolean {
        val hidDevice = viewModel.hidDevice ?: run {
            Log.e(TAG, "sendKey failed: hidDevice is null")
            runOnUiThread { viewModel.statusText = "Status: HID Device not ready" }
            return false
        }
        val host = viewModel.hostDevice ?: run {
            Log.e(TAG, "sendKey failed: hostDevice is null")
            runOnUiThread { viewModel.statusText = "Status: Not connected to host" }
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

            Thread.sleep(10)

            val releaseReport = byteArrayOf(0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00)
            val result = hidDevice.sendReport(host, 0, releaseReport)
            Log.d(TAG, "sendReport (release) returned: $result")

            result1 && result
        } catch (e: Exception) {
            Log.e(TAG, "Error sending key", e)
            runOnUiThread { viewModel.statusText = "Status: Send error - ${e.message}" }
            false
        }
    }

    private fun isHidReady(): Boolean {
        if (viewModel.hostDevice == null || viewModel.hidDevice == null) {
            return false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return true
    }

    private fun isHidSupportedChar(char: Char): Boolean {
        val keyChar = char.lowercaseChar()
        return KEY_MAP.containsKey(keyChar) || KEY_MAP.containsKey(char) || SHIFT_KEY_MAP.containsKey(char)
    }

    private fun canSendViaHid(text: String): Boolean {
        for (char in text) {
            if (!isHidSupportedChar(char)) {
                return false
            }
        }
        return true
    }

    private fun sendTextViaHid(text: String): Boolean {
        if (!isHidReady()) {
            return false
        }
        Log.d(TAG, "Sending text via HID: '$text'")
        for (char in text) {
            if (!sendKey(char)) {
                Toast.makeText(this, "发送字符失败: '$char'", Toast.LENGTH_SHORT).show()
                return false
            }
        }
        return true
    }

    private fun sendTextViaSpp(text: String) {
        if (!viewModel.isSPPConnected || viewModel.sppManager == null) {
            Toast.makeText(this, "SPP 未连接，请先点击'连接 SPP'", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.sppManager?.sendText(text, object : BluetoothSPPManager.SPPSendCallback {
            override fun onSent() {
                runOnUiThread {
                    inputText = ""
                    Toast.makeText(this@MainActivity, "通过 SPP 发送成功! (${text.length} 字符)", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onError(message: String) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "发送失败: $message", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    // SPP functions
    private fun connectSPP() {
        val deviceAddress = viewModel.hostDevice?.address ?: viewModel.lastConnectedDeviceAddress
        if (deviceAddress == null) {
            Toast.makeText(this, "没有连接的设备，请先连接 HID", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.sppStatusText = "SPP: 正在连接..."

        viewModel.sppManager?.connectToDevice(deviceAddress, object : BluetoothSPPManager.SPPConnectionCallback {
            override fun onConnected() {
                runOnUiThread {
                    viewModel.isSPPConnected = true
                    viewModel.sppStatusText = "SPP: 已连接 ✓"
                    Toast.makeText(this@MainActivity, "SPP 已连接 - 可发送中文文本", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onError(message: String) {
                runOnUiThread {
                    viewModel.isSPPConnected = false
                    viewModel.sppStatusText = "SPP: 错误 - $message"
                    Toast.makeText(this@MainActivity, "SPP 错误: $message", Toast.LENGTH_LONG).show()
                }
            }
        })
    }

    // Toggle Bluetooth
    private fun toggleBluetooth() {
        ensureBluetoothPermissions {
            if (viewModel.bluetoothAdapter?.isEnabled == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                    Toast.makeText(this, "在设置中禁用蓝牙", Toast.LENGTH_SHORT).show()
                    return@ensureBluetoothPermissions
                }
                if (hasBluetoothConnectPermission()) {
                    try {
                        viewModel.bluetoothAdapter?.disable()
                    } catch (e: SecurityException) {
                        Toast.makeText(this, "缺少蓝牙权限", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                enableBtLauncher.launch(enableBtIntent)
            }
        }
    }

    // Make Discoverable
    private fun makeDiscoverable() {
        if (viewModel.bluetoothAdapter?.isEnabled != true) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            enableBtLauncher.launch(enableBtIntent)
            Toast.makeText(this, "请先启用蓝牙", Toast.LENGTH_SHORT).show()
            return
        }

        val discoverableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300)
        }
        discoverableLauncher.launch(discoverableIntent)
    }

    // Auto-connect functions
    private fun saveLastConnectedDevice(address: String) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(PREF_LAST_DEVICE, address).apply()
        Log.d(TAG, "Saved last connected device: $address")
    }

    private fun getLastConnectedDevice(): String? {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(PREF_LAST_DEVICE, null)
    }

    private fun tryAutoConnectToLastDevice() {
        val lastDevice = getLastConnectedDevice()
        if (lastDevice == null) {
            Log.d(TAG, "No last device to auto-connect to")
            return
        }

        if (!hasBluetoothConnectPermission()) {
            Log.d(TAG, "No permission to auto-connect yet")
            return
        }

        if (viewModel.bluetoothAdapter?.isEnabled != true) {
            Log.d(TAG, "Bluetooth not enabled, can't auto-connect")
            return
        }

        val device = viewModel.bluetoothAdapter?.getRemoteDevice(lastDevice)
        if (device == null) {
            Log.d(TAG, "Last device not found")
            return
        }

        Log.d(TAG, "Auto-connecting to last device: $lastDevice")
        runOnUiThread {
            viewModel.statusText = "Status: 正在自动连接到上次设备..."
        }

        window.decorView.postDelayed({
            connectToDevice(lastDevice, isReconnect = false)
        }, 500)
    }

    // Wake lock and service functions
    private fun acquireWakeLock() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "BluetoothKeyboard::WakeLock").apply {
            setReferenceCounted(false)
            acquire()
        }
        Log.d(TAG, "Wake lock acquired")
    }

    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
                Log.d(TAG, "Wake lock released")
            }
        }
        wakeLock = null
    }

    private fun startKeepAliveService() {
        Log.d(TAG, "Starting keep-alive service")
        val intent = Intent(this, BluetoothKeepAliveService::class.java).apply {
            action = BluetoothKeepAliveService.ACTION_START
        }
        startForegroundService(intent)
    }

    private fun stopKeepAliveService() {
        Log.d(TAG, "Stopping keep-alive service")
        val intent = Intent(this, BluetoothKeepAliveService::class.java).apply {
            action = BluetoothKeepAliveService.ACTION_STOP
        }
        startService(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.reconnectRunnable?.let { window.decorView.removeCallbacks(it) }
        try {
            unregisterReceiver(bluetoothReceiver)
        } catch (e: Exception) {
        }
        if (hasBluetoothConnectPermission()) {
            try {
                viewModel.hidDevice?.unregisterApp()
            } catch (e: SecurityException) {
                Log.d(TAG, "Missing permission to unregister HID app", e)
            }
        }
        viewModel.bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, viewModel.hidDevice)
        releaseWakeLock()
    }
}

class MainViewModel : ViewModel() {
    var bluetoothAdapter: BluetoothAdapter? = null
    var hidDevice: BluetoothHidDevice? = null
    var isHidRegistered by mutableStateOf(false)
    var statusText by mutableStateOf("Status: 初始化中...")
    var hostDevice: BluetoothDevice? = null
    var lastConnectedDeviceAddress: String? = null
    var isAutoReconnecting by mutableStateOf(false)
    var manualDisconnectRequested: Boolean = false
    var reconnectRunnable: Runnable? = null
    var isBluetoothEnabled by mutableStateOf(false)
    var pairedDevices by mutableStateOf(listOf<String>())
    var sppManager: BluetoothSPPManager? = BluetoothSPPManager()
    var isSPPConnected by mutableStateOf(false)
    var sppStatusText by mutableStateOf("SPP: 未连接")
}

@Composable
fun BluetoothKeyboardScreen(
    viewModel: MainViewModel,
    inputText: String,
    onInputChange: (String) -> Unit,
    onSendText: (String) -> Unit,
    onSendEnter: () -> Unit,
    onDeleteChar: () -> Unit,
    onClearText: () -> Unit,
    onSendSpace: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onMakeDiscoverable: () -> Unit,
    onConnectSPP: () -> Unit,
    onDisconnect: () -> Unit,
    onDeviceClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = viewModel.statusText, style = MaterialTheme.typography.titleMedium)
        Text(text = viewModel.sppStatusText, style = MaterialTheme.typography.bodyMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = onToggleBluetooth
            ) {
                Text(if (viewModel.isBluetoothEnabled) "Disable Bluetooth" else "Enable Bluetooth")
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = onMakeDiscoverable
            ) {
                Text("Make Discoverable")
            }
        }
        OutlinedTextField(
            value = inputText,
            onValueChange = onInputChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            label = { Text("Input Text") }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(modifier = Modifier.weight(1f), onClick = { onSendText(inputText) }) {
                Text("Send")
            }
            Button(modifier = Modifier.weight(1f), onClick = onSendEnter) {
                Text("Enter")
            }
            Button(modifier = Modifier.weight(1f), onClick = onDeleteChar) {
                Text("Delete")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(modifier = Modifier.weight(1f), onClick = onSendSpace) {
                Text("Space")
            }
            Button(modifier = Modifier.weight(1f), onClick = onClearText) {
                Text("Clear")
            }
            Button(modifier = Modifier.weight(1f), onClick = onConnectSPP) {
                Text(if (viewModel.isSPPConnected) "SPP Connected" else "Connect SPP")
            }
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onDisconnect
        ) {
            Text("Disconnect")
        }
        Divider()
        Text(text = "Paired Devices (tap to connect):", style = MaterialTheme.typography.titleSmall)
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.pairedDevices) { device ->
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onDeviceClick(device) }
                ) {
                    Text(text = device)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}
