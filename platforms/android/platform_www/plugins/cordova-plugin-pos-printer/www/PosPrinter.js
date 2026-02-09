cordova.define("cordova-plugin-pos-printer.PosPrinter", function(require, exports, module) {
var exec = require('cordova/exec');

var PosPrinter = {
    
    // Initialize the printer service
    initialize: function(successCallback, errorCallback) {
        exec(successCallback, errorCallback, "PosPrinter", "initialize", []);
    },
    
    // Connect to network printer
    connectNetwork: function(ip, port, successCallback, errorCallback) {
        exec(successCallback, errorCallback, "PosPrinter", "connectNetwork", [ip, port]);
    },
    
    // Connect to Bluetooth printer
    connectBluetooth: function(deviceId, successCallback, errorCallback) {
        exec(successCallback, errorCallback, "PosPrinter", "connectBluetooth", [deviceId]);
    },
    
    // Connect to USB printer
    connectUSB: function(devicePath, successCallback, errorCallback) {
        exec(successCallback, errorCallback, "PosPrinter", "connectUSB", [devicePath]);
    },
    
    // Print plain text
    printText: function(text, successCallback, errorCallback) {
        exec(successCallback, errorCallback, "PosPrinter", "printText", [text]);
    },
    
    // Print formatted receipt
    printReceipt: function(receiptData, successCallback, errorCallback) {
        exec(successCallback, errorCallback, "PosPrinter", "printReceipt", [receiptData]);
    },
    
    // Disconnect printer
    disconnect: function(successCallback, errorCallback) {
        exec(successCallback, errorCallback, "PosPrinter", "disconnect", []);
    },
    
    // Check if connected
    isConnected: function(successCallback, errorCallback) {
        exec(successCallback, errorCallback, "PosPrinter", "isConnected", []);
    }
};

module.exports = PosPrinter;
});
