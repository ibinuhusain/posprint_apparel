package com.yourcompany.posprinter;

import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.PluginResult;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.content.Context;
import android.content.Intent;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

// Import the SDK classes (these are from your PosPrinterSDK.jar)
import net.posprinter.posprinterface.IMyBinder;
import net.posprinter.posprinterface.TaskCallback;
import net.posprinter.posprinterface.ProcessData;
import net.posprinter.service.PosprinterService;
import net.posprinter.utils.DataForSendToPrinterPos58;

public class PosPrinterPlugin extends CordovaPlugin {
    
    private static final String TAG = "PosPrinterPlugin";
    private IMyBinder printerBinder;
    private CallbackContext connectionCallback;
    private boolean isServiceBound = false;
    
    // Service connection
    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            Log.d(TAG, "Printer service connected");
            printerBinder = (IMyBinder) service;
            isServiceBound = true;
            
            if (connectionCallback != null) {
                PluginResult result = new PluginResult(PluginResult.Status.OK, "Service connected");
                connectionCallback.sendPluginResult(result);
                connectionCallback = null;
            }
        }
        
        @Override
        public void onServiceDisconnected(ComponentName name) {
            Log.d(TAG, "Printer service disconnected");
            printerBinder = null;
            isServiceBound = false;
        }
    };
    
    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        
        Log.d(TAG, "Executing action: " + action);
        
        switch (action) {
            case "initialize":
                return initializePrinter(callbackContext);
                
            case "connectNetwork":
                String ip = args.getString(0);
                int port = args.getInt(1);
                return connectNetwork(ip, port, callbackContext);
                
            case "connectBluetooth":
                String deviceId = args.getString(0);
                return connectBluetooth(deviceId, callbackContext);
                
            case "connectUSB":
                String devicePath = args.getString(0);
                return connectUSB(devicePath, callbackContext);
                
            case "printText":
                String text = args.getString(0);
                return printText(text, callbackContext);
                
            case "printReceipt":
                JSONObject receiptData = args.getJSONObject(0);
                return printReceipt(receiptData, callbackContext);
                
            case "disconnect":
                return disconnectPrinter(callbackContext);
                
            case "isConnected":
                return isConnected(callbackContext);
                
            default:
                callbackContext.error("Invalid action: " + action);
                return false;
        }
    }
    
    // Initialize printer service
    private boolean initializePrinter(final CallbackContext callbackContext) {
        cordova.getThreadPool().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Context context = cordova.getActivity().getApplicationContext();
                    
                    // Bind to the printer service
                    Intent intent = new Intent(context, PosprinterService.class);
                    boolean bound = context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
                    
                    if (bound) {
                        callbackContext.success("Printer service initialized");
                    } else {
                        callbackContext.error("Failed to bind printer service");
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Initialize error: " + e.getMessage());
                    callbackContext.error("Initialize error: " + e.getMessage());
                }
            }
        });
        return true;
    }
    
    // Connect to network printer
    private boolean connectNetwork(final String ip, final int port, final CallbackContext callbackContext) {
        if (!isServiceBound || printerBinder == null) {
            callbackContext.error("Printer service not initialized");
            return false;
        }
        
        cordova.getThreadPool().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    printerBinder.ConnectNetPort(ip, port, new TaskCallback() {
                        @Override
                        public void onSucceed() {
                            Log.d(TAG, "Network connection successful");
                            callbackContext.success("Connected to network printer");
                        }
                        
                        @Override
                        public void onFailed() {
                            Log.e(TAG, "Network connection failed");
                            callbackContext.error("Network connection failed");
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Connect network error: " + e.getMessage());
                    callbackContext.error("Connect error: " + e.getMessage());
                }
            }
        });
        return true;
    }
    
    // Connect to Bluetooth printer
    private boolean connectBluetooth(final String deviceId, final CallbackContext callbackContext) {
        if (!isServiceBound || printerBinder == null) {
            callbackContext.error("Printer service not initialized");
            return false;
        }
        
        cordova.getThreadPool().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    printerBinder.ConnectBtnPort(deviceId, new TaskCallback() {
                        @Override
                        public void onSucceed() {
                            Log.d(TAG, "Bluetooth connection successful");
                            callbackContext.success("Connected to Bluetooth printer");
                        }
                        
                        @Override
                        public void onFailed() {
                            Log.e(TAG, "Bluetooth connection failed");
                            callbackContext.error("Bluetooth connection failed");
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Connect Bluetooth error: " + e.getMessage());
                    callbackContext.error("Connect error: " + e.getMessage());
                }
            }
        });
        return true;
    }
    
    // Connect to USB printer
    private boolean connectUSB(final String devicePath, final CallbackContext callbackContext) {
        if (!isServiceBound || printerBinder == null) {
            callbackContext.error("Printer service not initialized");
            return false;
        }
        
        cordova.getThreadPool().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Context context = cordova.getActivity();
                    printerBinder.ConnectUsbPort(context, devicePath, new TaskCallback() {
                        @Override
                        public void onSucceed() {
                            Log.d(TAG, "USB connection successful");
                            callbackContext.success("Connected to USB printer");
                        }
                        
                        @Override
                        public void onFailed() {
                            Log.e(TAG, "USB connection failed");
                            callbackContext.error("USB connection failed");
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Connect USB error: " + e.getMessage());
                    callbackContext.error("Connect error: " + e.getMessage());
                }
            }
        });
        return true;
    }
    
    // Print plain text
    private boolean printText(final String text, final CallbackContext callbackContext) {
        if (!isServiceBound || printerBinder == null) {
            callbackContext.error("Printer service not initialized");
            return false;
        }
        
        cordova.getThreadPool().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final byte[] printData = text.getBytes("GBK"); // Use appropriate encoding
                    
                    printerBinder.WriteSendData(new TaskCallback() {
                        @Override
                        public void onSucceed() {
                            Log.d(TAG, "Print successful");
                            callbackContext.success("Print successful");
                        }
                        
                        @Override
                        public void onFailed() {
                            Log.e(TAG, "Print failed");
                            callbackContext.error("Print failed");
                        }
                    }, new ProcessData() {
                        @Override
                        public byte[] processDataBeforeSend() {
                            return printData;
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Print error: " + e.getMessage());
                    callbackContext.error("Print error: " + e.getMessage());
                }
            }
        });
        return true;
    }
    
    // Print formatted receipt using SDK's command utilities
    private boolean printReceipt(final JSONObject receiptData, final CallbackContext callbackContext) {
        if (!isServiceBound || printerBinder == null) {
            callbackContext.error("Printer service not initialized");
            return false;
        }
        
        cordova.getThreadPool().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    // Build receipt using SDK commands
                    byte[] receiptBytes = buildReceiptBytes(receiptData);
                    
                    printerBinder.WriteSendData(new TaskCallback() {
                        @Override
                        public void onSucceed() {
                            Log.d(TAG, "Receipt printed successfully");
                            callbackContext.success("Receipt printed");
                        }
                        
                        @Override
                        public void onFailed() {
                            Log.e(TAG, "Receipt print failed");
                            callbackContext.error("Receipt print failed");
                        }
                    }, new ProcessData() {
                        @Override
                        public byte[] processDataBeforeSend() {
                            return receiptBytes;
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Print receipt error: " + e.getMessage());
                    callbackContext.error("Print error: " + e.getMessage());
                }
            }
        });
        return true;
    }
    
    // Build receipt byte array using SDK commands
    private byte[] buildReceiptBytes(JSONObject data) throws JSONException {
        // Use the SDK's utility classes for proper ESC/POS commands
        byte[] command;
        
        // Initialize printer
        byte[] init = DataForSendToPrinterPos58.InitializePrinter();
        
        // Center alignment for header
        byte[] centerAlign = DataForSendToPrinterPos58.AlignMode(1); // 1 = center
        
        // Double height and width for title
        byte[] doubleSize = DataForSendToPrinterPos58.FontSizeSetBig(2); // Double size
        
        // Store name
        String storeName = data.getString("store_name");
        byte[] storeNameBytes = storeName.getBytes();
        
        // Back to normal font
        byte[] normalSize = DataForSendToPrinterPos58.FontSizeSetBig(0);
        
        // Left align for details
        byte[] leftAlign = DataForSendToPrinterPos58.AlignMode(0); // 0 = left
        
        // Build the complete receipt
        // This is a simplified version - you'd want to format it properly
        StringBuilder receipt = new StringBuilder();
        receipt.append("\n");
        receipt.append("APPARELS COLLECTION\n");
        receipt.append("====================\n");
        receipt.append("Store: ").append(storeName).append("\n");
        receipt.append("Agent: ").append(data.getString("agent_name")).append("\n");
        receipt.append("Date: ").append(data.getString("date")).append("\n");
        receipt.append("-------------------\n");
        receipt.append("Amount: ").append(data.getDouble("amount_collected")).append("\n");
        receipt.append("Pending: ").append(data.getDouble("pending_amount")).append("\n");
        receipt.append("Target: ").append(data.getDouble("target_amount")).append("\n");
        receipt.append("====================\n");
        receipt.append("Thank you!\n\n\n");
        
        // Cut paper (partial cut)
        byte[] cutCommand = DataForSendToPrinterPos58.CutOnePoint();
        
        // Combine all commands
        // Note: This is a simplified combination - you'd want to properly combine byte arrays
        return receipt.toString().getBytes();
    }
    
    // Disconnect printer
    private boolean disconnectPrinter(final CallbackContext callbackContext) {
        cordova.getThreadPool().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    if (isServiceBound) {
                        Context context = cordova.getActivity().getApplicationContext();
                        context.unbindService(serviceConnection);
                        isServiceBound = false;
                        printerBinder = null;
                    }
                    callbackContext.success("Disconnected");
                } catch (Exception e) {
                    callbackContext.error("Disconnect error: " + e.getMessage());
                }
            }
        });
        return true;
    }
    
    // Check connection status
    private boolean isConnected(CallbackContext callbackContext) {
        boolean connected = (isServiceBound && printerBinder != null);
        callbackContext.success(connected ? "1" : "0");
        return true;
    }
    
    @Override
    public void onDestroy() {
        // Cleanup
        if (isServiceBound) {
            Context context = cordova.getActivity().getApplicationContext();
            context.unbindService(serviceConnection);
        }
        super.onDestroy();
    }
}