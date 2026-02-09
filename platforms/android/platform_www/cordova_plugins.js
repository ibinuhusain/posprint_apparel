cordova.define('cordova/plugin_list', function(require, exports, module) {
  module.exports = [
    {
      "id": "cordova-plugin-pos-printer.PosPrinter",
      "file": "plugins/cordova-plugin-pos-printer/www/PosPrinter.js",
      "pluginId": "cordova-plugin-pos-printer",
      "clobbers": [
        "cordova.plugins.PosPrinter"
      ]
    },
    {
      "id": "cordova-plugin-inappbrowser.inappbrowser",
      "file": "plugins/cordova-plugin-inappbrowser/www/inappbrowser.js",
      "pluginId": "cordova-plugin-inappbrowser",
      "clobbers": [
        "cordova.InAppBrowser.open"
      ]
    },
    {
      "id": "cordova-plugin-network-information.network",
      "file": "plugins/cordova-plugin-network-information/www/network.js",
      "pluginId": "cordova-plugin-network-information",
      "clobbers": [
        "navigator.connection"
      ]
    },
    {
      "id": "cordova-plugin-network-information.Connection",
      "file": "plugins/cordova-plugin-network-information/www/Connection.js",
      "pluginId": "cordova-plugin-network-information",
      "clobbers": [
        "Connection"
      ]
    },
    {
      "id": "@makiwin/cordova-plugin-cookie-manager.cookieManager",
      "file": "plugins/@makiwin/cordova-plugin-cookie-manager/www/cookie_manager.js",
      "pluginId": "@makiwin/cordova-plugin-cookie-manager",
      "clobbers": [
        "cookieManager"
      ]
    },
    {
      "id": "cordova-plugin-printer.Printer",
      "file": "plugins/cordova-plugin-printer/www/printer.js",
      "pluginId": "cordova-plugin-printer",
      "clobbers": [
        "cordova.plugins.printer"
      ]
    }
  ];
  module.exports.metadata = {
    "cordova-plugin-pos-printer": "1.0.0",
    "cordova-plugin-inappbrowser": "6.0.0",
    "cordova-plugin-network-information": "3.0.0",
    "cordova-plugin-wkwebview-engine": "1.2.2",
    "@makiwin/cordova-plugin-cookie-manager": "0.0.2",
    "cordova-plugin-printer": "0.8.0",
    "cordova-plugin-androidx-adapter": "1.1.3"
  };
});