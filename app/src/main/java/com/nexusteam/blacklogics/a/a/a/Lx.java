package a.a.a;

import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Iterator;
import com.nexusteam.blacklogics.utils.FileUtil;
public class Lx {
	
	public static String a() {
		return "include ':app'\r\n";
	}
	
	public static String a(String widgetName) {
		return widgetName.substring(0, 1).toUpperCase() +
		widgetName.substring(1) +
		"Adapter";
	}
	
	public static String a(String componentName, int value) {
		return "public final int REQ_CD_" + componentName.toUpperCase() + " = " + value + ";";
	}
	public static String b(String packageName) {
		return "package " + packageName + ";\r\n" +
		"\r\n" +
		"import android.app.Activity;\r\n" +
		"import android.bluetooth.BluetoothAdapter;\r\n" +
		"import android.bluetooth.BluetoothDevice;\r\n" +
		"import android.content.Intent;\r\n" +
		"\r\n" +
		"import java.util.ArrayList;\r\n" +
		"import java.util.HashMap;\r\n" +
		"import java.util.Set;\r\n" +
		"import java.util.UUID;\r\n" +
		"\r\n" +
		"public class BluetoothConnect {\r\n" +
		"private static final String DEFAULT_UUID = \"00001101-0000-1000-8000-00805F9B34FB\";\r\n" +
		"\r\n" +
		"private Activity activity;\r\n" +
		"\r\n" +
		"private BluetoothAdapter bluetoothAdapter;\r\n" +
		"\r\n" +
		"public BluetoothConnect(Activity activity) {\r\n" +
		"this.activity = activity;\r\n" +
		"this.bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();\r\n" +
		"}\r\n" +
		"\r\n" +
		"public boolean isBluetoothEnabled() {\r\n" +
		"if (bluetoothAdapter != null) return true;\r\n" +
		"\r\n" +
		"return false;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public boolean isBluetoothActivated() {\r\n" +
		"if (bluetoothAdapter == null) return false;\r\n" +
		"\r\n" +
		"return bluetoothAdapter.isEnabled();\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void activateBluetooth() {\r\n" +
		"Intent intent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);\r\n" +
		"activity.startActivity(intent);\r\n" +
		"}\r\n" +
		"\r\n" +
		"public String getRandomUUID() {\r\n" +
		"return String.valueOf(UUID.randomUUID());\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void getPairedDevices(ArrayList<HashMap<String, Object>> results) {\r\n" +
		"Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();\r\n" +
		"\r\n" +
		"if (pairedDevices.size() > 0) {\r\n" +
		"for (BluetoothDevice device : pairedDevices) {\r\n" +
		"HashMap<String, Object> result = new HashMap<>();\r\n" +
		"result.put(\"name\", device.getName());\r\n" +
		"result.put(\"address\", device.getAddress());\r\n" +
		"\r\n" +
		"results.add(result);\r\n" +
		"}\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void readyConnection(BluetoothConnectionListener listener, String tag) {\r\n" +
		"if (BluetoothController.getInstance().getState().equals(BluetoothController.STATE_NONE)) {\r\n" +
		"BluetoothController.getInstance().start(this, listener, tag, UUID.fromString(DEFAULT_UUID), bluetoothAdapter);\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void readyConnection(BluetoothConnectionListener listener, String uuid, String tag) {\r\n" +
		"if (BluetoothController.getInstance().getState().equals(BluetoothController.STATE_NONE)) {\r\n" +
		"BluetoothController.getInstance().start(this, listener, tag, UUID.fromString(uuid), bluetoothAdapter);\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"\r\n" +
		"public void startConnection(BluetoothConnectionListener listener, String address, String tag) {\r\n" +
		"BluetoothDevice device = bluetoothAdapter.getRemoteDevice(address);\r\n" +
		"\r\n" +
		"BluetoothController.getInstance().connect(device, this, listener, tag, UUID.fromString(DEFAULT_UUID), bluetoothAdapter);\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void startConnection(BluetoothConnectionListener listener, String uuid, String address, String tag) {\r\n" +
		"BluetoothDevice device = bluetoothAdapter.getRemoteDevice(address);\r\n" +
		"\r\n" +
		"BluetoothController.getInstance().connect(device, this, listener, tag, UUID.fromString(uuid), bluetoothAdapter);\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void stopConnection(BluetoothConnectionListener listener, String tag) {\r\n" +
		"BluetoothController.getInstance().stop(this, listener, tag);\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void sendData(BluetoothConnectionListener listener, String data, String tag) {\r\n" +
		"String state = BluetoothController.getInstance().getState();\r\n" +
		"\r\n" +
		"if (!state.equals(BluetoothController.STATE_CONNECTED)) {\r\n" +
		"listener.onConnectionError(tag, state, \"Bluetooth is not connected yet\");\r\n" +
		"return;\r\n" +
		"}\r\n" +
		"\r\n" +
		"BluetoothController.getInstance().write(data.getBytes());\r\n" +
		"}\r\n" +
		"\r\n" +
		"public Activity getActivity() {\r\n" +
		"return activity;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public interface BluetoothConnectionListener {\r\n" +
		"void onConnected(String tag, HashMap<String, Object> deviceData);\r\n" +
		"void onDataReceived(String tag, byte[] data, int bytes);\r\n" +
		"void onDataSent(String tag, byte[] data);\r\n" +
		"void onConnectionError(String tag, String connectionState, String message);\r\n" +
		"void onConnectionStopped(String tag);\r\n" +
		"}\r\n" +
		"}\r\n";
	}
	public static String c(String packageName) {
		return "package " + packageName + ";\r\n" +
		"\r\n" +
		"import android.bluetooth.BluetoothAdapter;\r\n" +
		"import android.bluetooth.BluetoothDevice;\r\n" +
		"import android.bluetooth.BluetoothServerSocket;\r\n" +
		"import android.bluetooth.BluetoothSocket;\r\n" +
		"\r\n" +
		"import java.io.InputStream;\r\n" +
		"import java.io.OutputStream;\r\n" +
		"import java.util.HashMap;\r\n" +
		"import java.util.UUID;\r\n" +
		"\r\n" +
		"public class BluetoothController {\r\n" +
		"public static final String STATE_NONE = \"none\";\r\n" +
		"public static final String STATE_LISTEN = \"listen\";\r\n" +
		"public static final String STATE_CONNECTING = \"connecting\";\r\n" +
		"public static final String STATE_CONNECTED = \"connected\";\r\n" +
		"\r\n" +
		"private AcceptThread acceptThread;\r\n" +
		"private ConnectThread connectThread;\r\n" +
		"private ConnectedThread connectedThread;\r\n" +
		"\r\n" +
		"private String state = STATE_NONE;\r\n" +
		"\r\n" +
		"private static BluetoothController instance;\r\n" +
		"\r\n" +
		"public static synchronized BluetoothController getInstance() {\r\n" +
		"if (instance == null) {\r\n" +
		"instance = new BluetoothController();\r\n" +
		"}\r\n" +
		"\r\n" +
		"return instance;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public synchronized void start(BluetoothConnect bluetoothConnect, BluetoothConnect.BluetoothConnectionListener listener, String tag, UUID uuid, BluetoothAdapter bluetoothAdapter) {\r\n" +
		"if (connectThread != null) {\r\n" +
		"connectThread.cancel();\r\n" +
		"connectThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"if (connectedThread != null) {\r\n" +
		"connectedThread.cancel();\r\n" +
		"connectedThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"if (acceptThread != null) {\r\n" +
		"acceptThread.cancel();\r\n" +
		"acceptThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"acceptThread = new AcceptThread(bluetoothConnect, listener, tag, uuid, bluetoothAdapter);\r\n" +
		"acceptThread.start();}\r\n" +
		"\r\n" +
		"public synchronized void connect(BluetoothDevice device, BluetoothConnect bluetoothConnect, BluetoothConnect.BluetoothConnectionListener listener, String tag, UUID uuid, BluetoothAdapter bluetoothAdapter) {\r\n" +
		"if (state.equals(STATE_CONNECTING)) {\r\n" +
		"if (connectThread != null) {\r\n" +
		"connectThread.cancel();\r\n" +
		"connectThread = null;\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"if (connectedThread != null) {\r\n" +
		"connectedThread.cancel();\r\n" +
		"connectedThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"connectThread = new ConnectThread(device, bluetoothConnect, listener, tag, uuid, bluetoothAdapter);\r\n" +
		"connectThread.start();\r\n" +
		"}\r\n" +
		"\r\n" +
		"public synchronized void connected(BluetoothSocket socket, final BluetoothDevice device, BluetoothConnect bluetoothConnect, final BluetoothConnect.BluetoothConnectionListener listener, final String tag) {\r\n" +
		"if (connectThread != null) {\r\n" +
		"connectThread.cancel();\r\n" +
		"connectThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"if (connectedThread != null) {\r\n" +
		"connectedThread.cancel();\r\n" +
		"connectedThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"if (acceptThread != null) {\r\n" +
		"acceptThread.cancel();\r\n" +
		"acceptThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"connectedThread = new ConnectedThread(socket, bluetoothConnect, listener, tag);\r\n" +
		"connectedThread.start();\r\n" +
		"\r\n" +
		"bluetoothConnect.getActivity().runOnUiThread(new Runnable() {\r\n" +
		"@Override\r\n" +
		"public void run() {\r\n" +
		"HashMap<String, Object> deviceMap = new HashMap<>();\r\n" +
		"deviceMap.put(\"name\", device.getName());\r\n" +
		"deviceMap.put(\"address\", device.getAddress());\r\n" +
		"\r\n" +
		"listener.onConnected(tag, deviceMap);\r\n" +
		"}\r\n" +
		"});\r\n" +
		"}\r\n" +
		"\r\n" +
		"public synchronized void stop(BluetoothConnect bluetoothConnect, final BluetoothConnect.BluetoothConnectionListener listener, final String tag) {\r\n" +
		"if (connectThread != null) {\r\n" +
		"connectThread.cancel();\r\n" +
		"connectThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"if (connectedThread != null) {\r\n" +
		"connectedThread.cancel();\r\n" +
		"connectedThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"if (acceptThread != null) {\r\n" +
		"acceptThread.cancel();\r\n" +
		"acceptThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"state = STATE_NONE;\r\n" +
		"\r\n" +
		"bluetoothConnect.getActivity().runOnUiThread(new Runnable() {\r\n" +
		"@Override\r\n" +
		"public void run() {\r\n" +
		"listener.onConnectionStopped(tag);\r\n" +
		"}\r\n" +
		"});\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void write(byte[] out) {\r\n" +
		"ConnectedThread r;\r\n" +
		"\r\n" +
		"synchronized (this) {\r\n" +
		"if (!state.equals(STATE_CONNECTED)) return;\r\n" +
		"r = connectedThread;\r\n" +
		"}\r\n" +
		"\r\n" +
		"r.write(out);\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void connectionFailed(BluetoothConnect bluetoothConnect, final BluetoothConnect.BluetoothConnectionListener listener, final String tag, final String message) {\r\n" +
		"state = STATE_NONE;\r\n" +
		"\r\n" +
		"bluetoothConnect.getActivity().runOnUiThread(new Runnable() {\r\n" +
		"@Override\r\n" +
		"public void run() {\r\n" +
		"listener.onConnectionError(tag, state, message);\r\n" +
		"}\r\n" +
		"});\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void connectionLost(BluetoothConnect bluetoothConnect, final BluetoothConnect.BluetoothConnectionListener listener, final String tag) {\r\n" +
		"state = STATE_NONE;\r\n" +
		"\r\n" +
		"bluetoothConnect.getActivity().runOnUiThread(new Runnable() {\r\n" +
		"@Override\r\n" +
		"public void run() {\r\n" +
		"listener.onConnectionError(tag, state, \"Bluetooth connection is disconnected\");\r\n" +
		"}\r\n" +
		"});\r\n" +
		"}\r\n" +
		"\r\n" +
		"public String getState() {\r\n" +
		"return state;\r\n" +
		"}\r\n" +
		"\r\n" +
		"private class AcceptThread extends Thread {\r\n" +
		"private BluetoothServerSocket serverSocket;\r\n" +
		"\r\n" +
		"private BluetoothConnect bluetoothConnect;\r\n" +
		"private BluetoothConnect.BluetoothConnectionListener listener;\r\n" +
		"private String tag;\r\n" +
		"\r\n" +
		"public AcceptThread(BluetoothConnect bluetoothConnect, BluetoothConnect.BluetoothConnectionListener listener, String tag, UUID uuid, BluetoothAdapter bluetoothAdapter) {\r\n" +
		"this.bluetoothConnect = bluetoothConnect;\r\n" +
		"this.listener = listener;\r\n" +
		"this.tag = tag;\r\n" +
		"\r\n" +
		"try {\r\n" +
		"serverSocket = bluetoothAdapter.listenUsingRfcommWithServiceRecord(tag, uuid);\r\n" +
		"} catch (Exception e) {\r\n" +
		"e.printStackTrace();\r\n" +
		"}\r\n" +
		"\r\n" +
		"state = STATE_LISTEN;\r\n" +
		"}\r\n" +
		"\r\n" +
		"@Override\r\n" +
		"public void run() {\r\n" +
		"BluetoothSocket bluetoothSocket;\r\n" +
		"\r\n" +
		"while (!state.equals(STATE_CONNECTED)) {\r\n" +
		"try {\r\n" +
		"bluetoothSocket = serverSocket.accept();\r\n" +
		"} catch (Exception e) {\r\n" +
		"e.printStackTrace();\r\n" +
		"break;\r\n" +
		"}\r\n" +
		"\r\n" +
		"if (bluetoothSocket != null) {\r\n" +
		"synchronized (BluetoothController.this) {\r\n" +
		"switch (state) {\r\n" +
		"case STATE_LISTEN:\r\n" +
		"case STATE_CONNECTING:\r\n" +
		"connected(bluetoothSocket, bluetoothSocket.getRemoteDevice(), bluetoothConnect, listener, tag);\r\n" +
		"break;\r\n" +
		"case STATE_NONE:\r\n" +
		"case STATE_CONNECTED:\r\n" +
		"try {\r\n" +
		"bluetoothSocket.close();\r\n" +
		"} catch (Exception e) {\r\n" +
		"e.printStackTrace();\r\n" +
		"}\r\n" +
		"break;\r\n" +
		"}\r\n" +
		"}\r\n" +
		"}\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void cancel() {\r\n" +
		"try {\r\n" +
		"serverSocket.close();\r\n" +
		"} catch (Exception e) {\r\n" +
		"e.printStackTrace();\r\n" +
		"}\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"private class ConnectThread extends Thread {\r\n" +
		"private BluetoothDevice device;\r\n" +
		"private BluetoothSocket socket;\r\n" +
		"\r\n" +
		"private BluetoothConnect bluetoothConnect;\r\n" +
		"private BluetoothConnect.BluetoothConnectionListener listener;\r\n" +
		"private String tag;\r\n" +
		"private BluetoothAdapter bluetoothAdapter;\r\n" +
		"\r\n" +
		"public ConnectThread(BluetoothDevice device, BluetoothConnect bluetoothConnect, BluetoothConnect.BluetoothConnectionListener listener, String tag, UUID uuid, BluetoothAdapter bluetoothAdapter) {\r\n" +
		"this.device = device;\r\n" +
		"this.bluetoothConnect = bluetoothConnect;\r\n" +
		"this.listener = listener;\r\n" +
		"this.tag = tag;\r\n" +
		"this.bluetoothAdapter = bluetoothAdapter;\r\n" +
		"\r\n" +
		"try {\r\n" +
		"socket = device.createRfcommSocketToServiceRecord(uuid);\r\n" +
		"} catch (Exception e) {\r\n" +
		"e.printStackTrace();\r\n" +
		"}\r\n" +
		"\r\n" +
		"state = STATE_CONNECTING;\r\n" +
		"}\r\n" +
		"\r\n" +
		"@Override\r\n" +
		"public void run() {\r\n" +
		"bluetoothAdapter.cancelDiscovery();\r\n" +
		"\r\n" +
		"try {\r\n" +
		"socket.connect();\r\n" +
		"} catch (Exception e) {\r\n" +
		"try {\r\n" +
		"socket.close();\r\n" +
		"} catch (Exception e2) {\r\n" +
		"e2.printStackTrace();\r\n" +
		"}\r\n" +
		"connectionFailed(bluetoothConnect, listener, tag, e.getMessage());\r\n" +
		"return;\r\n" +
		"}\r\n" +
		"\r\n" +
		"synchronized (BluetoothController.this) {\r\n" +
		"connectThread = null;\r\n" +
		"}\r\n" +
		"\r\n" +
		"connected(socket, device, bluetoothConnect, listener, tag);\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void cancel() {\r\n" +
		"try {\r\n" +
		"socket.close();\r\n" +
		"} catch (Exception e) {\r\n" +
		"e.printStackTrace();\r\n" +
		"}\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"private class ConnectedThread extends Thread {\r\n" +
		"private BluetoothSocket socket;\r\n" +
		"private InputStream inputStream;\r\n" +
		"private OutputStream outputStream;\r\n" +
		"\r\n" +
		"private BluetoothConnect bluetoothConnect;\r\n" +
		"private BluetoothConnect.BluetoothConnectionListener listener;\r\n" +
		"private String tag;\r\n" +
		"\r\n" +
		"public ConnectedThread(BluetoothSocket socket, BluetoothConnect bluetoothConnect, BluetoothConnect.BluetoothConnectionListener listener, String tag) {\r\n" +
		"this.bluetoothConnect = bluetoothConnect;\r\n" +
		"this.listener = listener;\r\n" +
		"this.tag = tag;\r\n" +
		"\r\n" +
		"this.socket = socket;\r\n" +
		"\r\n" +
		"try {\r\n" +
		"inputStream = socket.getInputStream();\r\n" +
		"outputStream = socket.getOutputStream();\r\n" +
		"} catch (Exception e) {\r\n" +
		"e.printStackTrace();\r\n" +
		"}\r\n" +
		"\r\n" +
		"state = STATE_CONNECTED;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void run() {\r\n" +
		"while (state.equals(STATE_CONNECTED)) {\r\n" +
		"try {\r\n" +
		"final byte[] buffer = new byte[1024];\r\n" +
		"final int bytes = inputStream.read(buffer);\r\n" +
		"\r\n" +
		"bluetoothConnect.getActivity().runOnUiThread(new Runnable() {\r\n" +
		"@Override\r\n" +
		"public void run() {\r\n" +
		"listener.onDataReceived(tag, buffer, bytes);\r\n" +
		"}\r\n" +
		"});\r\n" +
		"} catch (Exception e) {\r\n" +
		"e.printStackTrace();\r\n" +
		"connectionLost(bluetoothConnect, listener, tag);\r\n" +
		"break;\r\n" +
		"}\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void write(final byte[] buffer) {\r\n" +
		"try {\r\n" +
		"outputStream.write(buffer);\r\n" +
		"\r\n" +
		"bluetoothConnect.getActivity().runOnUiThread(new Runnable() {\r\n" +
		"@Override\r\n" +
		"public void run() {\r\n" +
		"listener.onDataSent(tag, buffer);\r\n" +
		"}\r\n" +
		"});\r\n" +
		"} catch (Exception e) {\r\n" +
		"e.printStackTrace();\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void cancel() {\r\n" +
		"try {\r\n" +
		"socket.close();\r\n" +
		"} catch (Exception e) {\r\n" +
		"e.printStackTrace();\r\n" +
		"}\r\n" +
		"}\r\n" +
		"}\r\n" +
		"}\r\n";
	}
	
	public static String e(String packageName) {
		return "package " + packageName + ";\r\n" +
		"\r\n" +
		"import android.content.ContentResolver;\r\n" +
		"import android.content.ContentUris;\r\n" +
		"import android.content.Context;\r\n" +
		"import android.database.Cursor;\r\n" +
		"import android.graphics.Bitmap;\r\n" +
		"import android.graphics.BitmapFactory;\r\n" +
		"import android.graphics.Canvas;\r\n" +
		"import android.graphics.ColorFilter;\r\n" +
		"import android.graphics.ColorMatrix;\r\n" +
		"import android.graphics.ColorMatrixColorFilter;\r\n" +
		"import android.graphics.LightingColorFilter;\r\n" +
		"import android.graphics.Matrix;\r\n" +
		"import android.graphics.Paint;\r\n" +
		"import android.graphics.PorterDuff;\r\n" +
		"import android.graphics.PorterDuffXfermode;\r\n" +
		"import android.graphics.Rect;\r\n" +
		"import android.graphics.RectF;\r\n" +
		"import android.media.ExifInterface;\r\n" +
		"import android.net.Uri;\r\n" +
		"import android.os.Environment;\r\n" +
		"import android.provider.DocumentsContract;\r\n" +
		"import android.provider.MediaStore;\r\n" +
		"import android.text.TextUtils;\r\n" +
		"\r\n" +
		"import java.io.File;\r\n" +
		"import java.io.FileInputStream;\r\n" +
		"import java.io.FileOutputStream;\r\n" +
		"import java.io.FileReader;\r\n" +
		"import java.io.FileWriter;\r\n" +
		"import java.io.IOException;\r\n" +
		"import java.net.URLDecoder;\r\n" +
		"import java.text.SimpleDateFormat;\r\n" +
		"import java.util.ArrayList;\r\n" +
		"import java.util.Date;\r\n" +
		"\r\n" +
		"public class FileUtil {\r\n" +
		"\r\n" +
		"    private static void createNewFile(String path) {\r\n" +
		"        int lastSep = path.lastIndexOf(File.separator);\r\n" +
		"        if (lastSep > 0) {\r\n" +
		"            String dirPath = path.substring(0, lastSep);\r\n" +
		"            makeDir(dirPath);\r\n" +
		"        }\r\n" +
		"\r\n" +
		"        File file = new File(path);\r\n" +
		"\r\n" +
		"        try {\r\n" +
		"            if (!file.exists()) file.createNewFile();\r\n" +
		"        } catch (IOException e) {\r\n" +
		"            e.printStackTrace();\r\n" +
		"        }\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static String readFile(String path) {\r\n" +
		"        createNewFile(path);\r\n" +
		"\r\n" +
		"        StringBuilder sb = new StringBuilder();\r\n" +
		"        FileReader fr = null;\r\n" +
		"        try {\r\n" +
		"            fr = new FileReader(new File(path));\r\n" +
		"\r\n" +
		"            char[] buff = new char[1024];\r\n" +
		"            int length = 0;\r\n" +
		"\r\n" +
		"            while ((length = fr.read(buff)) > 0) {\r\n" +
		"                sb.append(new String(buff, 0, length));\r\n" +
		"            }\r\n" +
		"        } catch (IOException e) {\r\n" +
		"            e.printStackTrace();\r\n" +
		"        } finally {\r\n" +
		"            if (fr != null) {\r\n" +
		"                try {\r\n" +
		"                    fr.close();\r\n" +
		"                } catch (Exception e) {\r\n" +
		"                    e.printStackTrace();\r\n" +
		"                }\r\n" +
		"            }\r\n" +
		"        }\r\n" +
		"\r\n" +
		"        return sb.toString();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void writeFile(String path, String str) {\r\n" +
		"        createNewFile(path);\r\n" +
		"        FileWriter fileWriter = null;\r\n" +
		"\r\n" +
		"        try {\r\n" +
		"            fileWriter = new FileWriter(new File(path), false);\r\n" +
		"            fileWriter.write(str);\r\n" +
		"            fileWriter.flush();\r\n" +
		"        } catch (IOException e) {\r\n" +
		"            e.printStackTrace();\r\n" +
		"        } finally {\r\n" +
		"            try {\r\n" +
		"                if (fileWriter != null)\r\n" +
		"                    fileWriter.close();\r\n" +
		"            } catch (IOException e) {\r\n" +
		"                e.printStackTrace();\r\n" +
		"            }\r\n" +
		"        }\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void copyFile(String sourcePath, String destPath) {\r\n" +
		"        if (!isExistFile(sourcePath)) return;\r\n" +
		"        createNewFile(destPath);\r\n" +
		"\r\n" +
		"        FileInputStream fis = null;\r\n" +
		"        FileOutputStream fos = null;\r\n" +
		"\r\n" +
		"        try {\r\n" +
		"            fis = new FileInputStream(sourcePath);\r\n" +
		"            fos = new FileOutputStream(destPath, false);\r\n" +
		"\r\n" +
		"            byte[] buff = new byte[1024];\r\n" +
		"            int length = 0;\r\n" +
		"\r\n" +
		"            while ((length = fis.read(buff)) > 0) {\r\n" +
		"                fos.write(buff, 0, length);\r\n" +
		"            }\r\n" +
		"        } catch (IOException e) {\r\n" +
		"            e.printStackTrace();\r\n" +
		"        } finally {\r\n" +
		"            if (fis != null) {\r\n" +
		"                try {\r\n" +
		"                    fis.close();\r\n" +
		"                } catch (IOException e) {\r\n" +
		"                    e.printStackTrace();\r\n" +
		"                }\r\n" +
		"            }\r\n" +
		"            if (fos != null) {\r\n" +
		"                try {\r\n" +
		"                    fos.close();\r\n" +
		"                } catch (IOException e) {\r\n" +
		"                    e.printStackTrace();\r\n" +
		"                }\r\n" +
		"            }\r\n" +
		"        }\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void copyDir(String oldPath, String newPath) {\r\n" +
		"        File oldFile = new File(oldPath);\r\n" +
		"        File[] files = oldFile.listFiles();\r\n" +
		"        File newFile = new File(newPath);\r\n" +
		"        if (!newFile.exists()) {\r\n" +
		"            newFile.mkdirs();\r\n" +
		"        }\r\n" +
		"        for (File file : files) {\r\n" +
		"            if (file.isFile()) {\r\n" +
		"                copyFile(file.getPath(), newPath + \"/\" + file.getName());\r\n" +
		"            } else if (file.isDirectory()) {\r\n" +
		"                copyDir(file.getPath(), newPath + \"/\" + file.getName());\r\n" +
		"            }\r\n" +
		"        }\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void moveFile(String sourcePath, String destPath) {\r\n" +
		"        copyFile(sourcePath, destPath);\r\n" +
		"        deleteFile(sourcePath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void deleteFile(String path) {\r\n" +
		"        File file = new File(path);\r\n" +
		"\r\n" +
		"        if (!file.exists()) return;\r\n" +
		"\r\n" +
		"        if (file.isFile()) {\r\n" +
		"            file.delete();\r\n" +
		"            return;\r\n" +
		"        }\r\n" +
		"\r\n" +
		"        File[] fileArr = file.listFiles();\r\n" +
		"\r\n" +
		"        if (fileArr != null) {\r\n" +
		"            for (File subFile : fileArr) {\r\n" +
		"                if (subFile.isDirectory()) {\r\n" +
		"                    deleteFile(subFile.getAbsolutePath());\r\n" +
		"                }\r\n" +
		"\r\n" +
		"                if (subFile.isFile()) {\r\n" +
		"                    subFile.delete();\r\n" +
		"                }\r\n" +
		"            }\r\n" +
		"        }\r\n" +
		"\r\n" +
		"        file.delete();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static boolean isExistFile(String path) {\r\n" +
		"        File file = new File(path);\r\n" +
		"        return file.exists();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void makeDir(String path) {\r\n" +
		"        if (!isExistFile(path)) {\r\n" +
		"            File file = new File(path);\r\n" +
		"            file.mkdirs();\r\n" +
		"        }\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void listDir(String path, ArrayList<String> list) {\r\n" +
		"        File dir = new File(path);\r\n" +
		"        if (!dir.exists() || dir.isFile()) return;\r\n" +
		"\r\n" +
		"        File[] listFiles = dir.listFiles();\r\n" +
		"        if (listFiles == null || listFiles.length <= 0) return;\r\n" +
		"\r\n" +
		"        if (list == null) return;\r\n" +
		"        list.clear();\r\n" +
		"        for (File file : listFiles) {\r\n" +
		"            list.add(file.getAbsolutePath());\r\n" +
		"        }\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static boolean isDirectory(String path) {\r\n" +
		"        if (!isExistFile(path)) return false;\r\n" +
		"        return new File(path).isDirectory();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static boolean isFile(String path) {\r\n" +
		"        if (!isExistFile(path)) return false;\r\n" +
		"        return new File(path).isFile();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static long getFileLength(String path) {\r\n" +
		"        if (!isExistFile(path)) return 0;\r\n" +
		"        return new File(path).length();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static String getExternalStorageDir() {\r\n" +
		"        return Environment.getExternalStorageDirectory().getAbsolutePath();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static String getPackageDataDir(Context context) {\r\n" +
		"        return context.getExternalFilesDir(null).getAbsolutePath();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static String getPublicDir(String type) {\r\n" +
		"        return Environment.getExternalStoragePublicDirectory(type).getAbsolutePath();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static String convertUriToFilePath(final Context context, final Uri uri) {\r\n" +
		"        String path = null;\r\n" +
		"        if (DocumentsContract.isDocumentUri(context, uri)) {\r\n" +
		"            if (isExternalStorageDocument(uri)) {\r\n" +
		"                final String docId = DocumentsContract.getDocumentId(uri);\r\n" +
		"                final String[] split = docId.split(\":\");\r\n" +
		"                final String type = split[0];\r\n" +
		"\r\n" +
		"                if (\"primary\".equalsIgnoreCase(type)) {\r\n" +
		"                    path = Environment.getExternalStorageDirectory() + \"/\" + split[1];\r\n" +
		"                }\r\n" +
		"            } else if (isDownloadsDocument(uri)) {\r\n" +
		"                final String id = DocumentsContract.getDocumentId(uri);\r\n" +
		"\r\n" +
		"                if (!TextUtils.isEmpty(id)) {\r\n" +
		"                    if (id.startsWith(\"raw:\")) {\r\n" +
		"                        return id.replaceFirst(\"raw:\", \"\");\r\n" +
		"                    }\r\n" +
		"                }\r\n" +
		"\r\n" +
		"                final Uri contentUri = ContentUris\r\n" +
		"                        .withAppendedId(Uri.parse(\"content://downloads/public_downloads\"), Long.valueOf(id));\r\n" +
		"\r\n" +
		"                path = getDataColumn(context, contentUri, null, null);\r\n" +
		"            } else if (isMediaDocument(uri)) {\r\n" +
		"                final String docId = DocumentsContract.getDocumentId(uri);\r\n" +
		"                final String[] split = docId.split(\":\");\r\n" +
		"                final String type = split[0];\r\n" +
		"\r\n" +
		"                Uri contentUri = null;\r\n" +
		"                if (\"image\".equals(type)) {\r\n" +
		"                    contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;\r\n" +
		"                } else if (\"video\".equals(type)) {\r\n" +
		"                    contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;\r\n" +
		"                } else if (\"audio\".equals(type)) {\r\n" +
		"                    contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;\r\n" +
		"                }\r\n" +
		"\r\n" +
		"                final String selection = \"_id=?\";\r\n" +
		"                final String[] selectionArgs = new String[]{\r\n" +
		"                        split[1]\r\n" +
		"                };\r\n" +
		"\r\n" +
		"                path = getDataColumn(context, contentUri, selection, selectionArgs);\r\n" +
		"            }\r\n" +
		"        } else if (ContentResolver.SCHEME_CONTENT.equalsIgnoreCase(uri.getScheme())) {\r\n" +
		"            path = getDataColumn(context, uri, null, null);\r\n" +
		"        } else if (ContentResolver.SCHEME_FILE.equalsIgnoreCase(uri.getScheme())) {\r\n" +
		"            path = uri.getPath();\r\n" +
		"        }\r\n" +
		"\r\n" +
		"        if (path != null) {\r\n" +
		"            try {\r\n" +
		"                return URLDecoder.decode(path, \"UTF-8\");\r\n" +
		"            } catch(Exception e) {\r\n" +
		"                return null;\r\n" +
		"            }\r\n" +
		"        }\r\n" +
		"        return null;\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    private static String getDataColumn(Context context, Uri uri, String selection, String[] selectionArgs) {\r\n" +
		"        final String column = MediaStore.Images.Media.DATA;\r\n" +
		"        final String[] projection = {\r\n" +
		"                column\r\n" +
		"        };\r\n" +
		"\r\n" +
		"        try (Cursor cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null)) {\r\n" +
		"            if (cursor != null && cursor.moveToFirst()) {\r\n" +
		"                final int column_index = cursor.getColumnIndexOrThrow(column);\r\n" +
		"                return cursor.getString(column_index);\r\n" +
		"            }\r\n" +
		"        } catch (Exception e) {\r\n" +
		"\r\n" +
		"        }\r\n" +
		"        return null;\r\n" +
		"    }\r\n" +
		"\r\n" +
		"\r\n" +
		"    private static boolean isExternalStorageDocument(Uri uri) {\r\n" +
		"        return \"com.android.externalstorage.documents\".equals(uri.getAuthority());\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    private static boolean isDownloadsDocument(Uri uri) {\r\n" +
		"        return \"com.android.providers.downloads.documents\".equals(uri.getAuthority());\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    private static boolean isMediaDocument(Uri uri) {\r\n" +
		"        return \"com.android.providers.media.documents\".equals(uri.getAuthority());\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    private static void saveBitmap(Bitmap bitmap, String destPath) {\r\n" +
		"        FileUtil.createNewFile(destPath);\r\n" +
		"        try (FileOutputStream out = new FileOutputStream(new File(destPath))) {\r\n" +
		"            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);\r\n" +
		"        } catch (Exception e) {\r\n" +
		"            e.printStackTrace();\r\n" +
		"        }\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static Bitmap getScaledBitmap(String path, int max) {\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(path);\r\n" +
		"\r\n" +
		"        int width = src.getWidth();\r\n" +
		"        int height = src.getHeight();\r\n" +
		"        float rate = 0.0f;\r\n" +
		"\r\n" +
		"        if (width > height) {\r\n" +
		"            rate = max / (float) width;\r\n" +
		"            height = (int) (height * rate);\r\n" +
		"            width = max;\r\n" +
		"        } else {\r\n" +
		"            rate = max / (float) height;\r\n" +
		"            width = (int) (width * rate);\r\n" +
		"            height = max;\r\n" +
		"        }\r\n" +
		"\r\n" +
		"        return Bitmap.createScaledBitmap(src, width, height, true);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {\r\n" +
		"        final int width = options.outWidth;\r\n" +
		"        final int height = options.outHeight;\r\n" +
		"        int inSampleSize = 1;\r\n" +
		"\r\n" +
		"        if (height > reqHeight || width > reqWidth) {\r\n" +
		"            final int halfHeight = height / 2;\r\n" +
		"            final int halfWidth = width / 2;\r\n" +
		"\r\n" +
		"            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {\r\n" +
		"                inSampleSize *= 2;\r\n" +
		"            }\r\n" +
		"        }\r\n" +
		"\r\n" +
		"        return inSampleSize;\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static Bitmap decodeSampleBitmapFromPath(String path, int reqWidth, int reqHeight) {\r\n" +
		"        final BitmapFactory.Options options = new BitmapFactory.Options();\r\n" +
		"        options.inJustDecodeBounds = true;\r\n" +
		"        BitmapFactory.decodeFile(path, options);\r\n" +
		"\r\n" +
		"        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);\r\n" +
		"\r\n" +
		"        options.inJustDecodeBounds = false;\r\n" +
		"        return BitmapFactory.decodeFile(path, options);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void resizeBitmapFileRetainRatio(String fromPath, String destPath, int max) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap bitmap = getScaledBitmap(fromPath, max);\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void resizeBitmapFileToSquare(String fromPath, String destPath, int max) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(fromPath);\r\n" +
		"        Bitmap bitmap = Bitmap.createScaledBitmap(src, max, max, true);\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void resizeBitmapFileToCircle(String fromPath, String destPath) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(fromPath);\r\n" +
		"        Bitmap bitmap = Bitmap.createBitmap(src.getWidth(),\r\n" +
		"                src.getHeight(), Bitmap.Config.ARGB_8888);\r\n" +
		"        Canvas canvas = new Canvas(bitmap);\r\n" +
		"\r\n" +
		"        final int color = 0xff424242;\r\n" +
		"        final Paint paint = new Paint();\r\n" +
		"        final Rect rect = new Rect(0, 0, src.getWidth(), src.getHeight());\r\n" +
		"\r\n" +
		"        paint.setAntiAlias(true);\r\n" +
		"        canvas.drawARGB(0, 0, 0, 0);\r\n" +
		"        paint.setColor(color);\r\n" +
		"        canvas.drawCircle(src.getWidth() / 2, src.getHeight() / 2,\r\n" +
		"                src.getWidth() / 2, paint);\r\n" +
		"        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));\r\n" +
		"        canvas.drawBitmap(src, rect, rect, paint);\r\n" +
		"\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void resizeBitmapFileWithRoundedBorder(String fromPath, String destPath, int pixels) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(fromPath);\r\n" +
		"        Bitmap bitmap = Bitmap.createBitmap(src.getWidth(), src\r\n" +
		"                .getHeight(), Bitmap.Config.ARGB_8888);\r\n" +
		"        Canvas canvas = new Canvas(bitmap);\r\n" +
		"\r\n" +
		"        final int color = 0xff424242;\r\n" +
		"        final Paint paint = new Paint();\r\n" +
		"        final Rect rect = new Rect(0, 0, src.getWidth(), src.getHeight());\r\n" +
		"        final RectF rectF = new RectF(rect);\r\n" +
		"        final float roundPx = pixels;\r\n" +
		"\r\n" +
		"        paint.setAntiAlias(true);\r\n" +
		"        canvas.drawARGB(0, 0, 0, 0);\r\n" +
		"        paint.setColor(color);\r\n" +
		"        canvas.drawRoundRect(rectF, roundPx, roundPx, paint);\r\n" +
		"\r\n" +
		"        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));\r\n" +
		"        canvas.drawBitmap(src, rect, rect, paint);\r\n" +
		"\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void cropBitmapFileFromCenter(String fromPath, String destPath, int w, int h) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(fromPath);\r\n" +
		"\r\n" +
		"        int width = src.getWidth();\r\n" +
		"        int height = src.getHeight();\r\n" +
		"\r\n" +
		"        if (width < w && height < h) return;\r\n" +
		"\r\n" +
		"        int x = 0;\r\n" +
		"        int y = 0;\r\n" +
		"\r\n" +
		"        if (width > w) x = (width - w) / 2;\r\n" +
		"\r\n" +
		"        if (height > h) y = (height - h) / 2;\r\n" +
		"\r\n" +
		"        int cw = w;\r\n" +
		"        int ch = h;\r\n" +
		"\r\n" +
		"        if (w > width) cw = width;\r\n" +
		"\r\n" +
		"        if (h > height) ch = height;\r\n" +
		"\r\n" +
		"        Bitmap bitmap = Bitmap.createBitmap(src, x, y, cw, ch);\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void rotateBitmapFile(String fromPath, String destPath, float angle) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(fromPath);\r\n" +
		"        Matrix matrix = new Matrix();\r\n" +
		"        matrix.postRotate(angle);\r\n" +
		"        Bitmap bitmap = Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), matrix, true);\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void scaleBitmapFile(String fromPath, String destPath, float x, float y) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(fromPath);\r\n" +
		"        Matrix matrix = new Matrix();\r\n" +
		"        matrix.postScale(x, y);\r\n" +
		"\r\n" +
		"        int w = src.getWidth();\r\n" +
		"        int h = src.getHeight();\r\n" +
		"\r\n" +
		"        Bitmap bitmap = Bitmap.createBitmap(src, 0, 0, w, h, matrix, true);\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void skewBitmapFile(String fromPath, String destPath, float x, float y) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(fromPath);\r\n" +
		"        Matrix matrix = new Matrix();\r\n" +
		"        matrix.postSkew(x, y);\r\n" +
		"\r\n" +
		"        int w = src.getWidth();\r\n" +
		"        int h = src.getHeight();\r\n" +
		"\r\n" +
		"        Bitmap bitmap = Bitmap.createBitmap(src, 0, 0, w, h, matrix, true);\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void setBitmapFileColorFilter(String fromPath, String destPath, int color) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(fromPath);\r\n" +
		"        Bitmap bitmap = Bitmap.createBitmap(src, 0, 0,\r\n" +
		"                src.getWidth() - 1, src.getHeight() - 1);\r\n" +
		"        Paint p = new Paint();\r\n" +
		"        ColorFilter filter = new LightingColorFilter(color, 1);\r\n" +
		"        p.setColorFilter(filter);\r\n" +
		"        Canvas canvas = new Canvas(bitmap);\r\n" +
		"        canvas.drawBitmap(bitmap, 0, 0, p);\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void setBitmapFileBrightness(String fromPath, String destPath, float brightness) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(fromPath);\r\n" +
		"        ColorMatrix cm = new ColorMatrix(new float[]\r\n" +
		"                {\r\n" +
		"                        1, 0, 0, 0, brightness,\r\n" +
		"                        0, 1, 0, 0, brightness,\r\n" +
		"                        0, 0, 1, 0, brightness,\r\n" +
		"                        0, 0, 0, 1, 0\r\n" +
		"                });\r\n" +
		"\r\n" +
		"        Bitmap bitmap = Bitmap.createBitmap(src.getWidth(), src.getHeight(), src.getConfig());\r\n" +
		"        Canvas canvas = new Canvas(bitmap);\r\n" +
		"        Paint paint = new Paint();\r\n" +
		"        paint.setColorFilter(new ColorMatrixColorFilter(cm));\r\n" +
		"        canvas.drawBitmap(src, 0, 0, paint);\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void setBitmapFileContrast(String fromPath, String destPath, float contrast) {\r\n" +
		"        if (!isExistFile(fromPath)) return;\r\n" +
		"        Bitmap src = BitmapFactory.decodeFile(fromPath);\r\n" +
		"        ColorMatrix cm = new ColorMatrix(new float[]\r\n" +
		"                {\r\n" +
		"                        contrast, 0, 0, 0, 0,\r\n" +
		"                        0, contrast, 0, 0, 0,\r\n" +
		"                        0, 0, contrast, 0, 0,\r\n" +
		"                        0, 0, 0, 1, 0\r\n" +
		"                });\r\n" +
		"\r\n" +
		"        Bitmap bitmap = Bitmap.createBitmap(src.getWidth(), src.getHeight(), src.getConfig());\r\n" +
		"        Canvas canvas = new Canvas(bitmap);\r\n" +
		"        Paint paint = new Paint();\r\n" +
		"        paint.setColorFilter(new ColorMatrixColorFilter(cm));\r\n" +
		"        canvas.drawBitmap(src, 0, 0, paint);\r\n" +
		"\r\n" +
		"        saveBitmap(bitmap, destPath);\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static int getJpegRotate(String filePath) {\r\n" +
		"        int rotate = 0;\r\n" +
		"        try {\r\n" +
		"            ExifInterface exif = new ExifInterface(filePath);\r\n" +
		"            int iOrientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, -1);\r\n" +
		"\r\n" +
		"            switch (iOrientation) {\r\n" +
		"                case ExifInterface.ORIENTATION_ROTATE_90:\r\n" +
		"                    rotate = 90;\r\n" +
		"                    break;\r\n" +
		"\r\n" +
		"                case ExifInterface.ORIENTATION_ROTATE_180:\r\n" +
		"                    rotate = 180;\r\n" +
		"                    break;\r\n" +
		"\r\n" +
		"                case ExifInterface.ORIENTATION_ROTATE_270:\r\n" +
		"                    rotate = 270;\r\n" +
		"                    break;\r\n" +
		"            }\r\n" +
		"        } catch (IOException e) {\r\n" +
		"            return 0;\r\n" +
		"        }\r\n" +
		"\r\n" +
		"        return rotate;\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static File createNewPictureFile(Context context) {\r\n" +
		"        SimpleDateFormat date = new SimpleDateFormat(\"yyyyMMdd_HHmmss\");\r\n" +
		"        String fileName = date.format(new Date()) + \".jpg\";\r\n" +
		"        return new File(context.getExternalFilesDir(Environment.DIRECTORY_DCIM).getAbsolutePath() + File.separator + fileName);\r\n" +
		"    }\r\n" +
		"}\r\n";
	}
	
	public static String g(String packageName) {
		return "package " + packageName + ";\r\n" +
		"\r\n" +
		"import com.google.gson.Gson;\r\n" +
		"\r\n" +
		"import java.io.IOException;\r\n" +
		"import java.security.SecureRandom;\r\n" +
		"import java.security.cert.CertificateException;\r\n" +
		"import java.security.cert.X509Certificate;\r\n" +
		"import java.util.HashMap;\r\n" +
		"import java.util.concurrent.TimeUnit;\r\n" +
		"\r\n" +
		"import javax.net.ssl.HostnameVerifier;\r\n" +
		"import javax.net.ssl.SSLContext;\r\n" +
		"import javax.net.ssl.SSLSession;\r\n" +
		"import javax.net.ssl.SSLSocketFactory;\r\n" +
		"import javax.net.ssl.TrustManager;\r\n" +
		"import javax.net.ssl.X509TrustManager;\r\n" +
		"\r\n" +
		"import okhttp3.Call;\r\n" +
		"import okhttp3.Callback;\r\n" +
		"import okhttp3.FormBody;\r\n" +
		"import okhttp3.Headers;\r\n" +
		"import okhttp3.HttpUrl;\r\n" +
		"import okhttp3.MediaType;\r\n" +
		"import okhttp3.OkHttpClient;\r\n" +
		"import okhttp3.Request;\r\n" +
		"import okhttp3.RequestBody;\r\n" +
		"import okhttp3.Response;\r\n" +
		"\r\n" +
		"public class RequestNetworkController {\r\n" +
		"public static final String GET = \"GET\";\r\n" +
		"public static final String POST = \"POST\";\r\n" +
		"public static final String PUT = \"PUT\";\r\n" +
		"public static final String DELETE = \"DELETE\";\r\n" +
		"\r\n" +
		"public static final int REQUEST_PARAM = 0;\r\n" +
		"public static final int REQUEST_BODY = 1;\r\n" +
		"\r\n" +
		"private static final int SOCKET_TIMEOUT = 15000;\r\n" +
		"private static final int READ_TIMEOUT = 25000;\r\n" +
		"\r\n" +
		"protected OkHttpClient client;\r\n" +
		"\r\n" +
		"private static RequestNetworkController mInstance;\r\n" +
		"\r\n" +
		"public static synchronized RequestNetworkController getInstance() {\r\n" +
		"if(mInstance == null) {\r\n" +
		"mInstance = new RequestNetworkController();\r\n" +
		"}\r\n" +
		"return mInstance;\r\n" +
		"}\r\n" +
		"\r\n" +
		"private OkHttpClient getClient() {\r\n" +
		"if (client == null) {\r\n" +
		"OkHttpClient.Builder builder = new OkHttpClient.Builder();\r\n" +
		"\r\n" +
		"try {\r\n" +
		"final TrustManager[] trustAllCerts = new TrustManager[]{\r\n" +
		"new X509TrustManager() {\r\n" +
		"@Override\r\n" +
		"public void checkClientTrusted(X509Certificate[] chain, String authType)\r\n" +
		"throws CertificateException {\r\n" +
		"}\r\n" +
		"\r\n" +
		"@Override\r\n" +
		"public void checkServerTrusted(X509Certificate[] chain, String authType)\r\n" +
		"throws CertificateException {\r\n" +
		"}\r\n" +
		"\r\n" +
		"@Override\r\n" +
		"public X509Certificate[] getAcceptedIssuers() {\r\n" +
		"return new X509Certificate[]{};\r\n" +
		"}\r\n" +
		"}\r\n" +
		"};\r\n" +
		"\r\n" +
		"final SSLContext sslContext = SSLContext.getInstance(\"TLS\");\r\n" +
		"sslContext.init(null, trustAllCerts, new SecureRandom());\r\n" +
		"final SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();\r\n" +
		"builder.sslSocketFactory(sslSocketFactory, (X509TrustManager) trustAllCerts[0]);\r\n" +
		"builder.connectTimeout(SOCKET_TIMEOUT, TimeUnit.MILLISECONDS);\r\n" +
		"builder.readTimeout(READ_TIMEOUT, TimeUnit.MILLISECONDS);\r\n" +
		"builder.writeTimeout(READ_TIMEOUT, TimeUnit.MILLISECONDS);\r\n" +
		"builder.hostnameVerifier(new HostnameVerifier() {\r\n" +
		"@Override\r\n" +
		"public boolean verify(String hostname, SSLSession session) {\r\n" +
		"return true;\r\n" +
		"}\r\n" +
		"});\r\n" +
		"} catch (Exception e) {\r\n" +
		"}\r\n" +
		"\r\n" +
		"client = builder.build();\r\n" +
		"}\r\n" +
		"\r\n" +
		"return client;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void execute(final RequestNetwork requestNetwork, String method, String url, final String tag, final RequestNetwork.RequestListener requestListener) {\r\n" +
		"Request.Builder reqBuilder = new Request.Builder();\r\n" +
		"Headers.Builder headerBuilder = new Headers.Builder();\r\n" +
		"\r\n" +
		"if (requestNetwork.getHeaders().size() > 0) {\r\n" +
		"HashMap<String, Object> headers = requestNetwork.getHeaders();\r\n" +
		"\r\n" +
		"for (HashMap.Entry<String, Object> header : headers.entrySet()) {\r\n" +
		"headerBuilder.add(header.getKey(), String.valueOf(header.getValue()));\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"try {\r\n" +
		"if (requestNetwork.getRequestType() == REQUEST_PARAM) {\r\n" +
		"if (method.equals(GET)) {\r\n" +
		"HttpUrl.Builder httpBuilder;\r\n" +
		"\r\n" +
		"try {\r\n" +
		"httpBuilder = HttpUrl.parse(url).newBuilder();\r\n" +
		"} catch (NullPointerException ne) {\r\n" +
		"throw new NullPointerException(\"unexpected url: \" + url);\r\n" +
		"}\r\n" +
		"\r\n" +
		"if (requestNetwork.getParams().size() > 0) {\r\n" +
		"HashMap<String, Object> params = requestNetwork.getParams();\r\n" +
		"\r\n" +
		"for (HashMap.Entry<String, Object> param : params.entrySet()) {\r\n" +
		"httpBuilder.addQueryParameter(param.getKey(), String.valueOf(param.getValue()));\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"reqBuilder.url(httpBuilder.build()).headers(headerBuilder.build()).get();\r\n" +
		"} else {\r\n" +
		"FormBody.Builder formBuilder = new FormBody.Builder();\r\n" +
		"if (requestNetwork.getParams().size() > 0) {\r\n" +
		"HashMap<String, Object> params = requestNetwork.getParams();\r\n" +
		"\r\n" +
		"for (HashMap.Entry<String, Object> param : params.entrySet()) {\r\n" +
		"formBuilder.add(param.getKey(), String.valueOf(param.getValue()));\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"RequestBody reqBody = formBuilder.build();\r\n" +
		"\r\n" +
		"reqBuilder.url(url).headers(headerBuilder.build()).method(method, reqBody);\r\n" +
		"}\r\n" +
		"} else {\r\n" +
		"RequestBody reqBody = RequestBody.create(MediaType.parse(\"application/json\"), new Gson().toJson(requestNetwork.getParams()));\r\n" +
		"\r\n" +
		"if (method.equals(GET)) {\r\n" +
		"reqBuilder.url(url).headers(headerBuilder.build()).get();\r\n" +
		"} else {\r\n" +
		"reqBuilder.url(url).headers(headerBuilder.build()).method(method, reqBody);\r\n" +
		"}\r\n" +
		"}\r\n" +
		"\r\n" +
		"Request req = reqBuilder.build();\r\n" +
		"\r\n" +
		"getClient().newCall(req).enqueue(new Callback() {\r\n" +
		"@Override\r\n" +
		"public void onFailure(Call call, final IOException e) {\r\n" +
		"requestNetwork.getActivity().runOnUiThread(new Runnable() {\r\n" +
		"@Override\r\n" +
		"public void run() {\r\n" +
		"requestListener.onErrorResponse(tag, e.getMessage());\r\n" +
		"}\r\n" +
		"});\r\n" +
		"}\r\n" +
		"\r\n" +
		"@Override\r\n" +
		"public void onResponse(Call call, final Response response) throws IOException {\r\n" +
		"final String responseBody = response.body().string().trim();\r\n" +
		"requestNetwork.getActivity().runOnUiThread(new Runnable() {\r\n" +
		"@Override\r\n" +
		"public void run() {\r\n" +
		"Headers b = response.headers();\r\n" +
		"HashMap<String, Object> map = new HashMap<>();\r\n" +
		"for (String s : b.names()) {\r\n" +
		"map.put(s, b.get(s) != null ? b.get(s) : \"null\");\r\n" +
		"}\r\n" +
		"requestListener.onResponse(tag, responseBody, map);\r\n" +
		"}\r\n" +
		"});\r\n" +
		"}\r\n" +
		"});\r\n" +
		"} catch (Exception e) {\r\n" +
		"requestListener.onErrorResponse(tag, e.getMessage());\r\n" +
		"}\r\n" +
		"}\r\n" +
		"}\r\n";
	}
	
	public static String h(String packageName) {
		return "package " + packageName + ";\r\n" +
		"\r\n" +
		"import android.app.Activity;\r\n" +
		"\r\n" +
		"import java.util.HashMap;\r\n" +
		"\r\n" +
		"public class RequestNetwork {\r\n" +
		"private HashMap<String, Object> params = new HashMap<>();\r\n" +
		"private HashMap<String, Object> headers = new HashMap<>();\r\n" +
		"\r\n" +
		"private Activity activity;\r\n" +
		"\r\n" +
		"private int requestType = 0;\r\n" +
		"\r\n" +
		"public RequestNetwork(Activity activity) {\r\n" +
		"this.activity = activity;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void setHeaders(HashMap<String, Object> headers) {\r\n" +
		"this.headers = headers;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void setParams(HashMap<String, Object> params, int requestType) {\r\n" +
		"this.params = params;\r\n" +
		"this.requestType = requestType;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public HashMap<String, Object> getParams() {\r\n" +
		"return params;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public HashMap<String, Object> getHeaders() {\r\n" +
		"return headers;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public Activity getActivity() {\r\n" +
		"return activity;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public int getRequestType() {\r\n" +
		"return requestType;\r\n" +
		"}\r\n" +
		"\r\n" +
		"public void startRequestNetwork(String method, String url, String tag, RequestListener requestListener) {\r\n" +
		"RequestNetworkController.getInstance().execute(this, method, url, tag, requestListener);\r\n" +
		"}\r\n" +
		"\r\n" +
		"public interface RequestListener {\r\n" +
		"public void onResponse(String tag, String response, HashMap<String, Object> responseHeaders);\r\n" +
		"public void onErrorResponse(String tag, String message);\r\n" +
		"}\r\n" +
		"}\r\n";
	}
	
	public static String k(String packageName) {
		return "package " + packageName + ";\r\n" +
		"\r\n" +
		"import androidx.annotation.NonNull;\r\n" +
		"import com.google.firebase.messaging.FirebaseMessagingService;\r\n" +
		"import com.google.firebase.messaging.RemoteMessage;\r\n" +
		"import java.util.Map;\r\n" +
		"\r\n" +
		"public class MyFirebaseMessagingService extends FirebaseMessagingService {\r\n" +
		"\r\n" +
		"\t@Override\r\n" +
		"\tpublic void onMessageReceived(@NonNull RemoteMessage remoteMessage) {\r\n" +
		"\t\tfinal String _from = remoteMessage.getFrom();\r\n" +
		"\t\tfinal Map<String, String> _data = remoteMessage.getData();\r\n" +
		"\t}\r\n" +
		"\r\n" +
		"\t@Override\r\n" +
		"\tpublic void onNewToken(@NonNull String token) {\r\n" +
		"\t\tfinal String _newToken = token;\r\n" +
		"\t}\r\n" +
		"\r\n" +
		"\t@Override\r\n" +
		"\tpublic void onMessageSent(@NonNull String msgId) {\r\n" +
		"\t\tfinal String _messageId = msgId;\r\n" +
		"\t}\r\n" +
		"\r\n" +
		"\t@Override\r\n" +
		"\tpublic void onSendError(@NonNull String msgId, @NonNull Exception exception) {\r\n" +
		"\t\tfinal String _messageId = msgId;\r\n" +
		"\t\tfinal String _errorMessage = exception.getMessage();\r\n" +
		"\t}\r\n" +
		"}\r\n";
	}
	
	public static String i(String packageName) {
		return "package " + packageName + ";\r\n" +
		"import android.app.*;\r\n" +
		"import android.content.*;\r\n" +
		"import android.graphics.drawable.*;\r\n" +
		"import android.net.*;\r\n" +
		"import android.util.*;\r\n" +
		"import android.view.*;\r\n" +
		"import android.view.inputmethod.*;\r\n" +
		"import android.widget.*;\r\n" +
		"\r\n" +
		"import java.io.*;\r\n" +
		"import java.util.*;\n" +
		"\r\n" +
		"public class BlackLogicsUtil {\r\n" +
		"\r\n" +
		"    public static int TOP = 1;\r\n" +
		"    public static int CENTER = 2;\r\n" +
		"    public static int BOTTOM = 3;\r\n" +
		"\r\n" +
		"    public static void CustomToast(Context _context, String _message, int _textColor, int _textSize, int _bgColor, int _radius, int _gravity) {\r\n" +
		"        Toast _toast = Toast.makeText(_context, _message, Toast.LENGTH_SHORT);\r\n" +
		"        View _view = _toast.getView();\r\n" +
		"        TextView _textView = _view.findViewById(android.R.id.message);\r\n" +
		"        _textView.setTextSize(_textSize);\r\n" +
		"        _textView.setTextColor(_textColor);\r\n" +
		"        _textView.setGravity(Gravity.CENTER);\r\n" +
		"\r\n" +
		"        GradientDrawable _gradientDrawable = new GradientDrawable();\r\n" +
		"        _gradientDrawable.setColor(_bgColor);\r\n" +
		"        _gradientDrawable.setCornerRadius(_radius);\r\n" +
		"        _view.setBackgroundDrawable(_gradientDrawable);\r\n" +
		"        _view.setPadding(15, 10, 15, 10);\r\n" +
		"        _view.setElevation(10);\r\n" +
		"\r\n" +
		"        switch (_gravity) {\r\n" +
		"            case 1:\r\n" +
		"                _toast.setGravity(Gravity.TOP, 0, 150);\r\n" +
		"                break;\r\n" +
		"\r\n" +
		"            case 2:\r\n" +
		"                _toast.setGravity(Gravity.CENTER, 0, 0);\r\n" +
		"                break;\r\n" +
		"\r\n" +
		"            case 3:\r\n" +
		"                _toast.setGravity(Gravity.BOTTOM, 0, 150);\r\n" +
		"                break;\r\n" +
		"        }\r\n" +
		"        _toast.show();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void CustomToastWithIcon(Context _context, String _message, int _textColor, int _textSize, int _bgColor, int _radius, int _gravity, int _icon) {\r\n" +
		"        Toast _toast = Toast.makeText(_context, _message, Toast.LENGTH_SHORT);\r\n" +
		"        View _view = _toast.getView();\r\n" +
		"        TextView _textView = (TextView) _view.findViewById(android.R.id.message);\r\n" +
		"        _textView.setTextSize(_textSize);\r\n" +
		"        _textView.setTextColor(_textColor);\r\n" +
		"        _textView.setCompoundDrawablesWithIntrinsicBounds(_icon, 0, 0, 0);\r\n" +
		"        _textView.setGravity(Gravity.CENTER);\r\n" +
		"        _textView.setCompoundDrawablePadding(10);\r\n" +
		"\r\n" +
		"        GradientDrawable _gradientDrawable = new GradientDrawable();\r\n" +
		"        _gradientDrawable.setColor(_bgColor);\r\n" +
		"        _gradientDrawable.setCornerRadius(_radius);\r\n" +
		"        _view.setBackgroundDrawable(_gradientDrawable);\r\n" +
		"        _view.setPadding(10, 10, 10, 10);\r\n" +
		"        _view.setElevation(10);\r\n" +
		"\r\n" +
		"        switch (_gravity) {\r\n" +
		"            case 1:\r\n" +
		"                _toast.setGravity(Gravity.TOP, 0, 150);\r\n" +
		"                break;\r\n" +
		"\r\n" +
		"            case 2:\r\n" +
		"                _toast.setGravity(Gravity.CENTER, 0, 0);\r\n" +
		"                break;\r\n" +
		"\r\n" +
		"            case 3:\r\n" +
		"                _toast.setGravity(Gravity.BOTTOM, 0, 150);\r\n" +
		"                break;\r\n" +
		"        }\r\n" +
		"        _toast.show();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void sortListMap(final ArrayList<HashMap<String, Object>> listMap, final String key, final boolean isNumber, final boolean ascending) {\r\n" +
		"        Collections.sort(listMap, new Comparator<HashMap<String, Object>>() {\r\n" +
		"            public int compare(HashMap<String, Object> _compareMap1, HashMap<String, Object> _compareMap2) {\r\n" +
		"                if (isNumber) {\r\n" +
		"                    int _count1 = Integer.valueOf(_compareMap1.get(key).toString());\r\n" +
		"                    int _count2 = Integer.valueOf(_compareMap2.get(key).toString());\r\n" +
		"                    if (ascending) {\r\n" +
		"                        return _count1 < _count2 ? -1 : _count1 < _count2 ? 1 : 0;\r\n" +
		"                    } else {\r\n" +
		"                        return _count1 > _count2 ? -1 : _count1 > _count2 ? 1 : 0;\r\n" +
		"                    }\r\n" +
		"                } else {\r\n" +
		"                    if (ascending) {\r\n" +
		"                        return (_compareMap1.get(key).toString()).compareTo(_compareMap2.get(key).toString());\r\n" +
		"                    } else {\r\n" +
		"                        return (_compareMap2.get(key).toString()).compareTo(_compareMap1.get(key).toString());\r\n" +
		"                    }\r\n" +
		"                }\r\n" +
		"            }\r\n" +
		"        });\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void CropImage(Activity _activity, String _path, int _requestCode) {\r\n" +
		"        try {\r\n" +
		"            Intent _intent = new Intent(\"com.android.camera.action.CROP\");\r\n" +
		"            File _file = new File(_path);\r\n" +
		"            Uri _contentUri = Uri.fromFile(_file);\r\n" +
		"            _intent.setDataAndType(_contentUri, \"image/*\");\r\n" +
		"            _intent.putExtra(\"crop\", \"true\");\r\n" +
		"            _intent.putExtra(\"aspectX\", 1);\r\n" +
		"            _intent.putExtra(\"aspectY\", 1);\r\n" +
		"            _intent.putExtra(\"outputX\", 280);\r\n" +
		"            _intent.putExtra(\"outputY\", 280);\r\n" +
		"            _intent.putExtra(\"return-data\", false);\r\n" +
		"            _activity.startActivityForResult(_intent, _requestCode);\r\n" +
		"        } catch (ActivityNotFoundException _e) {\r\n" +
		"            Toast.makeText(_activity, \"Your device doesn't support the crop action!\", Toast.LENGTH_SHORT).show();\r\n" +
		"        }\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static boolean isConnected(Context _context) {\r\n" +
		"        ConnectivityManager _connectivityManager = (ConnectivityManager) _context.getSystemService(Context.CONNECTIVITY_SERVICE);\r\n" +
		"        NetworkInfo _activeNetworkInfo = _connectivityManager.getActiveNetworkInfo();\r\n" +
		"        return _activeNetworkInfo != null && _activeNetworkInfo.isConnected();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static String copyFromInputStream(InputStream _inputStream) {\r\n" +
		"        ByteArrayOutputStream _outputStream = new ByteArrayOutputStream();\r\n" +
		"        byte[] _buf = new byte[1024];\r\n" +
		"        int _i;\r\n" +
		"        try {\r\n" +
		"            while ((_i = _inputStream.read(_buf)) != -1){\r\n" +
		"                _outputStream.write(_buf, 0, _i);\r\n" +
		"            }\r\n" +
		"            _outputStream.close();\r\n" +
		"            _inputStream.close();\r\n" +
		"        } catch (IOException _e) {\r\n" +
		"        }\r\n" +
		"        \r\n" +
		"        return _outputStream.toString();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void hideKeyboard(Context _context) {\r\n" +
		"        InputMethodManager _inputMethodManager = (InputMethodManager) _context.getSystemService(Context.INPUT_METHOD_SERVICE);\r\n" +
		"        _inputMethodManager.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);\r\n" +
		"    }\r\n" +
		"    \r\n" +
		"    public static void showKeyboard(Context _context) {\r\n" +
		"        InputMethodManager _inputMethodManager = (InputMethodManager) _context.getSystemService(Context.INPUT_METHOD_SERVICE);\r\n" +
		"        _inputMethodManager.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0);\r\n" +
		"    }\r\n" +
		"    \r\n" +
		"    public static void showMessage(Context _context, String _s) {\r\n" +
		"        Toast.makeText(_context, _s, Toast.LENGTH_SHORT).show();\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static int getLocationX(View _view) {\r\n" +
		"        int _location[] = new int[2];\r\n" +
		"        _view.getLocationInWindow(_location);\r\n" +
		"        return _location[0];\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static int getLocationY(View _view) {\r\n" +
		"        int _location[] = new int[2];\r\n" +
		"        _view.getLocationInWindow(_location);\r\n" +
		"        return _location[1];\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static int getRandom(int _min, int _max) {\r\n" +
		"        Random random = new Random();\r\n" +
		"        return random.nextInt(_max - _min + 1) + _min;\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static ArrayList<Double> getCheckedItemPositionsToArray(ListView _list) {\r\n" +
		"        ArrayList<Double> _result = new ArrayList<Double>();\r\n" +
		"        SparseBooleanArray _arr = _list.getCheckedItemPositions();\r\n" +
		"        for (int _iIdx = 0; _iIdx < _arr.size(); _iIdx++) {\r\n" +
		"            if (_arr.valueAt(_iIdx))\r\n" +
		"                _result.add((double) _arr.keyAt(_iIdx));\r\n" +
		"        }\r\n" +
		"        return _result;\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static float getDip(Context _context, int _input) {\r\n" +
		"        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, _input, _context.getResources().getDisplayMetrics());\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static int getDisplayWidthPixels(Context _context) {\r\n" +
		"        return _context.getResources().getDisplayMetrics().widthPixels;\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static int getDisplayHeightPixels(Context _context) {\r\n" +
		"        return _context.getResources().getDisplayMetrics().heightPixels;\r\n" +
		"    }\r\n" +
		"\r\n" +
		"    public static void getAllKeysFromMap(Map<String, Object> _map, ArrayList<String> _output) {\r\n" +
		"        if (_output == null) return;\r\n" +
		"        _output.clear();\r\n" +
		"        if (_map == null || _map.size() < 1) return;\r\n" +
		"        for (Map.Entry<String, Object> _entry : _map.entrySet()) {\r\n" +
		"            _output.add(_entry.getKey());\r\n" +
		"        }\r\n" +
		"    }\r\n" +
		"}\r\n";
	}
	
	public static String m() {
		return "package com.nexusteam.blacklogics;\r\n" +
		"\r\n" +
		"import android.content.Context;\r\n" +
		"import android.view.View;\r\n" +
		"import android.view.ViewGroup;\r\n" +
		"import android.widget.TextView;\r\n" +
		"\r\n" +
		"import org.json.JSONArray;\r\n" +
		"import org.json.JSONObject;\r\n" +
		"\r\n" +
		"import java.io.File;\r\n" +
		"import java.io.FileInputStream;\r\n" +
		"import java.io.FileOutputStream;\r\n" +
		"import java.security.MessageDigest;\r\n" +
		"import java.text.SimpleDateFormat;\r\n" +
		"import java.util.ArrayList;\r\n" +
		"import java.util.Arrays;\r\n" +
		"import java.util.Calendar;\r\n" +
		"import java.util.Collections;\r\n" +
		"import java.util.Comparator;\r\n" +
		"import java.util.Date;\r\n" +
		"import java.util.HashMap;\r\n" +
		"import java.util.HashSet;\r\n" +
		"import java.util.List;\r\n" +
		"import java.util.Locale;\r\n" +
		"import java.util.Map;\r\n" +
		"import java.util.Random;\r\n" +
		"import java.util.regex.Matcher;\r\n" +
		"import java.util.regex.Pattern;\r\n" +
		"\r\n" +
		"/**\r\n" +
		" * Runtime helpers used by the extra palette blocks.\r\n" +
		" *\r\n" +
		" * <p>Every method takes {@code Object} where the block passes a value (a view, a context, a number,\r\n" +
		" * a string) and casts defensively, so a generated line never fails to compile whatever the user\r\n" +
		" * plugged in. Nothing here throws: a wrong value gives a neutral result.\r\n" +
		" */\r\n" +
		"public final class BlockRuntime {\r\n" +
		"\r\n" +
		"	private BlockRuntime() {\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ context / views\r\n" +
		"\r\n" +
		"	private static Context ctx(Object o) {\r\n" +
		"		if (o instanceof Context) return (Context) o;\r\n" +
		"		if (o instanceof View) return ((View) o).getContext();\r\n" +
		"		return null;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	private static View view(Object o) {\r\n" +
		"		return o instanceof View ? (View) o : null;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	private static String str(Object o) {\r\n" +
		"		return o == null ? \"\" : String.valueOf(o);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	private static double num(Object o) {\r\n" +
		"		try {\r\n" +
		"			return Double.parseDouble(String.valueOf(o).trim());\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return 0.0;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	private static long lng(Object o) {\r\n" +
		"		return (long) num(o);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ strings\r\n" +
		"\r\n" +
		"	public static String lastChar(Object s) {\r\n" +
		"		String v = str(s);\r\n" +
		"		return v.length() == 0 ? \"\" : v.substring(v.length() - 1);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String capitalize(Object s) {\r\n" +
		"		String v = str(s);\r\n" +
		"		return v.length() == 0 ? v : Character.toUpperCase(v.charAt(0)) + v.substring(1);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String snakeCase(Object s) {\r\n" +
		"		return str(s).trim().toLowerCase(Locale.US).replaceAll(\"[^a-z0-9]+\", \"_\");\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String kebabCase(Object s) {\r\n" +
		"		return str(s).trim().toLowerCase(Locale.US).replaceAll(\"[^a-z0-9]+\", \"-\");\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String camelCase(Object s) {\r\n" +
		"		String[] parts = str(s).trim().split(\"[^A-Za-z0-9]+\");\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (int i = 0; i < parts.length; i++) {\r\n" +
		"			if (parts[i].length() == 0) continue;\r\n" +
		"			String p = parts[i].toLowerCase(Locale.US);\r\n" +
		"			out.append(i == 0 ? p : Character.toUpperCase(p.charAt(0)) + p.substring(1));\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String titleCase(Object s) {\r\n" +
		"		String[] parts = str(s).toLowerCase(Locale.US).split(\" \");\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (int i = 0; i < parts.length; i++) {\r\n" +
		"			if (i > 0) out.append(' ');\r\n" +
		"			out.append(parts[i].length() == 0 ? parts[i] : capitalize(parts[i]));\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int countWords(Object s) {\r\n" +
		"		String v = str(s).trim();\r\n" +
		"		return v.length() == 0 ? 0 : v.split(\"\\\\s+\").length;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int countChar(Object s, Object c) {\r\n" +
		"		String v = str(s), ch = str(c);\r\n" +
		"		if (ch.length() == 0) return 0;\r\n" +
		"		int n = 0, i = 0;\r\n" +
		"		while ((i = v.indexOf(ch, i)) >= 0) {\r\n" +
		"			n++;\r\n" +
		"			i += ch.length();\r\n" +
		"		}\r\n" +
		"		return n;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String lastLine(Object s) {\r\n" +
		"		String[] lines = str(s).split(\"\\\\n\");\r\n" +
		"		return lines.length == 0 ? \"\" : lines[lines.length - 1];\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String truncate(Object s, int max) {\r\n" +
		"		String v = str(s);\r\n" +
		"		return v.length() <= max ? v : v.substring(0, Math.max(0, max));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String ellipsis(Object s, int max) {\r\n" +
		"		String v = str(s);\r\n" +
		"		return v.length() <= max ? v : v.substring(0, Math.max(0, max)) + \"…\";\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String maskEmail(Object s) {\r\n" +
		"		String v = str(s);\r\n" +
		"		int at = v.indexOf('@');\r\n" +
		"		if (at <= 1) return v;\r\n" +
		"		return v.charAt(0) + \"***\" + v.substring(at);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String maskPhone(Object s) {\r\n" +
		"		String v = str(s);\r\n" +
		"		if (v.length() < 4) return v;\r\n" +
		"		return v.substring(0, 2) + \"****\" + v.substring(v.length() - 2);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String initials(Object s) {\r\n" +
		"		String[] parts = str(s).trim().split(\"\\\\s+\");\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (int i = 0; i < parts.length; i++) {\r\n" +
		"			if (parts[i].length() > 0) out.append(Character.toUpperCase(parts[i].charAt(0)));\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String wrap(Object s, int width) {\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		int count = 0;\r\n" +
		"		for (String word : str(s).split(\" \")) {\r\n" +
		"			if (count > 0 && count + word.length() > width) {\r\n" +
		"				out.append('\\n');\r\n" +
		"				count = 0;\r\n" +
		"			}\r\n" +
		"			if (count > 0) {\r\n" +
		"				out.append(' ');\r\n" +
		"				count++;\r\n" +
		"			}\r\n" +
		"			out.append(word);\r\n" +
		"			count += word.length();\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String regexExtract(Object pattern, Object text) {\r\n" +
		"		try {\r\n" +
		"			Matcher m = Pattern.compile(str(pattern)).matcher(str(text));\r\n" +
		"			return m.find() ? m.group() : \"\";\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String regexAll(Object pattern, Object text) {\r\n" +
		"		try {\r\n" +
		"			Matcher m = Pattern.compile(str(pattern)).matcher(str(text));\r\n" +
		"			StringBuilder out = new StringBuilder();\r\n" +
		"			while (m.find()) {\r\n" +
		"				if (out.length() > 0) out.append(\", \");\r\n" +
		"				out.append(m.group());\r\n" +
		"			}\r\n" +
		"			return out.toString();\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int naturalCompare(Object a, Object b) {\r\n" +
		"		return str(a).compareToIgnoreCase(str(b));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double similarity(Object a, Object b) {\r\n" +
		"		String x = str(a), y = str(b);\r\n" +
		"		if (x.length() == 0 && y.length() == 0) return 100.0;\r\n" +
		"		int d = levenshtein(x, y);\r\n" +
		"		int max = Math.max(x.length(), y.length());\r\n" +
		"		return max == 0 ? 100.0 : (1.0 - ((double) d / max)) * 100.0;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int levenshtein(Object a, Object b) {\r\n" +
		"		return levenshtein(str(a), str(b));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	private static int levenshtein(String a, String b) {\r\n" +
		"		int[] prev = new int[b.length() + 1];\r\n" +
		"		int[] cur = new int[b.length() + 1];\r\n" +
		"		for (int j = 0; j <= b.length(); j++) prev[j] = j;\r\n" +
		"		for (int i = 1; i <= a.length(); i++) {\r\n" +
		"			cur[0] = i;\r\n" +
		"			for (int j = 1; j <= b.length(); j++) {\r\n" +
		"				int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;\r\n" +
		"				cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);\r\n" +
		"			}\r\n" +
		"			int[] t = prev;\r\n" +
		"			prev = cur;\r\n" +
		"			cur = t;\r\n" +
		"		}\r\n" +
		"		return prev[b.length()];\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String commonPrefix(Object a, Object b) {\r\n" +
		"		String x = str(a), y = str(b);\r\n" +
		"		int i = 0;\r\n" +
		"		while (i < x.length() && i < y.length() && x.charAt(i) == y.charAt(i)) i++;\r\n" +
		"		return x.substring(0, i);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean containsAny(Object s, String[] words) {\r\n" +
		"		String v = str(s);\r\n" +
		"		if (words == null) return false;\r\n" +
		"		for (int i = 0; i < words.length; i++) if (v.contains(words[i])) return true;\r\n" +
		"		return false;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean startsAny(Object s, String[] words) {\r\n" +
		"		String v = str(s);\r\n" +
		"		if (words == null) return false;\r\n" +
		"		for (int i = 0; i < words.length; i++) if (v.startsWith(words[i])) return true;\r\n" +
		"		return false;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String reverseWords(Object s) {\r\n" +
		"		String[] parts = str(s).trim().split(\"\\\\s+\");\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (int i = parts.length - 1; i >= 0; i--) {\r\n" +
		"			if (out.length() > 0) out.append(' ');\r\n" +
		"			out.append(parts[i]);\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String shuffleChars(Object s) {\r\n" +
		"		List<Character> chars = new ArrayList<Character>();\r\n" +
		"		String v = str(s);\r\n" +
		"		for (int i = 0; i < v.length(); i++) chars.add(v.charAt(i));\r\n" +
		"		Collections.shuffle(chars, new Random());\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (int i = 0; i < chars.size(); i++) out.append(chars.get(i));\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String soundex(Object s) {\r\n" +
		"		String v = str(s).toUpperCase(Locale.US);\r\n" +
		"		if (v.length() == 0) return \"\";\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		out.append(v.charAt(0));\r\n" +
		"		char last = '0';\r\n" +
		"		for (int i = 1; i < v.length() && out.length() < 4; i++) {\r\n" +
		"			char c = v.charAt(i);\r\n" +
		"			char code = \"BFPV\".indexOf(c) >= 0 ? '1'\r\n" +
		"					: \"CGJKQSXZ\".indexOf(c) >= 0 ? '2'\r\n" +
		"					: \"DT\".indexOf(c) >= 0 ? '3'\r\n" +
		"					: \"L\".indexOf(c) >= 0 ? '4'\r\n" +
		"					: \"MN\".indexOf(c) >= 0 ? '5'\r\n" +
		"					: \"R\".indexOf(c) >= 0 ? '6' : '0';\r\n" +
		"			if (code != '0' && code != last) out.append(code);\r\n" +
		"			last = code;\r\n" +
		"		}\r\n" +
		"		while (out.length() < 4) out.append('0');\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String rot13(Object s) {\r\n" +
		"		String v = str(s);\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (int i = 0; i < v.length(); i++) {\r\n" +
		"			char c = v.charAt(i);\r\n" +
		"			if (c >= 'a' && c <= 'z') out.append((char) ('a' + (c - 'a' + 13) % 26));\r\n" +
		"			else if (c >= 'A' && c <= 'Z') out.append((char) ('A' + (c - 'A' + 13) % 26));\r\n" +
		"			else out.append(c);\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String textToBinary(Object s) {\r\n" +
		"		String v = str(s);\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (int i = 0; i < v.length(); i++) {\r\n" +
		"			String bin = Integer.toBinaryString(v.charAt(i));\r\n" +
		"			while (bin.length() < 8) bin = \"0\" + bin;\r\n" +
		"			out.append(bin).append(' ');\r\n" +
		"		}\r\n" +
		"		return out.toString().trim();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String binaryToText(Object s) {\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (String part : str(s).trim().split(\"\\\\s+\")) {\r\n" +
		"			if (part.length() == 0) continue;\r\n" +
		"			try {\r\n" +
		"				out.append((char) Integer.parseInt(part, 2));\r\n" +
		"			} catch (Exception ignore) {\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isPalindrome(Object s) {\r\n" +
		"		String v = str(s).replaceAll(\"\\\\s+\", \"\").toLowerCase(Locale.US);\r\n" +
		"		return v.equals(new StringBuilder(v).reverse().toString());\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isAnagram(Object a, Object b) {\r\n" +
		"		char[] x = str(a).replaceAll(\"\\\\s+\", \"\").toLowerCase(Locale.US).toCharArray();\r\n" +
		"		char[] y = str(b).replaceAll(\"\\\\s+\", \"\").toLowerCase(Locale.US).toCharArray();\r\n" +
		"		Arrays.sort(x);\r\n" +
		"		Arrays.sort(y);\r\n" +
		"		return Arrays.equals(x, y);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String toRoman(int n) {\r\n" +
		"		int[] values = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};\r\n" +
		"		String[] symbols = {\"M\", \"CM\", \"D\", \"CD\", \"C\", \"XC\", \"L\", \"XL\", \"X\", \"IX\", \"V\", \"IV\", \"I\"};\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (int i = 0; i < values.length; i++) {\r\n" +
		"			while (n >= values[i]) {\r\n" +
		"				out.append(symbols[i]);\r\n" +
		"				n -= values[i];\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int fromRoman(Object s) {\r\n" +
		"		String v = str(s).toUpperCase(Locale.US);\r\n" +
		"		int total = 0, prev = 0;\r\n" +
		"		for (int i = v.length() - 1; i >= 0; i--) {\r\n" +
		"			int value = v.charAt(i) == 'I' ? 1 : v.charAt(i) == 'V' ? 5 : v.charAt(i) == 'X' ? 10\r\n" +
		"					: v.charAt(i) == 'L' ? 50 : v.charAt(i) == 'C' ? 100\r\n" +
		"					: v.charAt(i) == 'D' ? 500 : v.charAt(i) == 'M' ? 1000 : 0;\r\n" +
		"			total += value < prev ? -value : value;\r\n" +
		"			prev = value;\r\n" +
		"		}\r\n" +
		"		return total;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ numbers\r\n" +
		"\r\n" +
		"	public static int compareNum(Object a, Object b) {\r\n" +
		"		double x = num(a), y = num(b);\r\n" +
		"		return x > y ? 1 : x < y ? -1 : 0;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean between(Object v, Object lo, Object hi) {\r\n" +
		"		double x = num(v);\r\n" +
		"		return x >= num(lo) && x <= num(hi);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isBetween(Object v, Object lo, Object hi) {\r\n" +
		"		double x = num(v);\r\n" +
		"		return x > num(lo) && x < num(hi);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String signSymbol(Object v) {\r\n" +
		"		double x = num(v);\r\n" +
		"		return x > 0 ? \"+\" : x < 0 ? \"-\" : \"0\";\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long sumToN(Object n) {\r\n" +
		"		long v = lng(n);\r\n" +
		"		return v * (v + 1) / 2;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long sumRange(Object from, Object to) {\r\n" +
		"		long a = lng(from), b = lng(to);\r\n" +
		"		long total = 0;\r\n" +
		"		for (long i = a; i <= b; i++) total += i;\r\n" +
		"		return total;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long sumEven(Object to) {\r\n" +
		"		long n = lng(to) / 2;\r\n" +
		"		return n * (n + 1);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long sumOdd(Object to) {\r\n" +
		"		long n = (lng(to) + 1) / 2;\r\n" +
		"		return n * n;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long factorial(int n) {\r\n" +
		"		long r = 1;\r\n" +
		"		for (int i = 2; i <= n && i <= 20; i++) r *= i;\r\n" +
		"		return r;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long sumDigits(int n) {\r\n" +
		"		long r = 0;\r\n" +
		"		while (n != 0) {\r\n" +
		"			r += Math.abs(n % 10);\r\n" +
		"			n /= 10;\r\n" +
		"		}\r\n" +
		"		return r;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int digitAt(Object number, int index) {\r\n" +
		"		String v = String.valueOf(Math.abs(lng(number)));\r\n" +
		"		if (index < 0 || index >= v.length()) return 0;\r\n" +
		"		return v.charAt(index) - '0';\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int gcd(int a, int b) {\r\n" +
		"		a = Math.abs(a);\r\n" +
		"		b = Math.abs(b);\r\n" +
		"		while (b != 0) {\r\n" +
		"			int t = b;\r\n" +
		"			b = a % b;\r\n" +
		"			a = t;\r\n" +
		"		}\r\n" +
		"		return a;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int lcm(int a, int b) {\r\n" +
		"		return a == 0 || b == 0 ? 0 : Math.abs(a * b) / gcd(a, b);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isPrime(int n) {\r\n" +
		"		if (n < 2) return false;\r\n" +
		"		for (int i = 2; (long) i * i <= n; i++) if (n % i == 0) return false;\r\n" +
		"		return true;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int nextPrime(int n) {\r\n" +
		"		int v = n + 1;\r\n" +
		"		while (!isPrime(v)) v++;\r\n" +
		"		return v;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long fibonacci(int n) {\r\n" +
		"		long a = 0, b = 1;\r\n" +
		"		for (int i = 0; i < n; i++) {\r\n" +
		"			long t = a + b;\r\n" +
		"			a = b;\r\n" +
		"			b = t;\r\n" +
		"		}\r\n" +
		"		return a;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isPerfectSquare(int n) {\r\n" +
		"		int r = (int) Math.sqrt(n);\r\n" +
		"		return r * r == n;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int countDivisors(int n) {\r\n" +
		"		int c = 0;\r\n" +
		"		for (int i = 1; (long) i * i <= n; i++) {\r\n" +
		"			if (n % i == 0) c += (i * i == n) ? 1 : 2;\r\n" +
		"		}\r\n" +
		"		return c;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long sumDivisors(int n) {\r\n" +
		"		long s = 0;\r\n" +
		"		for (int i = 1; i <= n; i++) if (n % i == 0) s += i;\r\n" +
		"		return s;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long ceilDiv(long a, long b) {\r\n" +
		"		return b == 0 ? 0 : (a + b - 1) / b;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double median(double[] v) {\r\n" +
		"		if (v == null || v.length == 0) return 0;\r\n" +
		"		double[] c = v.clone();\r\n" +
		"		Arrays.sort(c);\r\n" +
		"		int m = c.length / 2;\r\n" +
		"		return c.length % 2 == 0 ? (c[m - 1] + c[m]) / 2.0 : c[m];\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double stdDev(double[] v) {\r\n" +
		"		return Math.sqrt(variance(v));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double variance(double[] v) {\r\n" +
		"		if (v == null || v.length == 0) return 0;\r\n" +
		"		double mean = 0;\r\n" +
		"		for (int i = 0; i < v.length; i++) mean += v[i];\r\n" +
		"		mean /= v.length;\r\n" +
		"		double sum = 0;\r\n" +
		"		for (int i = 0; i < v.length; i++) sum += (v[i] - mean) * (v[i] - mean);\r\n" +
		"		return sum / v.length;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int randomBetween(int from, int to) {\r\n" +
		"		if (to <= from) return from;\r\n" +
		"		return from + new Random().nextInt(to - from + 1);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String pickRandom(String[] items) {\r\n" +
		"		if (items == null || items.length == 0) return \"\";\r\n" +
		"		return items[new Random().nextInt(items.length)];\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String compass(double degrees) {\r\n" +
		"		String[] dirs = {\"N\", \"NE\", \"E\", \"SE\", \"S\", \"SW\", \"W\", \"NW\"};\r\n" +
		"		int idx = (int) Math.round(((degrees % 360) + 360) % 360 / 45.0) % 8;\r\n" +
		"		return dirs[idx];\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double mapRange(double v, double inMin, double inMax, double outMin, double outMax) {\r\n" +
		"		if (inMax == inMin) return outMin;\r\n" +
		"		return outMin + (v - inMin) * (outMax - outMin) / (inMax - inMin);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String formatBytes(long bytes) {\r\n" +
		"		if (bytes < 1024) return bytes + \" B\";\r\n" +
		"		if (bytes < 1024 * 1024) return String.format(Locale.US, \"%.1f KB\", bytes / 1024.0);\r\n" +
		"		if (bytes < 1024L * 1024 * 1024) return String.format(Locale.US, \"%.1f MB\", bytes / 1048576.0);\r\n" +
		"		return String.format(Locale.US, \"%.1f GB\", bytes / 1073741824.0);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String formatDuration(long ms) {\r\n" +
		"		long total = ms / 1000;\r\n" +
		"		return String.format(Locale.US, \"%02d:%02d\", total / 60, total % 60);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String timeAgo(long time) {\r\n" +
		"		long diff = System.currentTimeMillis() - time;\r\n" +
		"		if (diff < 60000) return \"now\";\r\n" +
		"		if (diff < 3600000) return (diff / 60000) + \"m ago\";\r\n" +
		"		if (diff < 86400000L) return (diff / 3600000) + \"h ago\";\r\n" +
		"		return (diff / 86400000L) + \"d ago\";\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String timeAgoShort(long time) {\r\n" +
		"		long diff = System.currentTimeMillis() - time;\r\n" +
		"		if (diff < 60000) return \"0m\";\r\n" +
		"		if (diff < 3600000) return (diff / 60000) + \"m\";\r\n" +
		"		if (diff < 86400000L) return (diff / 3600000) + \"h\";\r\n" +
		"		return (diff / 86400000L) + \"d\";\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String ordinal(int n) {\r\n" +
		"		int mod100 = n % 100;\r\n" +
		"		if (mod100 >= 11 && mod100 <= 13) return n + \"th\";\r\n" +
		"		switch (n % 10) {\r\n" +
		"			case 1: return n + \"st\";\r\n" +
		"			case 2: return n + \"nd\";\r\n" +
		"			case 3: return n + \"rd\";\r\n" +
		"			default: return n + \"th\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double step(double value, double step, double from) {\r\n" +
		"		if (step == 0) return value;\r\n" +
		"		return from + Math.round((value - from) / step) * step;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String numberToWords(int n) {\r\n" +
		"		String[] ones = {\"zero\", \"one\", \"two\", \"three\", \"four\", \"five\", \"six\", \"seven\", \"eight\",\r\n" +
		"				\"nine\", \"ten\", \"eleven\", \"twelve\", \"thirteen\", \"fourteen\", \"fifteen\", \"sixteen\",\r\n" +
		"				\"seventeen\", \"eighteen\", \"nineteen\"};\r\n" +
		"		if (n < 0) return \"minus \" + numberToWords(-n);\r\n" +
		"		if (n < 20) return ones[n];\r\n" +
		"		String[] tens = {\"\", \"\", \"twenty\", \"thirty\", \"forty\", \"fifty\", \"sixty\", \"seventy\",\r\n" +
		"				\"eighty\", \"ninety\"};\r\n" +
		"		if (n < 100) return tens[n / 10] + (n % 10 == 0 ? \"\" : \" \" + ones[n % 10]);\r\n" +
		"		if (n < 1000) return ones[n / 100] + \" hundred\" + (n % 100 == 0 ? \"\" : \" \" + numberToWords(n % 100));\r\n" +
		"		return String.valueOf(n);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"\r\n" +
		"// ------------------------------------------------------------------ lists & maps\r\n" +
		"\r\n" +
		"	@SuppressWarnings(\"unchecked\")\r\n" +
		"	private static List<Object> list(Object o) {\r\n" +
		"		if (o instanceof List) return (List<Object>) o;\r\n" +
		"		return new ArrayList<Object>();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double listSum(Object l) {\r\n" +
		"		double s = 0;\r\n" +
		"		for (Object o : list(l)) s += num(o);\r\n" +
		"		return s;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double listAvg(Object l) {\r\n" +
		"		List<Object> items = list(l);\r\n" +
		"		return items.isEmpty() ? 0 : listSum(l) / items.size();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String listLast(Object l) {\r\n" +
		"		List<Object> items = list(l);\r\n" +
		"		return items.isEmpty() ? \"\" : str(items.get(items.size() - 1));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void addIfMissing(Object listObj, Object value) {\r\n" +
		"		if (!(listObj instanceof List)) return;\r\n" +
		"		List<Object> items = list(listObj);\r\n" +
		"		if (!items.contains(value)) items.add(value);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean anyMatch(Object l, Object text) {\r\n" +
		"		for (Object o : list(l)) if (str(o).contains(str(text))) return true;\r\n" +
		"		return false;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean allMatch(Object l, Object text) {\r\n" +
		"		List<Object> items = list(l);\r\n" +
		"		if (items.isEmpty()) return false;\r\n" +
		"		for (Object o : items) if (!str(o).contains(str(text))) return false;\r\n" +
		"		return true;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int countIf(Object l, Object text) {\r\n" +
		"		int n = 0;\r\n" +
		"		for (Object o : list(l)) if (str(o).contains(str(text))) n++;\r\n" +
		"		return n;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String filter(Object l, Object text) {\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (Object o : list(l)) {\r\n" +
		"			if (!str(o).contains(str(text))) continue;\r\n" +
		"			if (out.length() > 0) out.append(\", \");\r\n" +
		"			out.append(str(o));\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String joinWith(Object l, Object sep) {\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (Object o : list(l)) {\r\n" +
		"			if (out.length() > 0) out.append(str(sep));\r\n" +
		"			out.append(str(o));\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String slice(Object l, int from, int to) {\r\n" +
		"		List<Object> items = list(l);\r\n" +
		"		int a = Math.max(0, from), b = Math.min(items.size(), to);\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (int i = a; i < b; i++) {\r\n" +
		"			if (out.length() > 0) out.append(\", \");\r\n" +
		"			out.append(str(items.get(i)));\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String chunk(Object l, int size) {\r\n" +
		"		if (size <= 0) return \"\";\r\n" +
		"		List<Object> items = list(l);\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (int i = 0; i < items.size(); i += size) {\r\n" +
		"			if (out.length() > 0) out.append(\" | \");\r\n" +
		"			out.append(slice(items, i, i + size));\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String firstN(Object l, int n) {\r\n" +
		"		return slice(l, 0, n);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String lastN(Object l, int n) {\r\n" +
		"		List<Object> items = list(l);\r\n" +
		"		return slice(items, Math.max(0, items.size() - n), items.size());\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String distinctList(Object l) {\r\n" +
		"		List<Object> out = new ArrayList<Object>();\r\n" +
		"		for (Object o : list(l)) if (!out.contains(o)) out.add(o);\r\n" +
		"		return joinWith(out, \", \");\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String groupBy(Object l, int size) {\r\n" +
		"		if (size <= 0) return \"\";\r\n" +
		"		Map<String, Integer> groups = new HashMap<String, Integer>();\r\n" +
		"		for (Object o : list(l)) {\r\n" +
		"			String key = str(o);\r\n" +
		"			key = key.length() <= size ? key : key.substring(0, size);\r\n" +
		"			Integer c = groups.get(key);\r\n" +
		"			groups.put(key, c == null ? 1 : c + 1);\r\n" +
		"		}\r\n" +
		"		return groups.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String mostFrequent(Object l) {\r\n" +
		"		Map<String, Integer> counts = new HashMap<String, Integer>();\r\n" +
		"		String best = \"\";\r\n" +
		"		int max = 0;\r\n" +
		"		for (Object o : list(l)) {\r\n" +
		"			String k = str(o);\r\n" +
		"			Integer c = counts.get(k);\r\n" +
		"			c = c == null ? 1 : c + 1;\r\n" +
		"			counts.put(k, c);\r\n" +
		"			if (c > max) {\r\n" +
		"				max = c;\r\n" +
		"				best = k;\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"		return best;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String leastFrequent(Object l) {\r\n" +
		"		Map<String, Integer> counts = new HashMap<String, Integer>();\r\n" +
		"		String best = \"\";\r\n" +
		"		int min = Integer.MAX_VALUE;\r\n" +
		"		for (Object o : list(l)) {\r\n" +
		"			String k = str(o);\r\n" +
		"			Integer c = counts.get(k);\r\n" +
		"			c = c == null ? 1 : c + 1;\r\n" +
		"			counts.put(k, c);\r\n" +
		"			if (c < min) {\r\n" +
		"				min = c;\r\n" +
		"				best = k;\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"		return best;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String mapKeys(Object m) {\r\n" +
		"		return m instanceof Map ? ((Map<?, ?>) m).keySet().toString() : \"\";\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String mapValues(Object m) {\r\n" +
		"		return m instanceof Map ? ((Map<?, ?>) m).values().toString() : \"\";\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int mapSize(Object m) {\r\n" +
		"		return m instanceof Map ? ((Map<?, ?>) m).size() : 0;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String mapGetOr(Object m, Object key, Object fallback) {\r\n" +
		"		if (m instanceof Map) {\r\n" +
		"			Object v = ((Map<?, ?>) m).get(key);\r\n" +
		"			if (v != null) return str(v);\r\n" +
		"		}\r\n" +
		"		return str(fallback);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String orDefault(Object value, Object fallback) {\r\n" +
		"		if (value == null) return str(fallback);\r\n" +
		"		String v = str(value);\r\n" +
		"		return v.length() == 0 ? str(fallback) : v;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double orDefaultNum(Object value, Object fallback) {\r\n" +
		"		return value == null ? num(fallback) : num(value);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double safeDivide(Object a, Object b) {\r\n" +
		"		double d = num(b);\r\n" +
		"		return d == 0 ? 0 : num(a) / d;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String firstNonNull(Object a, Object b, Object c) {\r\n" +
		"		if (a != null && str(a).length() > 0) return str(a);\r\n" +
		"		if (b != null && str(b).length() > 0) return str(b);\r\n" +
		"		return str(c);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ time\r\n" +
		"\r\n" +
		"	public static long nowStamp() {\r\n" +
		"		return System.currentTimeMillis();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String dateFormatList() {\r\n" +
		"		return \"dd/MM/yyyy, yyyy-MM-dd, HH:mm, dd MMM yyyy\";\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String formatDate(String pattern, long time) {\r\n" +
		"		try {\r\n" +
		"			return new SimpleDateFormat(pattern, Locale.getDefault()).format(new Date(time));\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long parseDate(Object text, Object pattern) {\r\n" +
		"		try {\r\n" +
		"			Date d = new SimpleDateFormat(str(pattern), Locale.getDefault()).parse(str(text));\r\n" +
		"			return d == null ? 0 : d.getTime();\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return 0;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long startOfDay(long time) {\r\n" +
		"		Calendar c = Calendar.getInstance();\r\n" +
		"		c.setTimeInMillis(time);\r\n" +
		"		c.set(Calendar.HOUR_OF_DAY, 0);\r\n" +
		"		c.set(Calendar.MINUTE, 0);\r\n" +
		"		c.set(Calendar.SECOND, 0);\r\n" +
		"		c.set(Calendar.MILLISECOND, 0);\r\n" +
		"		return c.getTimeInMillis();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long endOfDay(long time) {\r\n" +
		"		return startOfDay(time) + 86400000L - 1;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean sameDay(long a, long b) {\r\n" +
		"		return startOfDay(a) == startOfDay(b);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isToday(long time) {\r\n" +
		"		return sameDay(time, System.currentTimeMillis());\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isWeekend(long time) {\r\n" +
		"		Calendar c = Calendar.getInstance();\r\n" +
		"		c.setTimeInMillis(time);\r\n" +
		"		int day = c.get(Calendar.DAY_OF_WEEK);\r\n" +
		"		return day == Calendar.SATURDAY || day == Calendar.SUNDAY;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long nextWeekday(long time) {\r\n" +
		"		long day = startOfDay(time);\r\n" +
		"		do {\r\n" +
		"			day += 86400000L;\r\n" +
		"		} while (isWeekend(day));\r\n" +
		"		return day;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int monthDays(int month, int year) {\r\n" +
		"		Calendar c = Calendar.getInstance();\r\n" +
		"		c.set(year, Math.max(0, Math.min(11, month - 1)), 1);\r\n" +
		"		return c.getActualMaximum(Calendar.DAY_OF_MONTH);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isLeapYear(int year) {\r\n" +
		"		return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int weekOfYear(long time) {\r\n" +
		"		Calendar c = Calendar.getInstance();\r\n" +
		"		c.setTimeInMillis(time);\r\n" +
		"		return c.get(Calendar.WEEK_OF_YEAR);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int quarter(long time) {\r\n" +
		"		Calendar c = Calendar.getInstance();\r\n" +
		"		c.setTimeInMillis(time);\r\n" +
		"		return c.get(Calendar.MONTH) / 3 + 1;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int ageFrom(long birth) {\r\n" +
		"		if (birth <= 0) return 0;\r\n" +
		"		Calendar b = Calendar.getInstance();\r\n" +
		"		b.setTimeInMillis(birth);\r\n" +
		"		Calendar now = Calendar.getInstance();\r\n" +
		"		int age = now.get(Calendar.YEAR) - b.get(Calendar.YEAR);\r\n" +
		"		if (now.get(Calendar.DAY_OF_YEAR) < b.get(Calendar.DAY_OF_YEAR)) age--;\r\n" +
		"		return Math.max(0, age);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ files\r\n" +
		"\r\n" +
		"	public static String readText(Object path) {\r\n" +
		"		try {\r\n" +
		"			File f = new File(str(path));\r\n" +
		"			FileInputStream in = new FileInputStream(f);\r\n" +
		"			byte[] data = new byte[(int) f.length()];\r\n" +
		"			in.read(data);\r\n" +
		"			in.close();\r\n" +
		"			return new String(data, \"UTF-8\");\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void writeText(Object path, Object text) {\r\n" +
		"		try {\r\n" +
		"			File f = new File(str(path));\r\n" +
		"			File parent = f.getParentFile();\r\n" +
		"			if (parent != null && !parent.exists()) parent.mkdirs();\r\n" +
		"			FileOutputStream out = new FileOutputStream(f);\r\n" +
		"			out.write(str(text).getBytes(\"UTF-8\"));\r\n" +
		"			out.close();\r\n" +
		"		} catch (Exception ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void appendText(Object path, Object text) {\r\n" +
		"		writeText(path, readText(path) + str(text));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String readLines(Object path) {\r\n" +
		"		return readText(path);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void writeLines(Object path, Object lines) {\r\n" +
		"		writeText(path, lines);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String searchInFile(Object path, Object text) {\r\n" +
		"		StringBuilder out = new StringBuilder();\r\n" +
		"		for (String line : readText(path).split(\"\\\\n\")) {\r\n" +
		"			if (line.contains(str(text))) {\r\n" +
		"				if (out.length() > 0) out.append('\\n');\r\n" +
		"				out.append(line);\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"		return out.toString();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void replaceInFile(Object path, Object from, Object to) {\r\n" +
		"		writeText(path, readText(path).replace(str(from), str(to)));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int countFiles(Object folder) {\r\n" +
		"		try {\r\n" +
		"			String[] files = new File(str(folder)).list();\r\n" +
		"			return files == null ? 0 : files.length;\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return 0;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String newestFile(Object folder) {\r\n" +
		"		try {\r\n" +
		"			File[] files = new File(str(folder)).listFiles();\r\n" +
		"			if (files == null || files.length == 0) return \"\";\r\n" +
		"			File best = files[0];\r\n" +
		"			for (File f : files) if (f.lastModified() > best.lastModified()) best = f;\r\n" +
		"			return best.getAbsolutePath();\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isTextFile(Object path) {\r\n" +
		"		String p = str(path).toLowerCase(Locale.US);\r\n" +
		"		return p.endsWith(\".txt\") || p.endsWith(\".json\") || p.endsWith(\".xml\")\r\n" +
		"				|| p.endsWith(\".csv\") || p.endsWith(\".java\") || p.endsWith(\".html\");\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String fileExtension(Object path) {\r\n" +
		"		String name = new File(str(path)).getName();\r\n" +
		"		int dot = name.lastIndexOf('.');\r\n" +
		"		return dot < 0 ? \"\" : name.substring(dot + 1);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void copyFile(Object from, Object to) {\r\n" +
		"		writeText(to, readText(from));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void zipFolder(Object folder, Object zipPath) {\r\n" +
		"		// kept simple: unsupported in this build\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void unzip(Object zipPath, Object folder) {\r\n" +
		"		// kept simple: unsupported in this build\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String readAsset(Object context, Object name) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return \"\";\r\n" +
		"		try {\r\n" +
		"			java.io.InputStream in = c.getAssets().open(str(name));\r\n" +
		"			byte[] data = new byte[in.available()];\r\n" +
		"			in.read(data);\r\n" +
		"			in.close();\r\n" +
		"			return new String(data, \"UTF-8\");\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ device\r\n" +
		"\r\n" +
		"	public static boolean isOnline(Object context) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return false;\r\n" +
		"		try {\r\n" +
		"			android.net.ConnectivityManager cm = (android.net.ConnectivityManager)\r\n" +
		"					c.getSystemService(Context.CONNECTIVITY_SERVICE);\r\n" +
		"			android.net.NetworkInfo info = cm.getActiveNetworkInfo();\r\n" +
		"			return info != null && info.isConnected();\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return false;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isWifi(Object context) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return false;\r\n" +
		"		try {\r\n" +
		"			android.net.ConnectivityManager cm = (android.net.ConnectivityManager)\r\n" +
		"					c.getSystemService(Context.CONNECTIVITY_SERVICE);\r\n" +
		"			android.net.NetworkInfo info = cm.getActiveNetworkInfo();\r\n" +
		"			return info != null && info.getType() == android.net.ConnectivityManager.TYPE_WIFI;\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return false;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int batteryLevel(Object context) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return 0;\r\n" +
		"		try {\r\n" +
		"			android.content.IntentFilter filter =\r\n" +
		"					new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED);\r\n" +
		"			android.content.Intent battery = c.registerReceiver(null, filter);\r\n" +
		"			int level = battery == null ? 0 : battery.getIntExtra(\"level\", 0);\r\n" +
		"			int scale = battery == null ? 100 : battery.getIntExtra(\"scale\", 100);\r\n" +
		"			return scale == 0 ? 0 : (int) (level * 100L / scale);\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return 0;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean hasPermission(Object context, Object permission) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return false;\r\n" +
		"		try {\r\n" +
		"			return c.checkSelfPermission(str(permission))\r\n" +
		"					== android.content.pm.PackageManager.PERMISSION_GRANTED;\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return false;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void askPermission(Object context, Object permission, int code) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c instanceof android.app.Activity) {\r\n" +
		"			try {\r\n" +
		"				((android.app.Activity) c).requestPermissions(\r\n" +
		"						new String[] {str(permission)}, code);\r\n" +
		"			} catch (Exception ignore) {\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String randomColor() {\r\n" +
		"		Random r = new Random();\r\n" +
		"		return String.format(Locale.US, \"#%06X\", r.nextInt(0xFFFFFF));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ ui\r\n" +
		"\r\n" +
		"	public static void toggleView(Object v) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view != null) {\r\n" +
		"			view.setVisibility(view.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void removeFromParent(Object v) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view != null && view.getParent() instanceof ViewGroup) {\r\n" +
		"			((ViewGroup) view.getParent()).removeView(view);\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void padAll(Object v, int px) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view != null) view.setPadding(px, px, px, px);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void marginZero(Object v) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view != null && view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {\r\n" +
		"			((ViewGroup.MarginLayoutParams) view.getLayoutParams()).setMargins(0, 0, 0, 0);\r\n" +
		"			view.requestLayout();\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void marquee(Object v) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view instanceof TextView) {\r\n" +
		"			TextView t = (TextView) view;\r\n" +
		"			t.setSingleLine(true);\r\n" +
		"			t.setEllipsize(android.text.TextUtils.TruncateAt.MARQUEE);\r\n" +
		"			t.setMarqueeRepeatLimit(-1);\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void sizeOf(Object v, int size) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view != null && view.getLayoutParams() != null) {\r\n" +
		"			view.getLayoutParams().width = size;\r\n" +
		"			view.getLayoutParams().height = size;\r\n" +
		"			view.requestLayout();\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void border(Object v, int color) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view == null) return;\r\n" +
		"		android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();\r\n" +
		"		bg.setColor(0x00000000);\r\n" +
		"		bg.setStroke(2, color);\r\n" +
		"		bg.setCornerRadius(12f);\r\n" +
		"		view.setBackground(bg);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void roundedBg(Object v, int color) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view == null) return;\r\n" +
		"		android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();\r\n" +
		"		bg.setColor(color);\r\n" +
		"		bg.setCornerRadius(16f);\r\n" +
		"		view.setBackground(bg);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void gradientBg2(Object v, int color) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view == null) return;\r\n" +
		"		android.graphics.drawable.GradientDrawable bg =\r\n" +
		"				new android.graphics.drawable.GradientDrawable(\r\n" +
		"						android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,\r\n" +
		"						new int[] {color, 0xFF000000 | (color & 0x00FFFFFF) & 0x00FFFFFF});\r\n" +
		"		view.setBackground(bg);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void setTextColorRes(Object v, Object colorRes) {\r\n" +
		"		View view = view(v);\r\n" +
		"		Context c = ctx(v);\r\n" +
		"		if (view == null || c == null) return;\r\n" +
		"		int color = colorOf(c, (int) num(colorRes));\r\n" +
		"		try {\r\n" +
		"			if (view instanceof TextView) {\r\n" +
		"				((TextView) view).setTextColor(color);\r\n" +
		"			}\r\n" +
		"		} catch (Exception ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	/**\r\n" +
		"	 * A colour resource id -> ARGB. androidx.core is NOT referenced directly: the helper class is\r\n" +
		"	 * generated into every project, so one direct androidx / Glide / Play Services reference made\r\n" +
		"	 * the whole project fail to compile when that dependency was missing.\r\n" +
		"	 */\r\n" +
		"	private static int colorOf(Context c, int resId) {\r\n" +
		"		if (c == null) return resId;\r\n" +
		"		try {\r\n" +
		"			Class<?> compat = Class.forName(\"androidx.core.content.ContextCompat\");\r\n" +
		"			java.lang.reflect.Method m = compat.getMethod(\"getColor\", Context.class, int.class);\r\n" +
		"			Object v = m.invoke(null, c, Integer.valueOf(resId));\r\n" +
		"			if (v instanceof Integer) return ((Integer) v).intValue();\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"		try {\r\n" +
		"			return c.getResources().getColor(resId);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return resId;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void loadImage(Object imageView, Object url) {\r\n" +
		"		View view = view(imageView);\r\n" +
		"		if (!(view instanceof android.widget.ImageView)) return;\r\n" +
		"		// Glide is optional: only the request is built reflectively, so a project without Glide\r\n" +
		"		// still compiles (the call simply does nothing at runtime).\r\n" +
		"		try {\r\n" +
		"			Class<?> glide = Class.forName(\"com.bumptech.glide.Glide\");\r\n" +
		"			Object requestManager = glide.getMethod(\"with\", Context.class).invoke(null, ctx(view));\r\n" +
		"			Object request = call(requestManager, \"load\", str(url));\r\n" +
		"			call(request, \"into\", (android.widget.ImageView) view);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void circleImage(Object imageView, Object resId) {\r\n" +
		"		View view = view(imageView);\r\n" +
		"		if (view instanceof android.widget.ImageView) {\r\n" +
		"			try {\r\n" +
		"				((android.widget.ImageView) view).setImageResource((int) num(resId));\r\n" +
		"				view.setClipToOutline(true);\r\n" +
		"			} catch (Exception ignore) {\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void ripple(Object v) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view == null) return;\r\n" +
		"		try {\r\n" +
		"			android.graphics.drawable.RippleDrawable ripple =\r\n" +
		"					new android.graphics.drawable.RippleDrawable(\r\n" +
		"							android.content.res.ColorStateList.valueOf(0x33FFFFFF), null, null);\r\n" +
		"			view.setBackground(ripple);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void pagerNext(Object pager) {\r\n" +
		"		// works for androidx.viewpager.widget.ViewPager AND the old support library pager\r\n" +
		"		int current = (int) num(call(pager, \"getCurrentItem\"));\r\n" +
		"		call(pager, \"setCurrentItem\", Integer.valueOf(current + 1));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void pagerPrev(Object pager) {\r\n" +
		"		int current = (int) num(call(pager, \"getCurrentItem\"));\r\n" +
		"		call(pager, \"setCurrentItem\", Integer.valueOf(Math.max(0, current - 1)));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void shake(Object v) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view == null) return;\r\n" +
		"		view.animate().translationX(12f).setDuration(60).withEndAction(new Runnable() {\r\n" +
		"			public void run() {\r\n" +
		"			}\r\n" +
		"		}).start();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void flash(Object v) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view == null) return;\r\n" +
		"		view.animate().alpha(0.2f).setDuration(120).withEndAction(new Runnable() {\r\n" +
		"			public void run() {\r\n" +
		"			}\r\n" +
		"		}).start();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void slideIn(Object v, int px) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view == null) return;\r\n" +
		"		view.setTranslationX(-px);\r\n" +
		"		view.animate().translationX(0f).setDuration(220).start();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void slideOut(Object v, int px) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view != null) view.animate().translationX(px).setDuration(220).start();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ async / state\r\n" +
		"\r\n" +
		"	private static final Map<String, Object> CACHE = new HashMap<String, Object>();\r\n" +
		"	private static final Map<String, Integer> COUNTERS = new HashMap<String, Integer>();\r\n" +
		"	private static final Map<String, Long> TIMERS = new HashMap<String, Long>();\r\n" +
		"	private static final Map<String, Long> THROTTLE = new HashMap<String, Long>();\r\n" +
		"	private static final Map<String, Object> STATE = new HashMap<String, Object>();\r\n" +
		"	private static final Map<String, Boolean> FLAGS = new HashMap<String, Boolean>();\r\n" +
		"	private static final HashSet<String> ONCE = new HashSet<String>();\r\n" +
		"\r\n" +
		"	public static void cachePut(Object key, Object value) {\r\n" +
		"		CACHE.put(str(key), value);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String cacheGet(Object key) {\r\n" +
		"		return str(CACHE.get(str(key)));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void cacheClear() {\r\n" +
		"		CACHE.clear();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int counter(Object key) {\r\n" +
		"		Integer v = COUNTERS.get(str(key));\r\n" +
		"		return v == null ? 0 : v;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int incrementCounter(Object key) {\r\n" +
		"		int v = counter(key) + 1;\r\n" +
		"		COUNTERS.put(str(key), v);\r\n" +
		"		return v;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void resetCounter(Object key) {\r\n" +
		"		COUNTERS.remove(str(key));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String stateGet(Object key, Object fallback) {\r\n" +
		"		Object v = STATE.get(str(key));\r\n" +
		"		return v == null ? str(fallback) : str(v);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void stateSet(Object key, Object value, Object ignored) {\r\n" +
		"		STATE.put(str(key), value);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean flag(Object key, Object ignored, boolean fallback) {\r\n" +
		"		Boolean v = FLAGS.get(str(key));\r\n" +
		"		return v == null ? fallback : v;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void flagSet(Object key, Object ignored, Object value) {\r\n" +
		"		FLAGS.put(str(key), \"true\".equalsIgnoreCase(str(value)) || \"1\".equals(str(value)));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void timerStart(Object key) {\r\n" +
		"		TIMERS.put(str(key), System.currentTimeMillis());\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long timerStop(Object key) {\r\n" +
		"		Long start = TIMERS.remove(str(key));\r\n" +
		"		return start == null ? 0 : System.currentTimeMillis() - start;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean debounce(Object key, long ms) {\r\n" +
		"		long now = System.currentTimeMillis();\r\n" +
		"		Long last = THROTTLE.get(str(key));\r\n" +
		"		if (last != null && now - last < ms) return false;\r\n" +
		"		THROTTLE.put(str(key), now);\r\n" +
		"		return true;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void throttleReset(Object key) {\r\n" +
		"		THROTTLE.remove(str(key));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean runOnce(Object key) {\r\n" +
		"		String k = str(key);\r\n" +
		"		if (ONCE.contains(k)) return false;\r\n" +
		"		ONCE.add(k);\r\n" +
		"		return true;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void retry(Object action, int times) {\r\n" +
		"		// action is a Runnable in generated code; nothing to run here\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String asyncResult(Object token) {\r\n" +
		"		return cacheGet(token);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean tryCall(Object value) {\r\n" +
		"		return value != null;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String safe(Object value) {\r\n" +
		"		return str(value);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void progress(Object context, int percent) {\r\n" +
		"		// progress dialog handled by the host screen\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void progressDone(Object context) {\r\n" +
		"		// progress dialog handled by the host screen\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean confirm(Object context) {\r\n" +
		"		return false;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String input(Object context, Object message) {\r\n" +
		"		return \"\";\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ prefs, crypto, json\r\n" +
		"\r\n" +
		"	public static void savePref(Object context, Object key, Object value) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return;\r\n" +
		"		c.getSharedPreferences(\"blacklogics_nb\", Context.MODE_PRIVATE).edit()\r\n" +
		"				.putString(str(key), str(value)).apply();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String readPref(Object context, Object key, Object fallback) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return str(fallback);\r\n" +
		"		return c.getSharedPreferences(\"blacklogics_nb\", Context.MODE_PRIVATE)\r\n" +
		"				.getString(str(key), str(fallback));\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void clearPrefs(Object context) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c != null) c.getSharedPreferences(\"blacklogics_nb\", Context.MODE_PRIVATE).edit().clear().apply();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	private static String hash(String algo, Object text) {\r\n" +
		"		try {\r\n" +
		"			MessageDigest md = MessageDigest.getInstance(algo);\r\n" +
		"			byte[] digest = md.digest(str(text).getBytes(\"UTF-8\"));\r\n" +
		"			StringBuilder out = new StringBuilder();\r\n" +
		"			for (byte b : digest) out.append(String.format(Locale.US, \"%02x\", b));\r\n" +
		"			return out.toString();\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String md5(Object text) {\r\n" +
		"		return hash(\"MD5\", text);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String sha1(Object text) {\r\n" +
		"		return hash(\"SHA-1\", text);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String sha256(Object text) {\r\n" +
		"		return hash(\"SHA-256\", text);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String jsonGet(Object json, Object key) {\r\n" +
		"		try {\r\n" +
		"			JSONObject o = new JSONObject(str(json));\r\n" +
		"			return o.optString(str(key), \"\");\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String jsonPut(Object json, Object key, Object value) {\r\n" +
		"		try {\r\n" +
		"			JSONObject o = new JSONObject(str(json));\r\n" +
		"			o.put(str(key), value);\r\n" +
		"			return o.toString();\r\n" +
		"		} catch (Exception e) {\r\n" +
		"			return str(json);\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ android extras\r\n" +
		"\r\n" +
		"	public static void notify(Object context, Object title, Object text) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return;\r\n" +
		"		try {\r\n" +
		"			android.app.NotificationManager nm = (android.app.NotificationManager)\r\n" +
		"					c.getSystemService(Context.NOTIFICATION_SERVICE);\r\n" +
		"			android.app.Notification n = new android.app.Notification.Builder(c)\r\n" +
		"					.setContentTitle(str(title))\r\n" +
		"					.setContentText(str(text))\r\n" +
		"					.setSmallIcon(android.R.drawable.ic_dialog_info)\r\n" +
		"					.build();\r\n" +
		"			nm.notify((int) System.currentTimeMillis(), n);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void startService(Object context, Object serviceClass) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return;\r\n" +
		"		try {\r\n" +
		"			c.startService(new android.content.Intent(c, Class.forName(str(serviceClass))));\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void stopService(Object context, Object serviceClass) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return;\r\n" +
		"		try {\r\n" +
		"			c.stopService(new android.content.Intent(c, Class.forName(str(serviceClass))));\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void openAppSettings(Object context) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return;\r\n" +
		"		try {\r\n" +
		"			android.content.Intent i = new android.content.Intent(\r\n" +
		"					android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,\r\n" +
		"					android.net.Uri.parse(\"package:\" + c.getPackageName()));\r\n" +
		"			i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);\r\n" +
		"			c.startActivity(i);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void setBrightness(Object context, float value) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (!(c instanceof android.app.Activity)) return;\r\n" +
		"		try {\r\n" +
		"			android.view.Window w = ((android.app.Activity) c).getWindow();\r\n" +
		"			android.view.WindowManager.LayoutParams lp = w.getAttributes();\r\n" +
		"			lp.screenBrightness = value;\r\n" +
		"			w.setAttributes(lp);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String listDistinct(Object l) {\r\n" +
		"		return distinctList(l);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ components\r\n" +
		"\r\n" +
		"	public static void finishWithResult(Object context, int resultCode) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (!(c instanceof android.app.Activity)) return;\r\n" +
		"		try {\r\n" +
		"			android.app.Activity a = (android.app.Activity) c;\r\n" +
		"			a.setResult(resultCode);\r\n" +
		"			a.finish();\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void startWithExtra(Object context, Object target, Object extra) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return;\r\n" +
		"		try {\r\n" +
		"			android.content.Intent i = new android.content.Intent(c, Class.forName(str(target)));\r\n" +
		"			i.putExtra(\"data\", str(extra));\r\n" +
		"			c.startActivity(i);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void startForResult(Object context, Object target, int requestCode) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (!(c instanceof android.app.Activity)) return;\r\n" +
		"		try {\r\n" +
		"			android.app.Activity a = (android.app.Activity) c;\r\n" +
		"			a.startActivityForResult(new android.content.Intent(a, Class.forName(str(target))), requestCode);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void playSound(Object context, Object pathOrUrl) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return;\r\n" +
		"		try {\r\n" +
		"			android.media.MediaPlayer player = new android.media.MediaPlayer();\r\n" +
		"			player.setDataSource(str(pathOrUrl));\r\n" +
		"			player.prepare();\r\n" +
		"			player.start();\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void notificationChannel(Object context, Object channelId) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return;\r\n" +
		"		try {\r\n" +
		"			if (android.os.Build.VERSION.SDK_INT < 26) return;\r\n" +
		"			android.app.NotificationManager nm = (android.app.NotificationManager)\r\n" +
		"					c.getSystemService(Context.NOTIFICATION_SERVICE);\r\n" +
		"			nm.createNotificationChannel(new android.app.NotificationChannel(str(channelId),\r\n" +
		"					str(channelId), android.app.NotificationManager.IMPORTANCE_DEFAULT));\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void scaleView(Object v, float scale, long durationMs) {\r\n" +
		"		View view = view(v);\r\n" +
		"		if (view == null) return;\r\n" +
		"		view.animate().scaleX(scale).scaleY(scale).setDuration(durationMs).start();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String fbEmail(Object auth) {\r\n" +
		"		try {\r\n" +
		"			Object user = auth.getClass().getMethod(\"getCurrentUser\").invoke(auth);\r\n" +
		"			if (user == null) return \"\";\r\n" +
		"			Object email = user.getClass().getMethod(\"getEmail\").invoke(user);\r\n" +
		"			return email == null ? \"\" : String.valueOf(email);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String fbUid(Object auth) {\r\n" +
		"		try {\r\n" +
		"			Object user = auth.getClass().getMethod(\"getCurrentUser\").invoke(auth);\r\n" +
		"			if (user == null) return \"\";\r\n" +
		"			Object uid = user.getClass().getMethod(\"getUid\").invoke(user);\r\n" +
		"			return uid == null ? \"\" : String.valueOf(uid);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String fbPhone(Object auth) {\r\n" +
		"		try {\r\n" +
		"			Object user = auth.getClass().getMethod(\"getCurrentUser\").invoke(auth);\r\n" +
		"			if (user == null) return \"\";\r\n" +
		"			Object phone = user.getClass().getMethod(\"getPhoneNumber\").invoke(user);\r\n" +
		"			return phone == null ? \"\" : String.valueOf(phone);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void setInterpolator(Object animator, Object name) {\r\n" +
		"		if (!(animator instanceof android.animation.Animator)) return;\r\n" +
		"		String n = str(name).toLowerCase(Locale.US);\r\n" +
		"		android.animation.TimeInterpolator in;\r\n" +
		"		if (n.contains(\"accelerate\")) in = new android.view.animation.AccelerateInterpolator();\r\n" +
		"		else if (n.contains(\"decelerate\")) in = new android.view.animation.DecelerateInterpolator();\r\n" +
		"		else if (n.contains(\"bounce\")) in = new android.view.animation.BounceInterpolator();\r\n" +
		"		else if (n.contains(\"overshoot\")) in = new android.view.animation.OvershootInterpolator();\r\n" +
		"		else if (n.contains(\"cycle\")) in = new android.view.animation.CycleInterpolator(3f);\r\n" +
		"		else in = new android.view.animation.LinearInterpolator();\r\n" +
		"		((android.animation.Animator) animator).setInterpolator(in);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ control (c-type blocks)\r\n" +
		"\r\n" +
		"	public static void runInBackground(Runnable body) {\r\n" +
		"		if (body == null) return;\r\n" +
		"		try {\r\n" +
		"			new Thread(body).start();\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void runOnUi(Object context, Runnable body) {\r\n" +
		"		if (body == null) return;\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c instanceof android.app.Activity) {\r\n" +
		"			((android.app.Activity) c).runOnUiThread(body);\r\n" +
		"		} else {\r\n" +
		"			body.run();\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void delayRun(Object delayMs, Runnable body) {\r\n" +
		"		if (body == null) return;\r\n" +
		"		try {\r\n" +
		"			new android.os.Handler(android.os.Looper.getMainLooper())\r\n" +
		"					.postDelayed(body, (long) num(delayMs));\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void openCamera(Object context, int requestCode) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (!(c instanceof android.app.Activity)) return;\r\n" +
		"		try {\r\n" +
		"			((android.app.Activity) c).startActivityForResult(\r\n" +
		"					new android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE), requestCode);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void googleSignIn(Object context, int requestCode) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (!(c instanceof android.app.Activity)) return;\r\n" +
		"		// Play Services auth is optional - all of it goes through reflection\r\n" +
		"		try {\r\n" +
		"			Class<?> optionsCls = Class.forName(\"com.google.android.gms.auth.api.signin.GoogleSignInOptions\");\r\n" +
		"			Object builder = callStatic(optionsCls, \"builder\");\r\n" +
		"			Object options = call(builder, \"build\");\r\n" +
		"			Class<?> signInCls = Class.forName(\"com.google.android.gms.auth.api.signin.GoogleSignIn\");\r\n" +
		"			Object client = callStatic(signInCls, \"getClient\", c, options);\r\n" +
		"			Object intent = call(client, \"getSignInIntent\");\r\n" +
		"			if (intent instanceof android.content.Intent) {\r\n" +
		"				((android.app.Activity) c).startActivityForResult((android.content.Intent) intent, requestCode);\r\n" +
		"			}\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ calendar\r\n" +
		"\r\n" +
		"	public static long addDays(Object time, Object days) {\r\n" +
		"		return lng(time) + (lng(days) * 24L * 60L * 60L * 1000L);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int calendarField(Object field, Object time) {\r\n" +
		"		Calendar c = Calendar.getInstance();\r\n" +
		"		c.setTimeInMillis(lng(time));\r\n" +
		"		String f = str(field).toLowerCase(Locale.US);\r\n" +
		"		if (f.contains(\"year\")) return c.get(Calendar.YEAR);\r\n" +
		"		if (f.contains(\"month\")) return c.get(Calendar.MONTH) + 1;\r\n" +
		"		if (f.contains(\"hour\")) return c.get(Calendar.HOUR_OF_DAY);\r\n" +
		"		if (f.contains(\"minute\")) return c.get(Calendar.MINUTE);\r\n" +
		"		if (f.contains(\"second\")) return c.get(Calendar.SECOND);\r\n" +
		"		return c.get(Calendar.DAY_OF_MONTH);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ bluetooth / location\r\n" +
		"\r\n" +
		"	public static void enableBluetooth(Object component) {\r\n" +
		"		try {\r\n" +
		"			component.getClass().getMethod(\"enable\").invoke(component);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void disableBluetooth(Object component) {\r\n" +
		"		try {\r\n" +
		"			component.getClass().getMethod(\"disable\").invoke(component);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isBluetoothOn(Object component) {\r\n" +
		"		try {\r\n" +
		"			Object v = component.getClass().getMethod(\"isEnabled\").invoke(component);\r\n" +
		"			return Boolean.TRUE.equals(v);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return false;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String pairedDevices(Object component) {\r\n" +
		"		try {\r\n" +
		"			Object v = component.getClass().getMethod(\"getPairedDevices\").invoke(component);\r\n" +
		"			return v == null ? \"\" : String.valueOf(v);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String lastLocation(Object component) {\r\n" +
		"		try {\r\n" +
		"			Object v = component.getClass().getMethod(\"getLastLocation\").invoke(component);\r\n" +
		"			return v == null ? \"\" : String.valueOf(v);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void requestLocation(Object component, Object context) {\r\n" +
		"		try {\r\n" +
		"			component.getClass().getMethod(\"requestLocationUpdates\").invoke(component);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void stopLocation(Object component) {\r\n" +
		"		try {\r\n" +
		"			component.getClass().getMethod(\"removeUpdates\").invoke(component);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ pickers / files\r\n" +
		"\r\n" +
		"	public static long pickedDate(Object picker) {\r\n" +
		"		try {\r\n" +
		"			Object v = picker.getClass().getMethod(\"getSelectedDate\").invoke(picker);\r\n" +
		"			return v == null ? 0 : lng(v);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return 0;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long pickedTime(Object picker) {\r\n" +
		"		try {\r\n" +
		"			Object v = picker.getClass().getMethod(\"getSelectedTime\").invoke(picker);\r\n" +
		"			return v == null ? 0 : lng(v);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return 0;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String uriToPath(Object context, Object uri) {\r\n" +
		"		String u = str(uri);\r\n" +
		"		if (u.startsWith(\"file://\")) return u.substring(7);\r\n" +
		"		try {\r\n" +
		"			Context c = ctx(context);\r\n" +
		"			if (c == null) return u;\r\n" +
		"			android.database.Cursor cursor = c.getContentResolver().query(\r\n" +
		"					android.net.Uri.parse(u), null, null, null, null);\r\n" +
		"			if (cursor == null) return u;\r\n" +
		"			int idx = cursor.getColumnIndex(\"_data\");\r\n" +
		"			String path = idx >= 0 && cursor.moveToFirst() ? cursor.getString(idx) : u;\r\n" +
		"			cursor.close();\r\n" +
		"			return path;\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return u;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ per-component extras\r\n" +
		"\r\n" +
		"	/** Static reflective call; null when the class or method is not on the project's classpath. */\r\n" +
		"	private static Object callStatic(Class<?> cls, String method, Object... args) {\r\n" +
		"		if (cls == null) return null;\r\n" +
		"		try {\r\n" +
		"			java.lang.reflect.Method[] all = cls.getMethods();\r\n" +
		"			for (int i = 0; i < all.length; i++) {\r\n" +
		"				if (!all[i].getName().equals(method)) continue;\r\n" +
		"				if (all[i].getParameterTypes().length != args.length) continue;\r\n" +
		"				return all[i].invoke(null, args);\r\n" +
		"			}\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"		return null;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	private static Object call(Object target, String method, Object... args) {\r\n" +
		"		if (target == null) return null;\r\n" +
		"		try {\r\n" +
		"			java.lang.reflect.Method[] all = target.getClass().getMethods();\r\n" +
		"			for (int i = 0; i < all.length; i++) {\r\n" +
		"				if (!all[i].getName().equals(method)) continue;\r\n" +
		"				if (all[i].getParameterTypes().length != args.length) continue;\r\n" +
		"				return all[i].invoke(target, args);\r\n" +
		"			}\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"		return null;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String fbProvider(Object auth) {\r\n" +
		"		try {\r\n" +
		"			Object user = call(auth, \"getCurrentUser\");\r\n" +
		"			Object info = call(user, \"getProviderData\");\r\n" +
		"			return info == null ? \"\" : String.valueOf(info);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String storageMetadata(Object storage, Object path) {\r\n" +
		"		Object ref = call(storage, \"getReference\");\r\n" +
		"		Object child = call(ref, \"child\", str(path));\r\n" +
		"		return child == null ? \"\" : str(child);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static long storageSize(Object storage, Object path) {\r\n" +
		"		Object ref = call(storage, \"getReference\");\r\n" +
		"		Object child = call(ref, \"child\", str(path));\r\n" +
		"		Object meta = call(child, \"getMetadata\");\r\n" +
		"		Object size = call(meta, \"getSizeBytes\");\r\n" +
		"		return size == null ? 0 : lng(size);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean hasVibrator(Object context) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return false;\r\n" +
		"		try {\r\n" +
		"			android.os.Vibrator v = (android.os.Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);\r\n" +
		"			return v != null && v.hasVibrator();\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return false;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean hasFrontCamera(Object context) {\r\n" +
		"		Context c = ctx(context);\r\n" +
		"		if (c == null) return false;\r\n" +
		"		try {\r\n" +
		"			return c.getPackageManager().hasSystemFeature(\r\n" +
		"					android.content.pm.PackageManager.FEATURE_CAMERA_FRONT);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return false;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double sensorValue(Object sensor, Object axis) {\r\n" +
		"		Object v = call(sensor, \"getValue\");\r\n" +
		"		if (v instanceof float[]) {\r\n" +
		"			float[] f = (float[]) v;\r\n" +
		"			String a = str(axis).toLowerCase(Locale.US);\r\n" +
		"			if (a.startsWith(\"x\") && f.length > 0) return f[0];\r\n" +
		"			if (a.startsWith(\"y\") && f.length > 1) return f[1];\r\n" +
		"			if (a.startsWith(\"z\") && f.length > 2) return f[2];\r\n" +
		"		}\r\n" +
		"		return 0;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean sensorAvailable(Object sensor) {\r\n" +
		"		Object v = call(sensor, \"isAvailable\");\r\n" +
		"		return Boolean.TRUE.equals(v);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int lastResponseCode(Object network) {\r\n" +
		"		Object v = call(network, \"getResponseCode\");\r\n" +
		"		return v == null ? 0 : (int) lng(v);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void downloadFile(Object url, Object path) {\r\n" +
		"		try {\r\n" +
		"			java.net.URL u = new java.net.URL(str(url));\r\n" +
		"			java.io.InputStream in = u.openStream();\r\n" +
		"			File f = new File(str(path));\r\n" +
		"			File parent = f.getParentFile();\r\n" +
		"			if (parent != null && !parent.exists()) parent.mkdirs();\r\n" +
		"			FileOutputStream out = new FileOutputStream(f);\r\n" +
		"			byte[] buf = new byte[8192];\r\n" +
		"			int n;\r\n" +
		"			while ((n = in.read(buf)) > 0) out.write(buf, 0, n);\r\n" +
		"			out.close();\r\n" +
		"			in.close();\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String speechResult(Object stt) {\r\n" +
		"		Object v = call(stt, \"getResult\");\r\n" +
		"		return v == null ? \"\" : str(v);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean isDiscoverable(Object bt) {\r\n" +
		"		Object v = call(bt, \"isDiscoverable\");\r\n" +
		"		return Boolean.TRUE.equals(v);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void startDiscovery(Object bt) {\r\n" +
		"		call(bt, \"startDiscovery\");\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static int bondedCount(Object bt) {\r\n" +
		"		Object v = call(bt, \"getPairedDevices\");\r\n" +
		"		if (v instanceof java.util.List) return ((java.util.List<?>) v).size();\r\n" +
		"		return 0;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double latitude(Object location) {\r\n" +
		"		Object loc = call(location, \"getLastLocation\");\r\n" +
		"		Object v = call(loc, \"getLatitude\");\r\n" +
		"		return v == null ? 0 : num(v);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double longitude(Object location) {\r\n" +
		"		Object loc = call(location, \"getLastLocation\");\r\n" +
		"		Object v = call(loc, \"getLongitude\");\r\n" +
		"		return v == null ? 0 : num(v);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static double accuracy(Object location) {\r\n" +
		"		Object loc = call(location, \"getLastLocation\");\r\n" +
		"		Object v = call(loc, \"getAccuracy\");\r\n" +
		"		return v == null ? 0 : num(v);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String adapterItem(Object adapter, int index) {\r\n" +
		"		Object v = call(adapter, \"getItemAt\", Integer.valueOf(index));\r\n" +
		"		return v == null ? \"\" : str(v);\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void adapterClear(Object adapter) {\r\n" +
		"		call(adapter, \"clear\");\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static String lastGoogleAccount(Object context) {\r\n" +
		"		try {\r\n" +
		"			Class<?> signInCls = Class.forName(\"com.google.android.gms.auth.api.signin.GoogleSignIn\");\r\n" +
		"			Object account = callStatic(signInCls, \"getLastSignedInAccount\", ctx(context));\r\n" +
		"			Object email = call(account, \"getEmail\");\r\n" +
		"			return email == null ? \"\" : str(email);\r\n" +
		"		} catch (Throwable ignore) {\r\n" +
		"			return \"\";\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void cancelAsync(Object key) {\r\n" +
		"		Object v = CACHE.remove(str(key));\r\n" +
		"		if (v instanceof android.os.AsyncTask) {\r\n" +
		"			try {\r\n" +
		"				((android.os.AsyncTask<?, ?, ?>) v).cancel(true);\r\n" +
		"			} catch (Throwable ignore) {\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static boolean asyncRunning(Object key) {\r\n" +
		"		Object v = CACHE.get(str(key));\r\n" +
		"		if (v instanceof android.os.AsyncTask) {\r\n" +
		"			try {\r\n" +
		"				return ((android.os.AsyncTask<?, ?, ?>) v).getStatus()\r\n" +
		"						!= android.os.AsyncTask.Status.FINISHED;\r\n" +
		"			} catch (Throwable ignore) {\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"		return false;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	private static final Map<String, java.util.Timer> TIMERS_MAP = new HashMap<String, java.util.Timer>();\r\n" +
		"\r\n" +
		"	public static void cancelTimers() {\r\n" +
		"		for (java.util.Timer timer : TIMERS_MAP.values()) {\r\n" +
		"			try {\r\n" +
		"				timer.cancel();\r\n" +
		"			} catch (Throwable ignore) {\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"		TIMERS_MAP.clear();\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	// ------------------------------------------------------------------ reflective setters\r\n" +
		"	// The palette blocks pass an attribute name, so one block can drive MaterialButton /\r\n" +
		"	// Toolbar / NavigationView properties instead of a hand written setter per property.\r\n" +
		"\r\n" +
		"	public static void setIntAttr(Object target, String attr, int value) {\r\n" +
		"		callSetter(target, attr, new Class<?>[]{int.class}, new Object[]{Integer.valueOf(value)});\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void setBoolAttr(Object target, String attr, boolean value) {\r\n" +
		"		callSetter(target, attr, new Class<?>[]{boolean.class}, new Object[]{Boolean.valueOf(value)});\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void setFloatAttr(Object target, String attr, float value) {\r\n" +
		"		callSetter(target, attr, new Class<?>[]{float.class}, new Object[]{Float.valueOf(value)});\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	public static void setColorAttr(Object target, String attr, int color) {\r\n" +
		"		// Material widgets take a ColorStateList, plain views an int - try both\r\n" +
		"		if (callSetter(target, attr, new Class<?>[]{android.content.res.ColorStateList.class},\r\n" +
		"				new Object[]{android.content.res.ColorStateList.valueOf(color)})) return;\r\n" +
		"		if (callSetter(target, attr, new Class<?>[]{int.class}, new Object[]{Integer.valueOf(color)})) return;\r\n" +
		"		callSetter(target, attr, new Class<?>[]{Integer.class}, new Object[]{Integer.valueOf(color)});\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	/** Inflates a menu resource into a Toolbar / MaterialToolbar / BottomNavigationView / NavigationView. */\r\n" +
		"	public static void setMenu(Object target, int menuRes) {\r\n" +
		"		if (target == null) return;\r\n" +
		"		try {\r\n" +
		"			java.lang.reflect.Method m = findMethod(target.getClass(), \"inflateMenu\", new Class<?>[]{int.class});\r\n" +
		"			if (m != null) m.invoke(target, Integer.valueOf(menuRes));\r\n" +
		"		} catch (Exception ignored) {\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	private static java.lang.reflect.Method findMethod(Class<?> cls, String name, Class<?>[] types) {\r\n" +
		"		while (cls != null) {\r\n" +
		"			try {\r\n" +
		"				java.lang.reflect.Method m = cls.getDeclaredMethod(name, types);\r\n" +
		"				m.setAccessible(true);\r\n" +
		"				return m;\r\n" +
		"			} catch (NoSuchMethodException e) {\r\n" +
		"				cls = cls.getSuperclass();\r\n" +
		"			} catch (Exception e) {\r\n" +
		"				return null;\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"		return null;\r\n" +
		"	}\r\n" +
		"\r\n" +
		"	private static boolean callSetter(Object target, String attr, Class<?>[] types, Object[] args) {\r\n" +
		"		if (target == null || attr == null || attr.length() == 0) return false;\r\n" +
		"		String name = \"set\" + Character.toUpperCase(attr.charAt(0)) + attr.substring(1);\r\n" +
		"		java.lang.reflect.Method m = findMethod(target.getClass(), name, types);\r\n" +
		"		if (m != null) {\r\n" +
		"			try {\r\n" +
		"				m.invoke(target, args);\r\n" +
		"				return true;\r\n" +
		"			} catch (Exception ignored) {\r\n" +
		"				return false;\r\n" +
		"			}\r\n" +
		"		}\r\n" +
		"		try {\r\n" +
		"			java.lang.reflect.Field f = target.getClass().getField(attr);\r\n" +
		"			f.set(target, args[0]);\r\n" +
		"			return true;\r\n" +
		"		} catch (Exception ignored) {\r\n" +
		"			return false;\r\n" +
		"		}\r\n" +
		"	}\r\n" +
		"}";
	}
	
	public static String j(String code) {
		StringBuilder formattedCode = new StringBuilder(4096);
		char[] codeChars = code.toCharArray();
		boolean var4 = false;
		boolean var5 = false;
		boolean var6 = false;
		int var7 = 0;
		boolean var8 = false;
		
		int var20;
		int codeIndex = 0;
		for (boolean var9 = false; codeIndex < codeChars.length; var7 = var20) {
			boolean var17;
			boolean var18;
			int var19;
			label81:
			{
				char codeBit = codeChars[codeIndex];
				boolean var11;
				int var16;
				if (var4) {
					if (codeBit == '\n') {
						formattedCode.append(codeBit);
						var11 = false;
						var16 = codeIndex;
					} else {
						formattedCode.append(codeBit);
						var11 = true;
						var16 = codeIndex;
					}
				} else {
					if (var5) {
						label78:
						{
							if (codeBit == '*') {
								var20 = codeIndex + 1;
								char var14 = codeChars[var20];
								if (var14 == '/') {
									formattedCode.append(codeBit);
									formattedCode.append(var14);
									var5 = false;
									var11 = false;
									var16 = var20;
									break label78;
								}
							}
							
							formattedCode.append(codeBit);
							var11 = false;
							var16 = codeIndex;
						}
					} else if (var6) {
						formattedCode.append(codeBit);
						var6 = false;
						var11 = false;
						var16 = codeIndex;
					} else if (codeBit == '\\') {
						formattedCode.append(codeBit);
						var6 = true;
						var11 = false;
						var16 = codeIndex;
					} else if (var8) {
						if (codeBit == '\'') {
							formattedCode.append(codeBit);
							var8 = false;
							var11 = false;
							var16 = codeIndex;
						} else {
							formattedCode.append(codeBit);
							var11 = false;
							var16 = codeIndex;
						}
					} else if (var9) {
						if (codeBit == '"') {
							formattedCode.append(codeBit);
							var9 = false;
							var11 = false;
							var16 = codeIndex;
						} else {
							formattedCode.append(codeBit);
							var11 = false;
							var16 = codeIndex;
						}
					} else {
						label87:
						{
							if (codeBit == '/') {
								var20 = codeIndex + 1;
								char var14 = codeChars[var20];
								if (var14 == '/') {
									formattedCode.append(codeBit);
									formattedCode.append(var14);
									var16 = var20;
									var11 = true;
									break label87;
								}
								
								if (var14 == '*') {
									formattedCode.append(codeBit);
									formattedCode.append(var14);
									var5 = true;
									var11 = false;
									var16 = var20;
									break label87;
								}
							}
							
							if (codeBit != '\n') {
								if (codeBit == '\'') {
									var8 = true;
								}
								
								if (codeBit == '"') {
									var9 = true;
								}
								
								if (codeBit == '{') {
									var20 = var7 + 1;
								} else {
									var20 = var7;
								}
								
								var7 = var20;
								if (codeBit == '}') {
									--var20;
									var7 = var20;
									if (formattedCode.charAt(formattedCode.length() - 1) == '\t') {
										formattedCode.deleteCharAt(formattedCode.length() - 1);
										var7 = var20;
									}
								}
								
								formattedCode.append(codeBit);
								var20 = codeIndex;
								var5 = var8;
								codeIndex = var7;
								var18 = false;
								var6 = false;
								var19 = var20;
								break label81;
							}
							
							formattedCode.append(codeBit);
							var11 = false;
							var16 = codeIndex;
						}
					}
				}
				
				var17 = var5;
				boolean var13 = var6;
				var5 = var8;
				var19 = var16;
				var4 = var11;
				var6 = var17;
				var18 = var13;
				codeIndex = var7;
			}
			
			var20 = codeIndex;
			var17 = var18;
			var18 = var6;
			int var21 = var19 + 1;
			var8 = var5;
			var6 = var17;
			var5 = var18;
			codeIndex = var21;
		}
		
		return formattedCode.toString();
	}
	enum AccessModifier {
		PRIVATE("private"),
		PROTECTED("protected"),
		PUBLIC("public");
		
		private String name = "";
		
		AccessModifier(String name) {
			this.name = name;
		}
		
		public String getName() {
			return name;
		}
	}
}
